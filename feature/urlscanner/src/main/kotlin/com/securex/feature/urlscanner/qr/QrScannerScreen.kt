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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentNote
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
            if (it) {
                failed = false
                settingsFailed = false
            }
            requested = true
        }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val allowed =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                if (granted && !allowed) requested = true
                if (allowed) {
                    settingsFailed = false
                    if (!granted) failed = false
                }
                granted = allowed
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
    SecureXPage(title = stringResource(R.string.qr_title), onBack = onBack) {
        if (granted && !failed) {
            CameraFrame(preview)
            Text(
                stringResource(R.string.content_qr_frame),
                Modifier.fillMaxWidth().background(
                    illustrationColors.background,
                    SecureXShapes.control
                ).padding(16.dp),
                color = illustrationColors.title,
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            val denied = !granted && (permissionRequested || settingsFailed)
            val title = when {
                granted -> R.string.content_qr_error_title
                denied -> R.string.content_qr_denied_title
                else -> R.string.content_qr_permission_title
            }
            QrAccessPanel(
                title = stringResource(title),
                description = stringResource(
                    when {
                        granted -> R.string.qr_error
                        denied -> R.string.content_qr_denied_body
                        else -> R.string.content_qr_permission_body
                    }
                ),
                retry = granted,
                onClick = if (granted) onRetry else onAllow
            )
            if (denied) {
                if (settingsFailed) {
                    ContentNote(
                        Art.drawable.sx_solar_warning,
                        stringResource(UiR.string.health_settings_failed),
                        Tone.CAUTION
                    )
                }
                SecureXSecondaryButton(
                    stringResource(R.string.qr_settings),
                    onSettings,
                    icon = Art.drawable.sx_solar_settings
                )
            }
        }
        ManualEntryButton(onManual)
    }
}

@Composable
private fun QrAccessPanel(title: String, description: String, retry: Boolean, onClick: () -> Unit) {
    val sky = illustrationColors.background
    Column(
        Modifier.fillMaxWidth().clip(SecureXShapes.card).background(sky).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (LocalDensity.current.fontScale <= 1.3f) {
            Box(Modifier.fillMaxWidth().height(194.dp), contentAlignment = Alignment.Center) {
                // The lower 38% of the orbit is transparent. Align the visible part
                // behind the code without cropping the fade at the top of the image.
                Image(
                    painterResource(illustrationColors.orbit),
                    null,
                    Modifier.offset(y = 63.dp).requiredSize(264.dp, 314.dp)
                )
                Image(
                    painterResource(Art.drawable.sx_art_qr),
                    null,
                    Modifier.size(134.dp)
                )
                ViewfinderCorners()
            }
        }
        Text(
            title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = illustrationColors.title,
            textAlign = TextAlign.Center
        )
        Text(
            description,
            style = MaterialTheme.typography.bodyLarge,
            color = illustrationColors.supporting,
            textAlign = TextAlign.Center
        )
        SecureXLeadAction(
            stringResource(if (retry) R.string.qr_retry else R.string.qr_allow),
            onClick,
            Modifier.fillMaxWidth(),
            icon = if (retry) Art.drawable.sx_solar_refresh else Art.drawable.sx_solar_camera
        )
    }
}

@Composable
private fun CameraFrame(preview: @Composable () -> Unit) {
    val colors = SecureXTheme.colors
    val label = stringResource(R.string.qr_preview)
    Box(
        Modifier.fillMaxWidth().heightIn(max = 342.dp).aspectRatio(352f / 342f)
            .clip(SecureXShapes.card).background(colors.deep)
            .semantics { contentDescription = label }
    ) {
        preview()
        ViewfinderCorners()
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ViewfinderCorners() {
    val colors = SecureXTheme.colors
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
