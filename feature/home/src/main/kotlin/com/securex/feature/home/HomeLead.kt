package com.securex.feature.home

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.MinTouchTarget
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.designsystem.theme.withLatinDigits
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.failureMessageRes
import com.securex.core.ui.health.networkCheckup
import java.text.SimpleDateFormat
import java.util.Date

/** Device and Network share the latest saved check and keep their own actions. */
@Composable
internal fun HomeLead(
    state: HealthUiState,
    assessment: HomeAssessment,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenFinding: (String) -> Unit,
    onOpenDevice: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenAssessment: () -> Unit
) {
    val colors = SecureXTheme.colors
    val device = state.overview(
        SecurityDomain.DEVICE_PROTECTION,
        SecurityDomain.PRIVACY,
        SecurityDomain.APPLICATION_TRUST
    )
    val network = state.overview(SecurityDomain.NETWORK)
    // The rows describe the saved readings. The header and footer carry the current request state.
    val networkCheckup = state.copy(
        busy = false,
        loading = false,
        readFailed = false,
        writeFailed = false
    ).networkCheckup()
    val networkStatus = when (networkCheckup) {
        NetworkCheckup.NOT_CHECKED -> OverviewStatus.UNASSESSED

        NetworkCheckup.INCOMPLETE -> if (network.assessed >
            0
        ) {
            OverviewStatus.PARTIAL
        } else {
            OverviewStatus.UNASSESSED
        }

        NetworkCheckup.REVIEW -> OverviewStatus.REVIEW

        NetworkCheckup.OK -> OverviewStatus.COMPLETE_PASS
    }
    Column(
        Modifier.fillMaxWidth().shadow(2.dp, SecureXShapes.card, clip = false)
            .background(colors.homeSummary, SecureXShapes.card)
            .border(1.dp, colors.line, SecureXShapes.card)
            .padding(horizontal = 6.dp).padding(top = 10.dp, bottom = 9.dp)
    ) {
        HomeSummaryHeading(state, assessment)
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.fillMaxWidth().clip(SecureXShapes.control)
                .background(colors.homeReading)
                .border(1.dp, colors.line, SecureXShapes.control)
        ) {
            HomeSummaryRow(
                state = state,
                overview = device,
                finding = assessment.deviceFinding,
                featured =
                    assessment.deviceFinding != null &&
                        assessment.deviceFinding == assessment.finding,
                title = R.string.home_domain_device,
                icon = SecureXIcons.DevicePhone,
                openLabel = R.string.home_summary_open_device,
                detailsLabel = R.string.home_summary_device_details,
                noFindings = R.string.consumer_no_findings,
                onOpen = onOpenDevice,
                onOpenAssessment = onOpenAssessment,
                onOpenFinding = onOpenFinding
            )
            HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.line)
            HomeSummaryRow(
                state = state,
                overview = network.copy(status = networkStatus),
                finding = assessment.networkFinding,
                featured =
                    assessment.networkFinding != null &&
                        assessment.networkFinding == assessment.finding,
                title = R.string.home_domain_network,
                icon = SecureXIcons.Wifi,
                openLabel = R.string.home_summary_open_network,
                detailsLabel = R.string.home_summary_network_details,
                noFindings = UiR.string.network_checkup_ok,
                onOpen = onOpenNetwork,
                onOpenAssessment = onOpenAssessment,
                onOpenFinding = onOpenFinding
            )
        }
        if (state.busy) {
            Spacer(Modifier.height(8.dp))
            HealthCoverageStrip(state)
        }
        Spacer(Modifier.height(6.dp))
        HomeSummaryFooter(state, onRefresh, onRetry)
    }
}

@Composable
private fun HomeSummaryHeading(state: HealthUiState, assessment: HomeAssessment) {
    val colors = SecureXTheme.colors
    val status = assessment.status
    val statusLabel = when (status) {
        HomeAssessmentStatus.FIRST_CHECK -> stringResource(R.string.home_gallery_scope)
        HomeAssessmentStatus.LOADING -> stringResource(UiR.string.health_visual_loading)
        HomeAssessmentStatus.CHECKING -> stringResource(R.string.home_consumer_working)
        HomeAssessmentStatus.UNAVAILABLE -> stringResource(R.string.home_gallery_unavailable)
        HomeAssessmentStatus.UNASSESSED -> stringResource(UiR.string.health_visual_no_assessment)
        HomeAssessmentStatus.NO_FINDINGS -> stringResource(UiR.string.health_visual_no_findings)
        HomeAssessmentStatus.REVIEW -> stringResource(R.string.home_summary_needs_review)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 55.dp).padding(horizontal = 7.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Top
    ) {
        HomeSummaryShield(
            needsAttention = status == HomeAssessmentStatus.REVIEW ||
                status == HomeAssessmentStatus.UNAVAILABLE
        )
        Column(
            Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.home_summary_title),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 19.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink
            )
            Text(
                statusLabel,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                ),
                color = colors.muted
            )
            if (status == HomeAssessmentStatus.NO_FINDINGS &&
                (state.summary?.unassessed ?: 0) > 0
            ) {
                Text(
                    stringResource(R.string.home_gallery_checked_scope),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
            if (state.failed && !state.busy && !state.loading) {
                Text(
                    stringResource(state.failureMessageRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink
                )
            }
        }
    }
}

