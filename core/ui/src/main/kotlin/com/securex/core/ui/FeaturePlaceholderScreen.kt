package com.securex.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

/**
 * Temporary screen for features that are planned but not built yet. It states honestly what the
 * feature will do and in which roadmap phase, instead of showing fake content.
 */
@Composable
fun FeaturePlaceholderScreen(
    eyebrow: String,
    title: String,
    subtitle: String,
    plannedDescription: String,
    plannedPhase: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SecureXTheme.colors.canvas)
            .verticalScroll(rememberScrollState())
    ) {
        SecureXMasthead(title = title, eyebrow = eyebrow, subtitle = subtitle, onBack = onBack)
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
        ) {
            SecureXNote(
                icon = SecureXIcons.Clock,
                title = stringResource(R.string.ui_placeholder_title),
                body = stringResource(R.string.ui_placeholder_phase, plannedPhase),
                tone = Tone.NEUTRAL
            )
            SecureXNote(
                icon = SecureXIcons.Info,
                title = stringResource(R.string.ui_placeholder_planned),
                body = plannedDescription,
                tone = Tone.INFO
            )
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun FeaturePlaceholderPreview() {
    SecureXTheme {
        FeaturePlaceholderScreen(
            "الشبكة",
            "أمان الشبكة",
            "وصف قصير",
            "ما ستفعله الميزة.",
            6,
            onBack = {
            }
        )
    }
}
