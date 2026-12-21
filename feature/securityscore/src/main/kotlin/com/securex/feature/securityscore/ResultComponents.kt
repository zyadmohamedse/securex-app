package com.securex.feature.securityscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthActionItem
import com.securex.core.model.health.HealthActions
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.bodyRes
import com.securex.core.ui.health.checkStatus
import com.securex.core.ui.health.titleRes

@Composable
internal fun ResultPage(
    title: String,
    onBack: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit
) {
    val window = LocalWindowInfo.current.containerSize
    val showBrand = with(LocalDensity.current) {
        window.width.toDp() >= 360.dp && window.height.toDp() > 420.dp && fontScale <= 1.2f
    }
    SecureXPage(title, onBack, itemSpacing = 12.dp, showWordmark = showBrand, content = content)
}

@Composable
internal fun ResultCaption(label: String, color: Color = SecureXTheme.colors.muted) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = color)
}

@Composable
internal fun ResultDate(time: Long) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            painterResource(SecureXIcons.Clock),
            null,
            Modifier.size(16.dp),
            tint = SecureXTheme.colors.muted
        )
        Text(
            stringResource(HealthR.string.health_checked_at, deviceReviewWhen(time)),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
    }
}

@Composable
internal fun ResultIcon(icon: Int, tone: Tone) {
    val pair = tone.colors()
    Box(
        Modifier.size(42.dp)
            .background(pair.container, SecureXShapes.control),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            null,
            Modifier.size(23.dp),
            tint = pair.accent
        )
    }
}

internal val HealthCheckId.resultIcon: Int get() = when (this) {
    HealthCheckId.SECURE_LOCK, HealthCheckId.STORAGE_ENCRYPTION -> Art.drawable.sx_solar_lock

    HealthCheckId.WIFI_SECURITY, HealthCheckId.CAPTIVE_PORTAL ->
        Art.drawable.sx_solar_network_selected

    HealthCheckId.VALIDATED_CONNECTIVITY -> Art.drawable.sx_solar_globe

    HealthCheckId.USB_DEBUGGING -> R.drawable.device_ic_usb

    HealthCheckId.DEVELOPER_OPTIONS -> Art.drawable.sx_solar_tuning

    HealthCheckId.ANDROID_VERSION, HealthCheckId.PATCH_AGE -> Art.drawable.sx_solar_device_selected

    HealthCheckId.VPN_STATE -> Art.drawable.sx_solar_shield_network

    HealthCheckId.NETWORK_PROXY, HealthCheckId.PRIVATE_DNS -> Art.drawable.sx_solar_server

    else -> SecureXIcons.Apps
}

@Composable
internal fun ResultFold(
    title: String,
    icon: Int = Art.drawable.sx_solar_info,
    supporting: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    SecureXDisclosure(
        title = title,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        stateLabel = expansionLabel(expanded),
        icon = icon,
        supporting = supporting,
        compact = true,
        content = content
    )
}

@Composable
private fun expansionLabel(open: Boolean) = stringResource(
    if (open) HealthR.string.redesign_expanded else HealthR.string.redesign_collapsed
)

@Composable
internal fun readingLabel(check: HealthCheck?): String {
    if (check == null) return stringResource(R.string.result_unknown)
    if (check.observation == HealthObservation.UNKNOWN &&
        check.availability == CapabilityAvailability.UNAVAILABLE
    ) {
        return stringResource(R.string.result_unavailable_reading)
    }
    if (check.id.domain == SecurityDomain.NETWORK) return checkStatus(check)
    return when (check.observation) {
        HealthObservation.ENABLED -> stringResource(HealthR.string.health_enabled)
        HealthObservation.DISABLED -> stringResource(HealthR.string.health_disabled)
        else -> checkStatus(check)
    }
}

