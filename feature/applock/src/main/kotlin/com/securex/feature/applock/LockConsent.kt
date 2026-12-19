package com.securex.feature.applock

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun LockConsent(busy: Boolean, onAction: (LockAction) -> Unit) {
    val colors = SecureXTheme.colors
    var privacy by remember { mutableStateOf(false) }
    SecureXDevicePanel(
        stringResource(R.string.lock_fidelity_privacy),
        stringResource(R.string.lock_access_steps),
        artwork = Art.drawable.sx_art_phone
    )
    SecureXSectionTitle(stringResource(R.string.lock_gallery_before_enabling))
    SecureXListGroup {
        SecureXNavRow(
            Art.drawable.sx_solar_eye,
            stringResource(R.string.lock_gallery_access),
            supporting = stringResource(R.string.lock_gallery_access_scope),
            tone = Tone.INFO
        )
        SecureXListDivider()
        SecureXNavRow(
            Art.drawable.sx_solar_bell,
            stringResource(R.string.lock_exposure),
            tone = Tone.CAUTION,
            compact = true
        )
        SecureXListDivider()
        SecureXNavRow(
            Art.drawable.sx_solar_unlock,
            stringResource(R.string.lock_bypass),
            tone = Tone.REVIEW,
            compact = true
        )
    }
    SecureXPrimaryButton(
        stringResource(R.string.lock_accept),
        { onAction(LockAction.ACCEPT) },
        enabled = !busy,
        containerColor = colors.gold,
        contentColor = colors.onGold,
        icon = Art.drawable.sx_solar_lock
    )
    SecureXSecondaryButton(
        stringResource(R.string.lock_decline),
        { onAction(LockAction.LEAVE) },
        enabled = !busy
    )
    SecureXDisclosure(
        stringResource(R.string.lock_privacy_fold),
        privacy,
        { privacy = !privacy },
        stringResource(if (privacy) R.string.lock_expanded else R.string.lock_collapsed),
        icon = Art.drawable.sx_solar_profile
    ) {
        Text(stringResource(R.string.lock_privacy_storage))
    }
}
