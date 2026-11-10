package com.securex.ui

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
import com.securex.R
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
/** Recovery does not reset stored data or guess that privacy consent was granted. */
@Composable
internal fun StartupErrorScreen(onRetry: () -> Unit) {
    SecureXPage(stringResource(R.string.startup_error_title)) {
        SecureXNote(
            icon = SecureXIcons.Info,
            title = stringResource(R.string.startup_error_title),
            body = stringResource(R.string.startup_error_body),
            tone = Tone.CAUTION
        )
        SecureXPrimaryButton(stringResource(R.string.startup_retry), onRetry)
    }
}
