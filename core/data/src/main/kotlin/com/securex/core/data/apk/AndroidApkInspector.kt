package com.securex.core.data.apk

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.securex.core.domain.apk.ApkInspector
import com.securex.core.domain.apk.checkApkPublisher
import com.securex.core.model.apk.ApkCapability
import com.securex.core.model.apk.ApkInspection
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

    override suspend fun inspect(documentUri: String, reference: ApkReference?): ApkInspection =
        withContext(Dispatchers.IO) {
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
                        if (!copyWithinLimit(uri, file)) return@withLock ApkInspection.TooLarge
                        readArchive(file, reference)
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

    private suspend fun copyWithinLimit(uri: Uri, file: File): Boolean {
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException()
        input.use { source ->
            file.outputStream().use { target ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0L
                while (true) {
                    coroutineContext.ensureActive()
                    val count = source.read(buffer)
                    if (count < 0) break
                    if (count == 0) throw IOException()
                    total += count
                    if (total > MAX_APK_BYTES) return false
                    target.write(buffer, 0, count)
                }
            }
        }
        return true
    }

    private suspend fun readArchive(file: File, reference: ApkReference?): ApkInspection {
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
            ?: return ApkInspection.Unreadable
        val fingerprints = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            signed?.signingInfo?.apkContentsSigners?.map {
                sha256(it.toByteArray())
            }?.toSet()
        } else {
            null
        }
        return ApkInspection.Report(
            packageName = info.packageName,
            versionCode = PackageInfoCompat.getLongVersionCode(info),
            publisher = checkApkPublisher(reference, info.packageName, fingerprints),
            capabilities = declaredCapabilities(info)
        )
    }

    @Suppress("DEPRECATION")
    private fun readPackage(manager: PackageManager, file: File, flags: Int): PackageInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.PackageInfoFlags.of(flags.toLong())
            )
        } else {
            manager.getPackageArchiveInfo(file.absolutePath, flags)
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

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private companion object {
        const val MANIFEST_FLAGS = PackageManager.GET_PERMISSIONS or
            PackageManager.GET_SERVICES or PackageManager.MATCH_DISABLED_COMPONENTS
        const val TEMP_APK = "selection.apk"
        const val MAX_APK_BYTES = 256L * 1024 * 1024
    }
}
