package com.securex.feature.analyze.apk

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.apk.ApkInspectionStage
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkReference
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.feature.analyze.R

@Composable
fun ApkInspectionRoute(onBack: () -> Unit, viewModel: ApkInspectionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> viewModel.selectFile(uri?.toString()) }
    val hasLocalState = state.working || state.result != null
    BackHandler(enabled = hasLocalState, onBack = viewModel::cancel)
    ApkInspectionScreen(
        state = state,
        onBack = if (hasLocalState) viewModel::cancel else onBack,
        onReference = viewModel::selectReference,
        onPick = {
            if (viewModel.beginPicking()) {
                try {
                    // Providers do not consistently label APKs with their standard MIME type.
                    picker.launch(arrayOf("*/*"))
                } catch (_: ActivityNotFoundException) {
                    viewModel.pickerUnavailable()
                } catch (_: SecurityException) {
                    viewModel.pickerUnavailable()
                }
            }
        },
        onOfficialSource = { reference ->
            val opened = try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reference.officialUrl)))
                true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: SecurityException) {
                false
            }
            viewModel.setOfficialSourceUnavailable(!opened)
        }
    )
}

@Composable
internal fun ApkInspectionScreen(
    state: ApkUiState,
    onBack: () -> Unit,
    onReference: (ApkReference?) -> Unit,
    onPick: () -> Unit,
    onOfficialSource: (ApkReference) -> Unit,
    animateScan: Boolean = true
) {
    SecureXPageTransition(
        state,
        label = "apk-check-pages",
        depth = ApkUiState::pageDepth,
        contentKey = ApkUiState::pageDepth
    ) { visible ->
        ApkInspectionPage(visible, onBack, onReference, onPick, onOfficialSource, animateScan)
    }
}

private val ApkUiState.pageDepth: Int
    get() = when {
        working -> 1
        result != null -> 2
        else -> 0
    }

@Composable
private fun ApkInspectionPage(
    state: ApkUiState,
    onBack: () -> Unit,
    onReference: (ApkReference?) -> Unit,
    onPick: () -> Unit,
    onOfficialSource: (ApkReference) -> Unit,
    animateScan: Boolean
) {
    val result = state.result
    val report = result as? ApkInspection.Report
    val title = if (report == null) R.string.apk_check_title else R.string.content_apk_result
    ContentToolPage(
        title = stringResource(title),
        onBack = onBack,
        actions = {
            if (state.working) {
                ContentButton(
                    stringResource(R.string.apk_cancel),
                    SecureXIcons.Stop,
                    onBack,
                    ContentButtonStyle.OUTLINE
                )
            } else {
                ContentButton(
                    stringResource(
                        if (result == null) R.string.apk_choose else R.string.apk_choose_another
                    ),
                    Art.drawable.sx_solar_box,
                    onPick,
                    style = if (report ==
                        null
                    ) {
                        ContentButtonStyle.GOLD
                    } else {
                        ContentButtonStyle.SOLID
                    },
                    enabled = !state.picking
                )
            }
        }
    ) {
        when {
            state.working -> ApkProgress(state, animateScan)
            report != null -> ApkReport(report, state, onOfficialSource)
            result != null -> ApkReadFailure(result, state.displayName)
            else -> ApkFileChoice(state, onReference)
        }
        if (state.pickerUnavailable) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(R.string.apk_picker_unavailable),
                Tone.CAUTION
            )
        }
    }
}

@Composable
private fun ApkFileChoice(state: ApkUiState, onReference: (ApkReference?) -> Unit) {
    SecureXDevicePanel(
        title = stringResource(R.string.apk_review_file),
        description = stringResource(R.string.apk_review_scope),
        artwork = Art.drawable.sx_art_inspection,
        tint = ToolTint.PACKAGE
    )
    ContentSectionTitle(stringResource(R.string.apk_expected_app), Modifier.padding(top = 10.dp))
    Column(Modifier.selectableGroup()) {
        ReferenceOption(null, state, onReference)
        ContentDivider()
        ReferenceOption(ApkReference.SIGNAL_WEBSITE, state, onReference)
    }
}