/** Expand this exact saved observation. The row never initiates another read. */
@Composable
internal fun ObservationLine(actions: HealthActions, id: HealthCheckId, dated: Boolean = false) {
    val colors = SecureXTheme.colors
    val check = actions.readings.firstOrNull { it.id == id }
    val gap = id in actions.unanswered
    val completed = id in actions.assessed && check?.outcome == CheckOutcome.PASS
    val compact = completed && !dated && id != HealthCheckId.WIFI_SECURITY &&
        LocalDensity.current.fontScale <= 1.2f
    var expanded by rememberSaveable(id, actions.source.checkedAtMillis) { mutableStateOf(false) }
    val description = expansionLabel(expanded)
    val value = readingLabel(check)
    val limited = id == HealthCheckId.WIFI_SECURITY && actions.wifiTypeOnly
    Column(Modifier.fillMaxWidth().testTag("reading-${id.name}")) {
        HorizontalDivider(color = colors.line)
        Row(
            Modifier.fillMaxWidth().semantics { stateDescription = description }
                .clickable(role = Role.Button) { expanded = !expanded }
                .heightIn(min = 52.dp).padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            when {
                compact -> Icon(
                    painterResource(Art.drawable.sx_solar_done),
                    null,
                    Modifier.size(19.dp),
                    tint = colors.greenText
                )

                limited -> ResultIcon(id.resultIcon, Tone.CAUTION)

                gap -> ResultIcon(SecureXIcons.Question, Tone.CAUTION)

                else -> ResultIcon(id.resultIcon, if (completed) Tone.POSITIVE else Tone.INFO)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(id.titleRes), style = MaterialTheme.typography.titleSmall)
                if (!compact) {
                    ResultCaption(value)
                    if (dated) ResultCaption(deviceReviewWhen(actions.source.checkedAtMillis))
                }
            }
            if (compact) {
                ResultCaption(value)
            } else {
                Icon(
                    painterResource(
                        if (expanded) SecureXIcons.ChevronDown else SecureXIcons.ChevronForward
                    ),
                    null,
                    Modifier.size(17.dp),
                    tint = colors.muted
                )
            }
        }
        if (expanded) {
            Column(
                Modifier.fillMaxWidth().background(
                    colors.paper,
                    SecureXShapes.control
                ).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val advice = when {
                    limited -> R.string.result_wifi_steps
                    gap -> missingReadingAdvice(id, check?.observation)
                    else -> id.bodyRes
                }
                ResultCaption(stringResource(advice))
                if (!gap) {
                    when (id) {
                        HealthCheckId.PATCH_AGE, HealthCheckId.ANDROID_VERSION ->
                            Text(stringResource(R.string.review_updates))

                        HealthCheckId.NETWORK_PROXY -> {
                            if (check?.observation == HealthObservation.ENABLED) {
                                Text(stringResource(R.string.review_proxy))
                            }
                        }

                        HealthCheckId.APP_INSTALL_SOURCE ->
                            Text(stringResource(R.string.review_installer))

                        else -> Unit
                    }
                }
                if (!dated) ResultCaption(deviceReviewWhen(actions.source.checkedAtMillis))
            }
        }
    }
}

@Composable
internal fun FindingLead(item: HealthActionItem, onIssue: (String) -> Unit, scan: Boolean = false) {
    val lock = item.issue.checkId == HealthCheckId.SECURE_LOCK
    val storage = item.issue.checkId == HealthCheckId.STORAGE_ENCRYPTION
    val colors = SecureXTheme.colors
    Column(
        Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(colors.coralSoft, colors.coralSoft.copy(alpha = .65f))),
            SecureXShapes.card
        ).border(1.dp, colors.coralText.copy(alpha = .25f), SecureXShapes.card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                Modifier.size(
                    52.dp
                ).background(colors.coralText.copy(alpha = .12f), SecureXShapes.card),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(
                        if (lock ||
                            storage
                        ) {
                            SecureXIcons.Unlock
                        } else {
                            Art.drawable.sx_solar_network_selected
                        }
                    ),
                    null,
                    Modifier.size(32.dp),
                    tint = colors.coralText
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    stringResource(
                        when {
                            storage -> HealthR.string.health_encryption_off
                            lock -> R.string.result_lock_off
                            else -> R.string.result_wifi_weak
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(
                        when {
                            storage -> HealthR.string.health_encryption_risk
                            lock -> R.string.result_lock_risk
                            else -> R.string.result_wifi_risk
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                if (!lock &&
                    !storage
                ) {
                    ResultCaption(stringResource(R.string.result_wifi_saved), colors.ink)
                }
            }
        }
        SecureXPrimaryButton(
            stringResource(
                when {
                    scan || storage -> R.string.gallery_review_finding
                    lock -> R.string.result_review_lock
                    else -> R.string.result_review_wifi
                }
            ),
            { onIssue(item.issue.id) },
            containerColor = colors.gold,
            contentColor = colors.onGold,
            icon = SecureXIcons.ArrowForward
        )
    }
}
