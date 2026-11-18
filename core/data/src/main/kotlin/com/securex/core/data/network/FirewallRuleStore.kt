package com.securex.core.data.network

import android.content.Context
import android.util.AtomicFile
import com.securex.core.domain.network.FirewallMode
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class SavedFirewallRules(
    val enabled: Boolean,
    val packages: Set<String>,
    val mode: FirewallMode = FirewallMode.ALLOW_SELECTED
)

/** Explicit operational choices only. Never an inventory or traffic history; excluded from backup. */
internal class FirewallRuleStore(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "firewall-rules-v1"))
    private val lock = Mutex()

    suspend fun read(): SavedFirewallRules = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) {
                return@withLock SavedFirewallRules(false, emptySet(), FirewallMode.BLOCK_SELECTED)
            }
            DataInputStream(file.openRead()).use { input ->
                val mode = when (input.readInt()) {
                    1 -> FirewallMode.ALLOW_SELECTED

                    2 -> when (input.readByte().toInt()) {
                        0 -> FirewallMode.ALLOW_SELECTED
                        1 -> FirewallMode.BLOCK_SELECTED
                        else -> throw IOException()
                    }

                    else -> throw IOException()
                }
                val enabled = input.readBoolean()
                val count = input.readInt()
                if (count !in 0..AndroidInternetFirewall.MAX_VISIBLE_APPS) throw IOException()
                val packages = buildSet {
                    repeat(count) {
                        val name = input.readUTF()
                        if (!validPackage(name) || !add(name)) throw IOException()
                    }
                }
                if (input.read() != -1) throw IOException()
                if (enabled && mode == FirewallMode.BLOCK_SELECTED && packages.isEmpty()) {
                    throw IOException()
                }
                SavedFirewallRules(enabled, packages, mode)
            }
        }
    }

    suspend fun write(rules: SavedFirewallRules) = withContext(Dispatchers.IO) {
        lock.withLock {
            if (rules.packages.size > AndroidInternetFirewall.MAX_VISIBLE_APPS ||
                rules.packages.any { !validPackage(it) } ||
                (
                    rules.enabled && rules.mode == FirewallMode.BLOCK_SELECTED &&
                        rules.packages.isEmpty()
                    )
            ) {
                throw IOException()
            }
            val output = file.startWrite()
            try {
                val data = DataOutputStream(output)
                data.writeInt(2)
                data.writeByte(if (rules.mode == FirewallMode.ALLOW_SELECTED) 0 else 1)
                data.writeBoolean(rules.enabled)
                data.writeInt(rules.packages.size)
                rules.packages.sorted().forEach(data::writeUTF)
                data.flush()
                file.finishWrite(output)
            } catch (failure: Exception) {
                file.failWrite(output)
                throw failure
            }
        }
    }

    private fun validPackage(name: String): Boolean = name.length in 1..255 &&
        name.all { it.isLetterOrDigit() || it == '.' || it == '_' }
}
