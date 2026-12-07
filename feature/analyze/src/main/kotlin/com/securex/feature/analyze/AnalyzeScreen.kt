package com.securex.feature.analyze

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXLeadCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import kotlinx.serialization.Serializable
/** Top-level route of the Analyze tab. */
@Serializable
data object AnalyzeDestination

/** The app supplies destinations so the Content tools remain independent feature modules. */
@Composable
fun ContentOtherTools(onOpenSms: () -> Unit, onOpenApk: () -> Unit) {
    ContentSectionTitle(stringResource(R.string.content_other_tools), Modifier.padding(top = 6.dp))
    SecureXListGroup {
        ContentToolEntry(
            SecureXIcons.Message,
            stringResource(R.string.analyze_sms_title),
            onClick = onOpenSms
        )
        ContentDivider()
        ContentToolEntry(
            SecureXIcons.Box,
            stringResource(R.string.apk_check_title),
            stringResource(R.string.content_apk_before_install),
            onOpenApk
        )
    }
}

@Composable
private fun ContentToolEntry(
    icon: Int,
    label: String,
    supporting: String? = null,
    onClick: () -> Unit
) {
    ContentRow(
        icon,
        label,
        supporting,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        iconTile = true,
        trailing = {
            Icon(
                painterResource(SecureXIcons.ChevronForward),
                null,
                Modifier.size(16.dp),
                tint = SecureXTheme.colors.muted
            )
        }
    )
}

fun NavGraphBuilder.analyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenQrScanner: () -> Unit
) {
    composable<AnalyzeDestination> {
        AnalyzeScreen(onOpenUrlScanner, onOpenSmsScanner, onOpenQrScanner)
    }
}

/** The on-demand checks hub: "check one thing, get one clear answer". */
@Composable
internal fun AnalyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenQrScanner: () -> Unit
) {
    SecureXPage(stringResource(R.string.analyze_title)) {
        SecureXNavRow(
            SecureXIcons.Link,
            stringResource(R.string.analyze_link_title),
            supporting = stringResource(R.string.analyze_link_body),
            onClick = onOpenUrlScanner
        )
        SecureXNavRow(
            SecureXIcons.Qr,
            stringResource(R.string.analyze_qr_title),
            supporting = stringResource(R.string.analyze_qr_body),
            onClick = onOpenQrScanner
        )
        SecureXNavRow(
            SecureXIcons.Message,
            stringResource(R.string.analyze_sms_title),
            supporting = stringResource(R.string.analyze_sms_body),
            onClick = onOpenSmsScanner
        )
        SecureXNote(
            SecureXIcons.Lock,
            stringResource(R.string.analyze_privacy_title),
            body = stringResource(R.string.analyze_privacy_body),
            tone = Tone.INFO
        )
    }
}

@Preview(locale = "ar")
@Composable
private fun AnalyzeScreenPreview() {
    SecureXTheme { AnalyzeScreen({}, {}, {}) }
}
