package com.securex.feature.urlscanner.qr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentHighlight
import com.securex.core.model.UrlLookupQuota
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.feature.urlscanner.LinkPrivacyNote
import com.securex.feature.urlscanner.OnlineQuotaCaption
import com.securex.feature.urlscanner.R
import com.securex.feature.urlscanner.UrlScannerUiState

@Composable
internal fun DecodedQrPage(
    decoded: UrlScannerUiState.Decoded,
    input: String,
    onlineConfigured: Boolean,
    quota: UrlLookupQuota?,
    onAnalyze: () -> Unit,
    onScanAgain: () -> Unit,
    onBack: () -> Unit
) {
    ContentToolPage(
        title = stringResource(R.string.content_qr_decoded_title),
        onBack = onBack,
        actions = {
            ContentButton(
                stringResource(R.string.urlscanner_analyze),
                SecureXIcons.Search,
                onAnalyze
            )
            ContentButton(
                stringResource(R.string.content_qr_another),
                SecureXIcons.Qr,
                onScanAgain,
                ContentButtonStyle.TEXT
            )
        }
    ) {
        val colors = SecureXTheme.colors
        Row(
            Modifier.fillMaxWidth().padding(vertical = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(64.dp).background(colors.contentHighlight, SecureXShapes.control),
                Alignment.Center
            ) {
                Icon(
                    painterResource(SecureXIcons.Qr),
                    null,
                    Modifier.size(48.dp),
                    tint = colors.ink
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.content_qr_read),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    stringResource(R.string.content_qr_closed),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }
        ContentSubject(decoded.host, stringResource(UiR.string.ui_destination_host))
        QrAddressLine(decoded.analyticalUrl.ifEmpty { input }, decoded.host)
        LinkPrivacyNote(onlineConfigured)
        if (quota != null) OnlineQuotaCaption(quota)
    }
}

@Composable
private fun QrAddressLine(url: String, canonicalHost: String) {
    val colors = SecureXTheme.colors
    val authorityStart = url.indexOf("://").takeIf { it >= 0 }?.plus(3)
    val prefix = authorityStart?.let { start ->
        val delimiter = url.indexOfAny(charArrayOf('/', '?', '#'), startIndex = start)
        val end = if (delimiter < 0) url.length else delimiter
        maxOf(start, url.lastIndexOf('@', startIndex = end - 1) + 1)
    }
    val marked = buildAnnotatedString {
        if (prefix != null && url.startsWith(canonicalHost, prefix) &&
            url.getOrNull(prefix + canonicalHost.length).let { it == null || it in "/?#:" }
        ) {
            append(url.substring(0, prefix))
            withStyle(
                SpanStyle(
                    color = colors.ink,
                    background = colors.contentHighlight,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(canonicalHost)
            }
            append(url.substring(prefix + canonicalHost.length))
        } else {
            append(url)
        }
    }
    Text(
        marked,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 9.dp),
        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
        color = colors.muted,
        textAlign = TextAlign.Left
    )
}

@Composable
internal fun UnsupportedQrPage(onScanAgain: () -> Unit, onManual: () -> Unit, onBack: () -> Unit) {
    ContentToolPage(
        title = stringResource(R.string.qr_title),
        onBack = onBack,
        actions = {
            ContentButton(stringResource(R.string.content_qr_another), SecureXIcons.Qr, onScanAgain)
            ContentButton(
                stringResource(R.string.content_qr_manually),
                SecureXIcons.Link,
                onManual,
                ContentButtonStyle.OUTLINE
            )
        }
    ) {
        ContentResultHero(
            SecureXIcons.Qr,
            stringResource(R.string.content_qr_unsupported_title),
            stringResource(R.string.content_qr_unsupported_body),
            Tone.INFO
        )
        ContentNote(SecureXIcons.Info, stringResource(R.string.urlscanner_error_unsupported_scheme))
    }
}
