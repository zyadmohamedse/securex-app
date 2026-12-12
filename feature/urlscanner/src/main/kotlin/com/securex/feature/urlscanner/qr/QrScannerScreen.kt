package com.securex.feature.urlscanner.qr

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentHighlight
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentIllustration
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentToolPage
import com.securex.feature.urlscanner.R
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
@Composable
internal fun QrScannerRoute(onDecoded: (String) -> Unit, onBack: () -> Unit, onManual: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var failed by remember { mutableStateOf(false) }
    var settingsFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var requested by rememberSaveable { mutableStateOf(false) }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            granted = it
            requested = true
        }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event ==
                Lifecycle.Event.ON_RESUME
            ) {
                granted =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    BackHandler(onBack = onBack)
    QrScannerScreen(
        granted,
        failed,
        onAllow = { permission.launch(Manifest.permission.CAMERA) },
        onSettings = {
            try {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri()
                    )
                )
                settingsFailed = false
            } catch (_: ActivityNotFoundException) {
                settingsFailed = true
            } catch (_: SecurityException) {
                settingsFailed = true
            }
        },
        onRetry = {
            failed = false
            attempt++
        },
        onBack = onBack,
        preview = { key(attempt) { QrCameraPreview(onDecoded, onError = { failed = true }) } },
        settingsFailed = settingsFailed,
        onManual = onManual,
        permissionRequested = requested
    )
}

@Composable
internal fun QrScannerScreen(
    granted: Boolean,
    failed: Boolean,
    onAllow: () -> Unit,
    onSettings: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    preview: @Composable () -> Unit,
    settingsFailed: Boolean = false,
    onManual: () -> Unit = onBack,
    permissionRequested: Boolean = false
) {
    ContentToolPage(
        title = stringResource(R.string.qr_title),
        onBack = onBack,
        actions = {
            if (!granted) {
                ContentButton(stringResource(R.string.qr_allow), SecureXIcons.Camera, onAllow)
            } else if (failed) {
                ContentButton(stringResource(R.string.qr_retry), SecureXIcons.Retry, onRetry)
            }
            ContentButton(
                stringResource(R.string.content_qr_manually),
                SecureXIcons.Link,
                onManual,
                ContentButtonStyle.OUTLINE
            )
        }
    ) {
        if (settingsFailed) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed),
                Tone.CAUTION
            )
        }
        if (!granted) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 196.dp)
                    .background(SecureXTheme.colors.contentHighlight, SecureXShapes.card),
                contentAlignment = Alignment.Center
            ) {
                ContentIllustration(ContentArt.QR, Modifier.size(190.dp, 165.dp))
            }
            ContentResultHero(
                SecureXIcons.Camera,
                stringResource(R.string.content_qr_permission_title),
                stringResource(R.string.content_qr_permission_body),
                Tone.NEUTRAL,
                cameraRationale = true
            )
            if (permissionRequested || settingsFailed) {
                ContentButton(
                    stringResource(R.string.qr_settings),
                    SecureXIcons.SettingsGear,
                    onSettings,
                    ContentButtonStyle.TEXT
                )
            }
        } else if (failed) {
            ContentResultHero(
                SecureXIcons.Camera,
                stringResource(R.string.content_qr_error_title),
                stringResource(R.string.qr_error),
                Tone.CAUTION
            )
        } else {
            CameraFrame(preview)
            ContentNote(SecureXIcons.Qr, stringResource(R.string.content_qr_frame), filled = true)
        }
    }
}

@Composable
private fun CameraFrame(preview: @Composable () -> Unit) {
    val colors = SecureXTheme.colors
    Box(
        Modifier.fillMaxWidth().heightIn(max = 342.dp).aspectRatio(352f / 342f)
            .clip(SecureXShapes.card).background(colors.deep)
    ) {
        preview()
        Canvas(Modifier.matchParentSize()) {
            val guide = minOf(167.dp.toPx(), size.minDimension * .62f) / 2f
            val edge = guide * .45f
            listOf(-1, 1).forEach { horizontal ->
                listOf(-1, 1).forEach { vertical ->
                    val start = center + Offset(horizontal * guide, vertical * guide)
                    val endX = start - Offset(horizontal * edge, 0f)
                    val endY = start - Offset(0f, vertical * edge)
                    val shadow = Offset(0f, 1.5.dp.toPx())
                    drawLine(
                        colors.onGold.copy(alpha = .4f),
                        start + shadow,
                        endX + shadow,
                        6.dp.toPx(),
                        StrokeCap.Round
                    )
                    drawLine(
                        colors.onGold.copy(alpha = .4f),
                        start + shadow,
                        endY + shadow,
                        6.dp.toPx(),
                        StrokeCap.Round
                    )
                    drawLine(colors.gold, start, endX, 5.dp.toPx(), StrokeCap.Round)
                    drawLine(colors.gold, start, endY, 5.dp.toPx(), StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun QrCameraPreview(onDecoded: (String) -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val decoded by rememberUpdatedState(onDecoded)
    val error by rememberUpdatedState(onError)
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode =
                PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    AndroidView(factory = {
        previewView
    }, modifier = Modifier.fillMaxSize())
    DisposableEffect(lifecycleOwner, previewView) {
        val executor = Executors.newSingleThreadExecutor()
        val main = ContextCompat.getMainExecutor(context)
        val future = ProcessCameraProvider.getInstance(context)
        val disposed = AtomicBoolean(false)
        val delivered = AtomicBoolean(false)
        val preview = Preview.Builder().build().also {
            it.surfaceProvider =
                previewView.surfaceProvider
        }
        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(
            ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
        ).build()
        val decoder = QrFrameDecoder()
        var provider: ProcessCameraProvider? = null
        analysis.setAnalyzer(executor) { frame ->
            try {
                if (!disposed.get() && !delivered.get()) {
                    val plane = frame.planes[0]
                    val pixels = readLuminancePlane(
                        plane.buffer,
                        frame.width,
                        frame.height,
                        plane.rowStride,
                        plane.pixelStride
                    )
                    val text = decoder.decode(pixels, frame.width, frame.height)
                    if (text != null &&
                        delivered.compareAndSet(false, true)
                    ) {
                        main.execute { if (!disposed.get()) decoded(text) }
                    }
                }
            } catch (_: Exception) {
                if (delivered.compareAndSet(false, true)) {
                    main.execute {
                        if (!disposed.get()) error()
                    }
                }
            } finally {
                frame.close()
            }
        }
        future.addListener({
            if (!disposed.get()) {
                try {
                    provider = future.get()
                    provider?.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                } catch (_: Exception) {
                    error()
                }
            }
        }, main)
        onDispose {
            disposed.set(true)
            analysis.clearAnalyzer()
            provider?.unbind(preview, analysis)
            executor.shutdown()
        }
    }
}
