package com.securex.core.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Transient presentation asset only; no inventory cache, saved state or logging. */
@Composable
fun InstalledAppIcon(
    packageName: String,
    modifier: Modifier = Modifier,
    showFallback: Boolean = true
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, packageName) {
        value = null
        value = withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val image = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                drawable.setBounds(0, 0, 96, 96)
                drawable.draw(android.graphics.Canvas(image))
                image
            } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
                null
            } catch (_: SecurityException) {
                null
            }
        }
    }
    if (!showFallback && bitmap == null) return
    Box(modifier.size(40.dp), Alignment.Center) {
        bitmap?.let { Image(it.asImageBitmap(), null, Modifier.size(36.dp)) }
            ?: Icon(
                painterResource(SecureXIcons.Apps),
                null,
                Modifier.size(24.dp),
                tint = SecureXTheme.colors.muted
            )
    }
}