@Composable
private fun ReferenceOption(
    reference: ApkReference?,
    state: ApkUiState,
    onReference: (ApkReference?) -> Unit
) {
    val colors = SecureXTheme.colors
    val selected = state.reference == reference
    val enabled = !state.picking
    val signal = reference == ApkReference.SIGNAL_WEBSITE
    ContentRow(
        icon = Art.drawable.sx_solar_box,
        title = stringResource(
            if (signal) R.string.apk_reference_signal else R.string.apk_reference_none
        ),
        supporting = if (signal) stringResource(R.string.apk_review_signal_scope) else null,
        modifier = Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton
        ) {
            onReference(reference)
        },
        leading = if (signal) {
            {
                Icon(
                    painterResource(R.drawable.sx_signal_reference),
                    null,
                    Modifier.size(36.dp),
                    tint = colors.ink
                )
            }
        } else {
            null
        },
        trailing = {
            Box(
                Modifier.size(21.dp)
                    .background(if (selected) colors.gold else colors.canvas, CircleShape)
                    .border(2.dp, if (selected) colors.amberText else colors.muted, CircleShape),
                Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        painterResource(SecureXIcons.Check),
                        null,
                        Modifier.size(14.dp),
                        tint = colors.onGold
                    )
                }
            }
        }
    )
}

@Composable
private fun ApkProgress(state: ApkUiState, animate: Boolean) {
    val (title, body) = when (state.stage) {
        ApkInspectionStage.READING -> R.string.content_apk_read to R.string.content_apk_read_body

        ApkInspectionStage.FINGERPRINT ->
            R.string.content_apk_fingerprint to R.string.content_apk_fingerprint_body

        ApkInspectionStage.DECLARATIONS ->
            R.string.content_apk_declarations to R.string.content_apk_declarations_body
    }
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        SecureXDevicePanel(
            title = stringResource(title),
            description = stringResource(body),
            artwork = Art.drawable.sx_art_inspection,
            tint = ToolTint.PACKAGE,
            badge = stringResource(
                UiR.string.content_stage_number,
                (state.stage.ordinal + 1).toString(),
                ApkInspectionStage.entries.size.toString()
            ),
            badgeIcon = when (state.stage) {
                ApkInspectionStage.READING -> Art.drawable.sx_solar_box
                ApkInspectionStage.FINGERPRINT -> Art.drawable.sx_solar_fingerprint
                ApkInspectionStage.DECLARATIONS -> Art.drawable.sx_solar_checklist
            }
        ) {
            ApkProgressRail(state.stage, animate)
        }
    }
    ContentSubject(
        state.displayName ?: stringResource(R.string.content_apk_selected),
        forceLtr = state.displayName != null
    )
    if (state.reference != null) {
        ContentNote(
            Art.drawable.sx_solar_fingerprint,
            stringResource(R.string.apk_reference_signal)
        )
    }
}

/** Segment position follows the inspector callback. File size gives no completion percentage. */
@Composable
private fun ApkProgressRail(stage: ApkInspectionStage, animate: Boolean) {
    val ink = illustrationColors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (part in ApkInspectionStage.entries) {
            val rail = Modifier.weight(1f).height(5.dp).clip(SecureXShapes.control)
            if (part == stage && animate) {
                LinearProgressIndicator(
                    modifier = rail,
                    color = ink.highlight,
                    trackColor = ink.outline
                )
            } else {
                Box(rail.background(if (part <= stage) ink.highlight else ink.outline))
            }
        }
    }
}

@Composable
private fun ApkReadFailure(result: ApkInspection, displayName: String?) {
    val unreadable = result == ApkInspection.Unreadable
    SecureXDevicePanel(
        title = stringResource(
            if (unreadable) R.string.content_apk_unreadable else R.string.apk_too_large
        ),
        description = stringResource(
            if (unreadable) R.string.content_apk_unreadable_body else R.string.apk_review_smaller
        ),
        artwork = if (unreadable) Art.drawable.sx_art_unknown else Art.drawable.sx_art_box,
        tint = if (unreadable) ToolTint.INCONCLUSIVE else ToolTint.PACKAGE
    )
    displayName?.let { ContentSubject(it) }
    ContentNote(SecureXIcons.Alert, stringResource(R.string.content_apk_unfinished), Tone.CAUTION)
}
