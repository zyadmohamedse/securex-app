package com.securex.core.data.health

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.securex.core.domain.health.AppInspector
import com.securex.core.model.AppInspection
import com.securex.core.model.InspectedApp
import com.securex.core.model.InstallSourceStatus
import com.securex.core.model.SpecialAccess
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
@javax.inject.Singleton
class AndroidAppInspector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val specialReader: AndroidSpecialAccessReader
) : AppInspector {
    private val inspectionMutex = Mutex()
    private val session = kotlinx.coroutines.flow.MutableStateFlow<AppInspection?>(null)
    override val latest = session.asStateFlow()

    @Suppress("DEPRECATION")
    override suspend fun inspect(): AppInspection = inspectionMutex.withLock {
        withContext(Dispatchers.IO) {
            val manager = context.packageManager
            val reportedAccess = specialReader.read()
            val candidates = manager.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                0
            ).mapNotNull { it.activityInfo?.packageName }.distinct().sorted()
            var incomplete = candidates.size > MAX_APPS

            // A missing app resource or optional installer must not erase valid permission facts.
            fun <T> metadata(read: () -> T): T? = try {
                read()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: RuntimeException) {
                incomplete = true
                null
            }
            val apps = candidates.take(MAX_APPS).mapNotNull { name ->
                ensureActive()
                try {
                    val info = metadata {
                        manager.getPackageInfo(
                            name,
                            PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES or
                                PackageManager.GET_RECEIVERS
                        )
                    } ?: return@mapNotNull null
                    val permissions = info.requestedPermissions.orEmpty().toSet()
                    val special = buildSet {
                        if ("android.permission.SYSTEM_ALERT_WINDOW" in
                            permissions
                        ) {
                            add(SpecialAccess.OVERLAY)
                        }
                        if ("android.permission.REQUEST_INSTALL_PACKAGES" in
                            permissions
                        ) {
                            add(SpecialAccess.INSTALL_UNKNOWN_APPS)
                        }
                        info.services.orEmpty().forEach { service ->
                            if (service.permission ==
                                "android.permission.BIND_ACCESSIBILITY_SERVICE"
                            ) {
                                add(SpecialAccess.ACCESSIBILITY)
                            }
                            if (service.permission ==
                                "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
                            ) {
                                add(SpecialAccess.NOTIFICATION_LISTENER)
                            }
                        }
                        info.receivers.orEmpty().forEach { receiver ->
                            if (receiver.permission ==
                                "android.permission.BIND_DEVICE_ADMIN"
                            ) {
                                add(SpecialAccess.DEVICE_ADMIN)
                            }
                        }
                    }
                    var sourceStatus = InstallSourceStatus.UNSUPPORTED
                    var installer: String? = null
                    if (Build.VERSION.SDK_INT >= 30) {
                        sourceStatus = InstallSourceStatus.UNKNOWN
                        try {
                            installer = metadata {
                                manager.getInstallSourceInfo(name).installingPackageName
                            }
                            if (installer != null) sourceStatus = InstallSourceStatus.REPORTED
                        } catch (_: PackageManager.NameNotFoundException) {
                            // Uninstalled during this read; never infer an untrusted origin.
                            incomplete = true
                        }
                    }
                    if (info.applicationInfo == null) incomplete = true
                    val supported = applicablePermissions(
                        info.requestedPermissions,
                        Build.VERSION.SDK_INT,
                        info.applicationInfo?.targetSdkVersion ?: 0
                    )
                    InspectedApp(
                        packageName = name,
                        reportedDebuggableBuild = reportedDebuggableBuild(
                            name,
                            context.packageName,
                            info.applicationInfo?.flags
                        ),
                        grantedClusters = grantedClusters(
                            supported,
                            info.requestedPermissionsFlags
                        ),
                        requestedClusters = requestedClusters(supported),
                        unknownGrantClusters = unknownGrantClusters(
                            supported,
                            info.requestedPermissionsFlags
                        ),
                        declaredSpecialAccess = special,
                        installSource = sourceStatus,
                        installerPackageName = installer,
                        firstInstallTimeMillis = info.firstInstallTime.takeIf { it > 0 },
                        reportedEnabledSpecialAccess = reportedAccess.filterValues {
                            name in it
                        }.keys,
                        displayName = metadata {
                            inspectionLabel(info.applicationInfo?.loadLabel(manager))
                        }
                    )
                } catch (_: PackageManager.NameNotFoundException) {
                    incomplete = true
                    null
                } catch (_: SecurityException) {
                    incomplete = true
                    null
                }
            }
            ensureActive()
            // Failed reads must not replace the last report with three apparent zero counts.
            check(candidates.isEmpty() || apps.isNotEmpty()) { "No listed app could be read" }
            AppInspection(
                apps = apps,
                incomplete = incomplete,
                observedAtMillis = System.currentTimeMillis()
            ).also { session.value = it }
        }
    }

    companion object {
        const val MAX_APPS = 200
    }
}

internal fun reportedDebuggableBuild(name: String, self: String, flags: Int?): Boolean {
    if (name == self || flags == null) return false
    val system = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
    return flags and system == 0 && flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
}
