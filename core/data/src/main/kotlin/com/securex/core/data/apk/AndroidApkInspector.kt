package com.securex.core.data.apk

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.core.content.pm.PackageInfoCompat
import com.securex.core.domain.apk.ApkInspectionStage
import com.securex.core.domain.apk.ApkInspector
import com.securex.core.domain.apk.ApkMalwareCatalog
import com.securex.core.domain.apk.checkApkPublisher
import com.securex.core.model.apk.ApkCapability
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkMalwareCheck
import com.securex.core.model.apk.ApkManifestEvidence
import com.securex.core.model.apk.ApkReference
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class AndroidApkInspector @Inject constructor(@ApplicationContext private val context: Context) :
    ApkInspector {
    private val cacheLock = Mutex()

    /** Serialized with inspection so delayed startup work cannot remove a live selection. */
    suspend fun clearInterruptedInspection() = withContext(Dispatchers.IO) {
        cacheLock.withLock {
            val directory = File(context.cacheDir, "selected-apk")
            File(directory, TEMP_APK).delete()
            directory.delete()
            Unit
        }
    }

    private val malwareCatalog by lazy {
        try {
            context.assets.open("apk_malware/catalog.bin").use(ApkMalwareCatalog::read)
        } catch (_: IOException) {
            null
        }
    }

    override suspend fun inspect(documentUri: String, reference: ApkReference?): ApkInspection =
        inspect(documentUri, reference) { _, _ -> }

    override suspend fun inspect(
        documentUri: String,
        reference: ApkReference?,
        onProgress: suspend (ApkInspectionStage, String?) -> Unit
    ): ApkInspection = withContext(Dispatchers.IO) {
        cacheLock.withLock {
            val uri = Uri.parse(documentUri)
            if (uri.scheme !=
                ContentResolver.SCHEME_CONTENT
            ) {
                return@withLock ApkInspection.Unreadable
            }

            val scratch = File(context.cacheDir, "selected-apk")
            val file = File(scratch, TEMP_APK)
            try {
                if (file.exists() && !file.delete()) return@withLock ApkInspection.Unreadable
                if (scratch.exists() &&
                    !scratch.delete()
                ) {
                    return@withLock ApkInspection.Unreadable
                }
                if (!scratch.mkdir()) return@withLock ApkInspection.Unreadable
                try {
                    val name = readDisplayName(uri)
                    coroutineContext.ensureActive()
                    onProgress(ApkInspectionStage.READING, name)
                    val fileSha256 = copyWithinLimit(uri, file)
                        ?: return@withLock ApkInspection.TooLarge
                    coroutineContext.ensureActive()
                    onProgress(ApkInspectionStage.FINGERPRINT, name)
                    val malware =
                        malwareCatalog?.check(fileSha256) ?: ApkMalwareCheck.Unavailable
                    coroutineContext.ensureActive()
                    onProgress(ApkInspectionStage.DECLARATIONS, name)
                    val manifest = readArchiveEvidence(file, reference)
                    if (manifest == null && malware !is ApkMalwareCheck.KnownMatch) {
                        return@withLock ApkInspection.Unreadable
                    }
                    ApkInspection.Report(malware = malware, manifest = manifest)
                } finally {
                    file.delete()
                    scratch.delete()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                ApkInspection.Unreadable
            } catch (_: RuntimeException) {
                ApkInspection.Unreadable
            }
        }
    }

    /** Provider-supplied, transient label. Missing metadata does not prevent reading the APK. */
    private fun readDisplayName(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                cursor.getString(0)?.take(160)?.filterNot {
                    it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt()
                }?.trim()?.takeIf(String::isNotEmpty)
            }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: RuntimeException) {
        null
    }

    private suspend fun copyWithinLimit(uri: Uri, file: File): String? {
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException()
        return input.use { source ->
            file.outputStream().use { target ->
                copyApkAndFingerprint(source, target, MAX_APK_BYTES)
            }
        }
    }

    private suspend fun readArchiveEvidence(
        file: File,
        reference: ApkReference?
    ): ApkManifestEvidence? {
        val packageManager = context.packageManager
        val signed = if (reference != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            readPackage(
                packageManager,
                file,
                MANIFEST_FLAGS or PackageManager.GET_SIGNING_CERTIFICATES
            )
        } else {
            null
        }
        coroutineContext.ensureActive()
        val info = signed ?: readPackage(packageManager, file, MANIFEST_FLAGS)
            ?: return null
        val fingerprints = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            signed?.signingInfo?.apkContentsSigners?.map {
                MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).toHexString()
            }?.toSet()
        } else {
            null
        }
        return ApkManifestEvidence(
            packageName = info.packageName,
            versionCode = PackageInfoCompat.getLongVersionCode(info),
            publisher = checkApkPublisher(reference, info.packageName, fingerprints),
            capabilities = declaredCapabilities(info)
        )
    }

    @Suppress("DEPRECATION")
    private fun readPackage(manager: PackageManager, file: File, flags: Int): PackageInfo? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.PackageInfoFlags.of(flags.toLong())
            )
        } else {
            manager.getPackageArchiveInfo(file.absolutePath, flags)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: RuntimeException) {
        null
    }

    private fun declaredCapabilities(info: PackageInfo): Set<ApkCapability> = buildSet {
        if (info.services.orEmpty().any {
                it.permission ==
                    Manifest.permission.BIND_ACCESSIBILITY_SERVICE
            }
        ) {
            add(ApkCapability.ACCESSIBILITY_SERVICE)
        }
        val requests = info.requestedPermissions.orEmpty()
        if (Manifest.permission.READ_SMS in requests) add(ApkCapability.READ_SMS)
        if (Manifest.permission.RECEIVE_SMS in requests) add(ApkCapability.RECEIVE_SMS)
    }

    private companion object {
        const val MANIFEST_FLAGS = PackageManager.GET_PERMISSIONS or
            PackageManager.GET_SERVICES or PackageManager.MATCH_DISABLED_COMPONENTS
        const val TEMP_APK = "selection.apk"
        const val MAX_APK_BYTES = 256L * 1024 * 1024
    }
}
