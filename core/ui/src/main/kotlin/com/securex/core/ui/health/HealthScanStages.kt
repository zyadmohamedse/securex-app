package com.securex.core.ui.health

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXScanSweep
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthRefreshProgress
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R

/** A provider read ending is not a security pass. No synthetic time or invented percentage. */
@Composable
internal fun HealthScanStages(progress: HealthRefreshProgress?) {
    val stages = listOf(
        Triple(
            R.string.health_visual_device,
            SecureXIcons.Shield,
            setOf(SecurityDomain.DEVICE_PROTECTION)
        ),
        Triple(R.string.health_visual_connection, SecureXIcons.Wifi, setOf(SecurityDomain.NETWORK)),
        Triple(
            R.string.health_visual_apps,
            SecureXIcons.Apps,
            setOf(SecurityDomain.PRIVACY, SecurityDomain.APPLICATION_TRUST)
        )
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stages.forEach { (label, icon, domains) ->
                val ids = HealthCheckId.entries.filter { it.domain in domains }.toSet()
                val read = progress?.completed.orEmpty().filter { it.id in ids }
                val active = progress?.activeChecks?.any { it in ids } == true
                val finished = read.map { it.id }.toSet().containsAll(ids)
                val limited = read.any {
                    it.outcome == CheckOutcome.NOT_ASSESSED ||
                        it.outcome == CheckOutcome.NOT_APPLICABLE
                }
                val review = read.any {
                    it.outcome == CheckOutcome.WARNING ||
                        it.outcome == CheckOutcome.FAIL
                }
                val tone = when {
                    active -> Tone.INFO
                    finished && review -> Tone.CAUTION
                    finished && !limited -> Tone.POSITIVE
                    finished -> Tone.INFO
                    else -> Tone.NEUTRAL
                }.colors()
                Column(
                    Modifier.weight(1f).semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.size(58.dp), Alignment.Center) {
                        Box(
                            Modifier.size(46.dp).background(tone.container, CircleShape),
                            Alignment.Center
                        ) {
                            Icon(
                                painterResource(icon),
                                null,
                                Modifier.size(23.dp),
                                tint = tone.accent
                            )
                        }
                        if (active) {
                            SecureXScanSweep(
                                Modifier.size(56.dp).progressSemantics(),
                                tone.accent
                            )
                        }
                        if (finished && !active) {
                            Box(
                                Modifier.align(Alignment.BottomEnd).size(22.dp)
                                    .background(tone.container, CircleShape).padding(3.dp),
                                Alignment.Center
                            ) {
                                Icon(
                                    painterResource(
                                        if (review) {
                                            SecureXIcons.Alert
                                        } else if (limited) {
                                            SecureXIcons.Info
                                        } else {
                                            SecureXIcons.Check
                                        }
                                    ),
                                    null,
                                    tint = tone.accent
                                )
                            }
                        }
                    }
                    Text(
                        stringResource(label),
                        style = MaterialTheme.typography.labelMedium,
                        color = SecureXTheme.colors.ink
                    )
                    Text(
                        stringResource(
                            when {
                                active -> R.string.health_reading
                                finished && review -> R.string.health_visual_review_short
                                finished && limited -> R.string.health_visual_limited
                                finished -> R.string.health_visual_read_done
                                else -> R.string.health_visual_waiting
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = tone.accent
                    )
                }
            }
        }
        SecureXWorkIndicator(
            stringResource(
                if (progress?.saving ==
                    true
                ) {
                    R.string.health_saving
                } else {
                    R.string.health_visual_working
                }
            ),
            icon = if (progress?.saving == true) SecureXIcons.Database else SecureXIcons.Scan
        )
    }
}
