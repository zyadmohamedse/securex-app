package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXLeadCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.serialization.Serializable

/** Top-level route of the Home ("Health") tab. */
@Serializable
data object HomeDestination

fun NavGraphBuilder.homeScreen(
    onOpenSecurityScore: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenUrlScanner: () -> Unit,
    onOpenAwareness: () -> Unit,
) {
    composable<HomeDestination> {
        HomeScreen(onOpenSecurityScore, onOpenPermissions, onOpenNetwork, onOpenUrlScanner, onOpenAwareness)
    }
}

/**
 * Health dashboard. In Phase 1 nothing has been assessed yet, so it honestly shows
 * "not checked yet" instead of an invented score (Phase 0, D-13). Real data arrives in Phase 5.
 */
@Composable
internal fun HomeScreen(
    onOpenSecurityScore: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenUrlScanner: () -> Unit,
    onOpenAwareness: () -> Unit,
) {
    val colors = SecureXTheme.colors
    val notChecked = stringResource(R.string.home_not_checked)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(
            title = stringResource(R.string.home_title),
            eyebrow = stringResource(R.string.home_eyebrow),
            subtitle = stringResource(R.string.home_subtitle),
        )
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
        ) {
            SecureXLeadCard {
                Text(stringResource(R.string.home_status_label), style = MaterialTheme.typography.labelMedium, color = colors.onGold)
                Text(stringResource(R.string.home_status_title), style = MaterialTheme.typography.headlineSmall, color = colors.onGold)
                Text(stringResource(R.string.home_status_body), style = MaterialTheme.typography.bodyMedium, color = colors.onGold)
                SecureXPrimaryButton(
                    text = stringResource(R.string.home_status_action),
                    onClick = onOpenSecurityScore,
                    containerColor = colors.deep,
                    contentColor = colors.onDeep,
                )
            }

            SecureXSectionTitle(stringResource(R.string.home_domains_title))
            SecureXListGroup {
                SecureXNavRow(SecureXIcons.Shield, stringResource(R.string.home_domain_device), supporting = notChecked, tone = Tone.NEUTRAL, onClick = onOpenSecurityScore)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Lock, stringResource(R.string.home_domain_privacy), supporting = notChecked, tone = Tone.NEUTRAL, onClick = onOpenPermissions)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Wifi, stringResource(R.string.home_domain_network), supporting = notChecked, tone = Tone.NEUTRAL, onClick = onOpenNetwork)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Apps, stringResource(R.string.home_domain_apps), supporting = notChecked, tone = Tone.NEUTRAL, onClick = onOpenPermissions)
            }

            // Garnet feature card: the fastest path to URL analysis (Phase 0, D-09).
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SecureXShapes.hero)
                    .background(colors.garnet)
                    .padding(SecureXSpacing.page),
                verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xs),
            ) {
                Text(stringResource(R.string.home_link_title), style = MaterialTheme.typography.titleMedium, color = colors.onGarnet)
                Text(stringResource(R.string.home_link_body), style = MaterialTheme.typography.bodyMedium, color = colors.onGarnet)
                SecureXPrimaryButton(stringResource(R.string.home_link_action), onClick = onOpenUrlScanner, containerColor = colors.deep, contentColor = colors.onDeep)
            }

            SecureXListGroup {
                SecureXNavRow(
                    SecureXIcons.Book,
                    stringResource(R.string.home_guide_title),
                    supporting = stringResource(R.string.home_guide_body),
                    tone = Tone.POSITIVE,
                    onClick = onOpenAwareness,
                )
            }
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun HomeScreenPreview() {
    SecureXTheme { HomeScreen({}, {}, {}, {}, {}) }
}
