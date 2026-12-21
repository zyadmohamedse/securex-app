package com.securex.core.data.health

import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.securex.core.domain.health.DeviceProtectionFacts
import com.securex.core.domain.health.DeviceProtectionPolicy
import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.domain.health.HealthClock
import com.securex.core.model.health.HealthCheckId
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidHealthClock @Inject constructor() : HealthClock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}

class AndroidDeviceProtectionProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val policy: DeviceProtectionPolicy,
    private val clock: HealthClock
) : HealthCheckProvider {
    override val checkIds = HealthCheckId.entries.filter {
        it.domain ==
            com.securex.core.model.health.SecurityDomain.DEVICE_PROTECTION
    }.toSet()

    override suspend fun assess() = withContext(Dispatchers.IO) {
        val lock = read { context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure }
        val patch = read { patchAgeDays(Build.VERSION.SECURITY_PATCH, clock.nowMillis()) }
        policy.evaluate(
            DeviceProtectionFacts(
                secureLock = lock,
                androidApi = Build.VERSION.SDK_INT,
                patchAgeDays = patch,
                developerOptions = globalFlag(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED),
                usbDebugging = globalFlag(Settings.Global.ADB_ENABLED),
                storageEncrypted = read {
                    val manager = context.getSystemService(DevicePolicyManager::class.java)
                    encryptionActive(manager?.storageEncryptionStatus)
                }
            )
        )
    }

    private fun globalFlag(key: String): Boolean? = read {
        when (Settings.Global.getInt(context.contentResolver, key)) {
            0 -> false
            1 -> true
            else -> null
        }
    }

    private fun <T> read(block: () -> T): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: IllegalStateException) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: Settings.SettingNotFoundException) {
        null
    } catch (_: UnsupportedOperationException) {
        null
    }
}

// The device lock is assessed separately. A default key does not establish user protection.
internal fun encryptionActive(status: Int?): Boolean? = when (status) {
    DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE,
    DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER -> true

    DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE -> false

    else -> null
}

internal fun patchAgeDays(patch: String, nowMillis: Long): Long? = try {
    val today = Instant.ofEpochMilli(nowMillis).atZone(ZoneOffset.UTC).toLocalDate()
    ChronoUnit.DAYS.between(LocalDate.parse(patch), today).takeIf { it >= 0 }
} catch (_: java.time.DateTimeException) {
    null
}