@Composable
private fun HomeSummaryFooter(state: HealthUiState, onRefresh: () -> Unit, onRetry: () -> Unit) {
    val colors = SecureXTheme.colors
    val saved = state.snapshot
    val enabled = !state.loading && !state.busy
    val retry = state.failed && enabled
    val label = when {
        retry -> UiR.string.health_retry
        state.busy -> R.string.home_check_in_progress
        saved != null -> R.string.home_gallery_check_again
        else -> R.string.home_gallery_start
    }
    val action: @Composable (Modifier) -> Unit = { modifier ->
        HomeSummaryAction(
            text = stringResource(label),
            onClick = if (retry) onRetry else onRefresh,
            icon = if (saved == null) SecureXIcons.Scan else R.drawable.home_ic_refresh,
            filled = saved == null,
            enabled = enabled,
            modifier = modifier,
            iconAtEnd = saved != null
        )
    }
    if (saved == null) {
        action(Modifier.fillMaxWidth())
        return
    }
    val timestamp: @Composable (Modifier) -> Unit = { modifier ->
        Row(
            modifier,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(SecureXIcons.Clock),
                null,
                Modifier.size(20.dp),
                tint = colors.ink
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    stringResource(R.string.home_summary_saved),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.muted
                )
                Text(
                    homeSavedDate(saved.checkedAtMillis),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.ink
                )
            }
        }
    }
    val largeText = LocalDensity.current.fontScale > 1.3f
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 11.dp)) {
        val actionWidth = minOf(124.dp, maxWidth * 0.43f)
        if (largeText || maxWidth < 270.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                timestamp(Modifier.fillMaxWidth())
                action(Modifier.align(Alignment.End))
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                timestamp(Modifier.weight(1f))
                VerticalDivider(Modifier.height(32.dp), color = colors.line)
                action(Modifier.width(actionWidth))
            }
        }
    }
}

@Composable
internal fun HomeSummaryAction(
    text: String,
    onClick: () -> Unit,
    icon: Int,
    filled: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    iconAtEnd: Boolean = false,
    onClickLabel: String? = null
) {
    val colors = SecureXTheme.colors
    val shape = if (compact) SecureXShapes.small else SecureXShapes.control
    val fill = when {
        !enabled -> colors.line
        filled -> colors.homeAction
        else -> colors.homeReading
    }
    val ink = when {
        !enabled -> colors.muted
        filled -> colors.onGold
        else -> colors.ink
    }
    val border = if (compact) colors.homeActionOutline else colors.line
    Box(
        modifier.heightIn(min = MinTouchTarget).clip(shape).clickable(
            enabled = enabled,
            role = Role.Button,
            onClickLabel = onClickLabel,
            onClick = onClick
        ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (compact) 28.dp else 36.dp)
                .background(fill, shape)
                .then(if (filled) Modifier else Modifier.border(1.dp, border, shape))
                .padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val glyph: @Composable () -> Unit = {
                Icon(
                    painterResource(icon),
                    null,
                    Modifier.size(if (compact) 13.dp else 18.dp),
                    tint = ink
                )
            }
            if (!iconAtEnd) glyph()
            Text(
                text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = if (compact) 12.sp else 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center,
                color = ink
            )
            if (iconAtEnd) glyph()
        }
    }
}

@Composable
internal fun HomeSummaryIcon(icon: Int, tileSize: Dp = 34.dp) {
    val colors = SecureXTheme.colors
    Box(
        Modifier.size(tileSize).background(colors.homeIconTile, SecureXShapes.small),
        Alignment.Center
    ) {
        Icon(painterResource(icon), null, Modifier.size(23.dp), tint = colors.ink)
    }
}

@Composable
internal fun HomeSummaryShield(needsAttention: Boolean, iconSize: Dp = 37.dp) {
    val colors = SecureXTheme.colors
    Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.home_ic_summary_shield),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = colors.ink
        )
        if (needsAttention) {
            Canvas(Modifier.size(iconSize)) {
                drawLine(
                    colors.homeGlyphAccent,
                    start = Offset(center.x, size.height * 0.32f),
                    end = Offset(center.x, size.height * 0.53f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    colors.homeGlyphAccent,
                    radius = 1.25.dp.toPx(),
                    center = Offset(
                        center.x,
                        size.height * 0.66f
                    )
                )
            }
        }
    }
}

@Composable
internal fun homeDate(millis: Long): String = "\u2066${secureXDateTime(millis, short = true)}\u2069"

@Composable
private fun homeSavedDate(millis: Long): String {
    val locale = LocalConfiguration.current.locales[0].withLatinDigits()
    val timePattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a"
    val date = Date(millis)
    val calendar = SimpleDateFormat("d MMM y", locale)
    val clock = SimpleDateFormat(timePattern, locale)
    return stringResource(
        R.string.home_summary_saved_value,
        calendar.format(date),
        "\u2066${clock.format(date)}\u2069"
    )
}
