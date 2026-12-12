package com.securex.feature.urlscanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentSubtle
import com.securex.core.model.UrlLookupQuota
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentField
import com.securex.core.ui.content.ContentIllustration
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.feature.urlscanner.qr.DecodedQrPage
import com.securex.feature.urlscanner.qr.UnsupportedQrPage

/** Complete URLs live only in transient draft state. */
@Composable
internal fun UrlScannerScreen(
    uiState: UrlScannerUiState,
    input: String,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onScanQr: () -> Unit,
    onBack: () -> Unit,
    otherChecks: (@Composable () -> Unit)? = null,
    onlineConfigured: Boolean = false,
    quota: UrlLookupQuota? = null,
    inputHost: String? = null,
    animateScan: Boolean = true
) {
    SecureXPageTransition(
        uiState,
        label = "link-check-pages",
        depth = UrlScannerUiState::pageDepth,
        contentKey = { if (it.pageDepth == 0) 0 else it::class }
    ) { visibleState ->
        when (visibleState) {
            is UrlScannerUiState.Loading -> LinkProgressPage(
                visibleState,
                onlineConfigured,
                onBack,
                animateScan
            )

            is UrlScannerUiState.Success -> LinkResultPage(visibleState, quota, onAnalyze, {
                onInputChanged("")
            }, onBack)

            is UrlScannerUiState.Decoded -> DecodedQrPage(
                visibleState,
                input,
                onlineConfigured,
                quota,
                onAnalyze,
                onScanQr,
                onBack
            )

            UrlScannerUiState.Error(UrlScannerError.NON_URL_QR) -> UnsupportedQrPage(onScanQr, {
                onInputChanged("")
            }, onBack)

            else -> LinkInputPage(
                input = input,
                host = inputHost,
                error = (visibleState as? UrlScannerUiState.Error)?.reason,
                clipboardEmpty = clipboardEmpty,
                onAnalyze = onAnalyze,
                onInputChanged = onInputChanged,
                onPaste = onPaste,
                onScanQr = onScanQr,
                onBack = onBack,
                onlineConfigured = onlineConfigured,
                quota = quota,
                otherChecks = otherChecks
            )
        }
    }
}

private val UrlScannerUiState.pageDepth: Int
    get() = when (this) {
        is UrlScannerUiState.Success -> 2

        is UrlScannerUiState.Loading, is UrlScannerUiState.Decoded,
        UrlScannerUiState.Error(UrlScannerError.NON_URL_QR) -> 1

        else -> 0
    }

@Composable
private fun LinkInputPage(
    input: String,
    host: String?,
    error: UrlScannerError?,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onScanQr: () -> Unit,
    onBack: () -> Unit,
    onlineConfigured: Boolean,
    quota: UrlLookupQuota?,
    otherChecks: (@Composable () -> Unit)?
) {
    val root = otherChecks != null
    val submit: @Composable () -> Unit = {
        ContentButton(
            stringResource(R.string.urlscanner_analyze),
            SecureXIcons.Search,
            onAnalyze,
            enabled = input.isNotBlank()
        )
    }
    val field: @Composable () -> Unit = {
        ContentField(
            value = input,
            onValueChange = onInputChanged,
            label = stringResource(R.string.urlscanner_input_label),
            placeholder = stringResource(R.string.content_link_placeholder),
            errorMessage = error?.let { stringResource(it.messageRes) },
            url = true,
            inset = root,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { if (input.isNotBlank()) onAnalyze() })
        )
    }
    val paste: @Composable () -> Unit = {
        ContentButton(
            stringResource(R.string.urlscanner_clipboard),
            SecureXIcons.Clipboard,
            onPaste,
            ContentButtonStyle.OUTLINE
        )
    }
    ContentToolPage(
        title = stringResource(if (root) R.string.content_title else R.string.urlscanner_title),
        onBack = if (root) null else onBack,
        actions = if (root) null else submit,
        showWordmark = root
    ) {
        if (root) {
            ContentModeSwitch(onScanQr)
            SecureXCard(contentPadding = 13.dp) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContentIllustration(ContentArt.LINK, Modifier.size(66.dp, 61.dp))
                    Text(
                        stringResource(R.string.content_link_prompt),
                        color = SecureXTheme.colors.ink,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                field()
                paste()
            }
        } else {
            field()
            if (input.isBlank()) paste()
            if (host != null) ContentSubject(host, stringResource(UiR.string.ui_destination_host))
        }
        if (clipboardEmpty) {
            ContentNote(
                SecureXIcons.Info,
                stringResource(R.string.urlscanner_clipboard_empty)
            )
        }
        LinkPrivacyNote(onlineConfigured, filled = root)
        if (quota != null) OnlineQuotaCaption(quota)
        if (root) submit()
        otherChecks?.invoke()
    }
}

@Composable
private fun ContentModeSwitch(onScanQr: () -> Unit) {
    val colors = SecureXTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().background(colors.contentSubtle, shape).selectableGroup()) {
        val labels =
            listOf(
                stringResource(R.string.urlscanner_input_label),
                stringResource(R.string.content_segment_qr)
            )
        labels.forEachIndexed { index, label ->
            val selected = index == 0
            Box(
                Modifier.weight(1f).clip(shape).selectable(selected = selected, role = Role.Tab) {
                    if (!selected) onScanQr()
                }.padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 40.dp)
                        .background(
                            if (selected) colors.gold else colors.contentSubtle,
                            RoundedCornerShape(9.dp)
                        )
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = if (selected) colors.onGold else colors.muted
                    )
                }
            }
        }
    }
}

@Composable
internal fun LinkPrivacyNote(onlineConfigured: Boolean, filled: Boolean = false) {
    ContentNote(
        if (onlineConfigured) SecureXIcons.Globe else SecureXIcons.Lock,
        stringResource(
            if (onlineConfigured) {
                R.string.urlscanner_combined_disclosure
            } else {
                R.string.urlscanner_privacy_body
            }
        ),
        filled = filled
    )
}

@Composable
internal fun OnlineQuotaCaption(quota: UrlLookupQuota) {
    ContentNote(
        SecureXIcons.Info,
        stringResource(R.string.urlscanner_online_remaining, quota.remaining, quota.limit)
    )
}

private val UrlScannerError.messageRes: Int
    get() = when (this) {
        UrlScannerError.EMPTY_INPUT -> R.string.urlscanner_error_empty
        UrlScannerError.NOT_A_URL -> R.string.urlscanner_error_not_a_url
        UrlScannerError.UNSUPPORTED_SCHEME -> R.string.urlscanner_error_unsupported_scheme
        UrlScannerError.TOO_LONG -> R.string.urlscanner_error_too_long
        UrlScannerError.ANALYSIS_FAILED -> R.string.urlscanner_error_analysis_failed
        UrlScannerError.NON_URL_QR -> R.string.qr_not_url
        UrlScannerError.INVALID_SHARE -> R.string.share_invalid
    }
