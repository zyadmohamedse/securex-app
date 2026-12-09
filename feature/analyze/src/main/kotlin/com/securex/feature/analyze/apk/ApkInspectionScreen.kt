package com.securex.feature.analyze.apk

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkReference
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentCheckProgress
import com.securex.core.ui.content.ContentCheckStep
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentIllustration
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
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
                        if (result ==
                            null
                        ) {
                            R.string.apk_choose
                        } else {
                            R.string.apk_choose_another
                        }
                    ),
                    SecureXIcons.File,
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
            result != null -> ApkReadFailure(result)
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
    Box(Modifier.fillMaxWidth().heightIn(min = 196.dp), Alignment.Center) {
        ContentIllustration(ContentArt.APK, Modifier.size(190.dp, 165.dp))
    }
    ContentSectionTitle(stringResource(R.string.content_apk_choose_title))
    ContentNote(SecureXIcons.Lock, stringResource(R.string.content_apk_scope_short))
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
        icon = SecureXIcons.Shield,
        title = stringResource(
            if (signal) R.string.apk_reference_signal else R.string.apk_reference_none
        ),
        supporting = if (signal) stringResource(R.string.content_apk_signal) else null,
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
    ContentCheckProgress(
        art = ContentArt.APK,
        subject = state.displayName ?: stringResource(R.string.content_apk_selected),
        subjectIcon = SecureXIcons.File,
        steps = listOf(
            ContentCheckStep(
                SecureXIcons.File,
                stringResource(R.string.content_apk_read),
                stringResource(R.string.content_apk_read_body)
            ),
            ContentCheckStep(
                SecureXIcons.Fingerprint,
                stringResource(R.string.content_apk_fingerprint),
                stringResource(R.string.content_apk_fingerprint_body)
            ),
            ContentCheckStep(
                SecureXIcons.List,
                stringResource(R.string.content_apk_declarations),
                stringResource(R.string.content_apk_declarations_body)
            )
        ),
        activeIndex = state.stage.ordinal,
        animate = animate
    )
}

@Composable
private fun ApkReadFailure(result: ApkInspection) {
    val unreadable = result == ApkInspection.Unreadable
    ContentResultHero(
        SecureXIcons.File,
        stringResource(if (unreadable) R.string.content_apk_unreadable else R.string.apk_too_large),
        stringResource(R.string.content_apk_unreadable_body),
        Tone.CAUTION
    )
    ContentNote(SecureXIcons.Info, stringResource(R.string.content_apk_unfinished))
}
