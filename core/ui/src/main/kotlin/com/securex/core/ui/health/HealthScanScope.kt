package com.securex.core.ui.health

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.R

@Composable
fun HealthScanScope() {
    SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.verify_scope))
}
