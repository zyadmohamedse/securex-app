package com.securex.feature.urlscanner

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
@Composable
internal fun QrScannerRoute(onDecoded: (String) -> Unit, onBack: () -> Unit) {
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
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            granted =
                it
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
        settingsFailed = settingsFailed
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
    settingsFailed: Boolean = false
) {
    SecureXPage(stringResource(R.string.qr_title), onBack) {
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        if (!granted) {
            QrPermissionRationale()
            SecureXPrimaryButton(stringResource(R.string.qr_allow), onAllow)
            androidx.compose.material3.TextButton(onClick = onSettings) {
                Text(stringResource(R.string.qr_settings))
            }
        } else if (failed) {
            SecureXNote(
                SecureXIcons.Camera,
                stringResource(R.string.qr_error),
                tone = Tone.CAUTION
            )
            SecureXPrimaryButton(stringResource(R.string.qr_retry), onRetry)
        } else {
            Box(Modifier.fillMaxWidth().clip(SecureXShapes.card)) {
                preview()
                val gold = SecureXTheme.colors.gold
                Canvas(Modifier.matchParentSize()) {
                    val left = size.width * .18f
                    val top = size.height * .18f
                    val right = size.width * .82f
                    val bottom = size.height * .82f
                    val edge = 24.dp.toPx()
                    val stroke = 3.dp.toPx()
                    for ((x, y) in listOf(
                        left to top,
                        right to top,
                        right to bottom,
                        left to bottom
                    )) {
                        drawLine(
                            gold,
                            Offset(x, y),
                            Offset(
                                x + if (x ==
                                    left
                                ) {
                                    edge
                                } else {
                                    -edge
                                },
                                y
                            ),
                            stroke
                        )
                        drawLine(
                            gold,
                            Offset(x, y),
                            Offset(
                                x,
                                y + if (y ==
                                    top
                                ) {
                                    edge
                                } else {
                                    -edge
                                }
                            ),
                            stroke
                        )
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().background(
                    SecureXTheme.colors.deep,
                    SecureXShapes.control
                )
                    .padding(12.dp)
            ) {
                Text(
                    stringResource(R.string.redesign_qr_instruction),
                    color = SecureXTheme.colors.onDeep
                )
            }
        }
        com.securex.core.designsystem.component.SecureXSecondaryButton(
            stringResource(R.string.qr_return),
            onBack
        )
        com.securex.core.designsystem.component.SecureXScopeCaption(
            SecureXIcons.Info,
            stringResource(R.string.qr_fidelity_limits)
        )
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
    }, modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp).aspectRatio(1f))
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
