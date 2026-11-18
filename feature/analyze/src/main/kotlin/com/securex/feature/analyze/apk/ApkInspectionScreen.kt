package com.securex.feature.analyze.apk

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.apk.ApkCapability
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkPublisherCheck
import com.securex.core.model.apk.ApkReference
import com.securex.feature.analyze.R

@Composable
fun ApkInspectionRoute(onBack: () -> Unit, viewModel: ApkInspectionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> viewModel.selectFile(uri?.toString()) }
    ApkInspectionScreen(
        state = state,
        onBack = onBack,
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
        onCancel = viewModel::cancel,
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
    onCancel: () -> Unit,
    onOfficialSource: (ApkReference) -> Unit
) {
    SecureXPage(stringResource(R.string.apk_check_title), onBack = onBack) {
        when (val result = state.result) {
            is ApkInspection.Report -> ApkReport(result, state, onOfficialSource)
            ApkInspection.TooLarge -> ApkStatus(R.string.apk_too_large, tone = Tone.CAUTION)
            ApkInspection.Unreadable -> ApkStatus(R.string.apk_unreadable, tone = Tone.CAUTION)
            null -> Unit
        }

        if (state.working) {
            ApkStatus(R.string.apk_checking)
            SecureXPrimaryButton(stringResource(R.string.apk_cancel), onClick = onCancel)
        } else {
            if (state.result == null) {
                ApkText(stringResource(R.string.apk_intro))
            }
            SecureXSectionTitle(stringResource(R.string.apk_expected_app))
            Column(Modifier.selectableGroup()) {
                ReferenceOption(
                    title = stringResource(R.string.apk_reference_none),
                    selected = state.reference == null,
                    enabled = !state.picking,
                    onClick = { onReference(null) }
                )
                ReferenceOption(
                    title = stringResource(R.string.apk_reference_signal),
                    selected = state.reference == ApkReference.SIGNAL_WEBSITE,
                    enabled = !state.picking,
                    onClick = { onReference(ApkReference.SIGNAL_WEBSITE) }
                )
            }
            SecureXPrimaryButton(
                stringResource(
                    if (state.result ==
                        null
                    ) {
                        R.string.apk_choose
                    } else {
                        R.string.apk_choose_another
                    }
                ),
                onClick = onPick,
                enabled = !state.picking
            )
            if (state.pickerUnavailable) {
                ApkStatus(
                    R.string.apk_picker_unavailable,
                    tone = Tone.CAUTION
                )
            }
            ApkText(stringResource(R.string.apk_local_scope))
        }
    }
}

@Composable
private fun ReferenceOption(
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, enabled = enabled, onClick = null)
        ApkText(title)
    }
}

@Composable
private fun ApkReport(
    report: ApkInspection.Report,
    state: ApkUiState,
    onOfficialSource: (ApkReference) -> Unit
) {
    when (report.publisher) {
        ApkPublisherCheck.MATCH -> ApkStatus(R.string.apk_match, R.string.apk_match_body)

        ApkPublisherCheck.DIFFERENT_PACKAGE ->
            ApkStatus(R.string.apk_different_package, R.string.apk_mismatch_body, Tone.CAUTION)

        ApkPublisherCheck.DIFFERENT_SIGNER ->
            ApkStatus(R.string.apk_different_signer, R.string.apk_mismatch_body, Tone.CAUTION)

        ApkPublisherCheck.NO_REFERENCE -> ApkStatus(
            R.string.apk_no_reference,
            R.string.apk_no_reference_body
        )

        ApkPublisherCheck.SIGNATURE_UNAVAILABLE ->
            ApkStatus(R.string.apk_signature_unavailable, R.string.apk_mismatch_body, Tone.CAUTION)
    }
    if (state.reference != null && report.publisher != ApkPublisherCheck.MATCH) {
        SecureXNavRow(
            SecureXIcons.Link,
            stringResource(R.string.apk_official_source),
            onClick = { onOfficialSource(state.reference) }
        )
    }
    if (state.officialSourceUnavailable) {
        ApkStatus(
            R.string.apk_browser_unavailable,
            tone = Tone.CAUTION
        )
    }
    ApkText(stringResource(R.string.apk_package, report.packageName))
    ApkText(stringResource(R.string.apk_version, report.versionCode.toString()))
    SecureXSectionTitle(stringResource(R.string.apk_access_title))
    if (report.capabilities.isEmpty()) {
        ApkText(stringResource(R.string.apk_access_empty))
    }
    ApkCapability.entries.filter { it in report.capabilities }.forEach {
        ApkText(
            stringResource(
                when (it) {
                    ApkCapability.ACCESSIBILITY_SERVICE -> R.string.apk_accessibility
                    ApkCapability.READ_SMS -> R.string.apk_read_sms
                    ApkCapability.RECEIVE_SMS -> R.string.apk_receive_sms
                }
            )
        )
    }
    ApkText(stringResource(R.string.apk_result_scope))
}

@Composable
private fun ApkStatus(title: Int, body: Int? = null, tone: Tone = Tone.INFO) {
    SecureXNote(
        SecureXIcons.Shield,
        stringResource(title),
        body = body?.let { stringResource(it) },
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        tone = tone
    )
}

@Composable
private fun ApkText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = SecureXTheme.colors.ink)
}
