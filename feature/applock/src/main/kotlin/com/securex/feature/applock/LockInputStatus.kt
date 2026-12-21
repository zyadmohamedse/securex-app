package com.securex.feature.applock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

/** One reflowable status slot keeps normal validation/loading from moving the input grid. */
@Composable
internal fun LockInputStatus(
    state: AppLockUiState,
    errorResource: Int?,
    rejected: Boolean,
    offset: Float
) {
    val pattern = state.method == LockMethod.PATTERN
    val instruction = when (state.stage) {
        LockStage.CREATE -> if (pattern) R.string.lock_pattern_short else R.string.lock_pin_short

        LockStage.CONFIRM -> if (pattern) {
            R.string.lock_pattern_confirm
        } else {
            R.string.lock_pin_confirm
        }

        else -> if (pattern) R.string.lock_pattern_empty else R.string.lock_pin_empty
    }
    val coolingDown = state.credentialCoolingDown
    val verifying = state.busy && !coolingDown
    val message = when {
        coolingDown -> pluralStringResource(
            R.plurals.lock_retry_countdown,
            state.retrySeconds,
            secureXNumber(state.retrySeconds)
        )

        verifying -> stringResource(R.string.lock_verifying)

        else -> stringResource(errorResource ?: instruction)
    }
    val invalid = coolingDown || (errorResource != null && rejected && !verifying)
    val ink = if (invalid) SecureXTheme.colors.coralText else SecureXTheme.colors.muted
    val title = when (state.stage) {
        LockStage.CREATE -> if (pattern) {
            R.string.lock_gallery_draw
        } else {
            R.string.lock_gallery_choose_pin
        }

        LockStage.CONFIRM -> if (pattern) {
            R.string.lock_pattern_confirm
        } else {
            R.string.lock_repeat_pin
        }

        else -> if (pattern) R.string.lock_gallery_draw else R.string.lock_gallery_enter_pin
    }
    Column(
        Modifier.fillMaxWidth().graphicsLayer { translationX = offset },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        val showMessage = invalid || verifying || errorResource != null ||
            (pattern && state.stage == LockStage.CREATE)
        Row(
            Modifier.fillMaxWidth().heightIn(min = 20.dp).semantics(mergeDescendants = true) {
                // Keep the remaining time readable without a spoken interruption every second.
                if (!coolingDown) liveRegion = LiveRegionMode.Polite
                if (invalid) error(message)
            },
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (verifying) {
                SecureXScanSweep(Modifier.size(20.dp).progressSemantics(), ink)
            } else if (invalid) {
                Icon(painterResource(SecureXIcons.Alert), null, Modifier.size(20.dp), ink)
            }
            Text(
                if (showMessage) message else "",
                minLines = if (pattern) 2 else 1,
                color = ink,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
