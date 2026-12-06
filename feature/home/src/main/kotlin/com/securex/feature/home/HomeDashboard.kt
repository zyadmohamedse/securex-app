package com.securex.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme

@Composable
internal fun HomeQuickChecksHeading() {
    val colors = SecureXTheme.colors
    Column(Modifier.padding(horizontal = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(R.drawable.home_ic_quick),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.homeGlyphAccent
            )
            Text(
                stringResource(R.string.home_gallery_quick),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink
            )
        }
        Text(
            stringResource(R.string.home_summary_quick_caption),
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
            color = colors.muted
        )
    }
}

@Composable
internal fun HomeSupportingLinks(
    hasAssessment: Boolean,
    onGuide: () -> Unit,
    onAppAccess: () -> Unit,
    onAssessment: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xs)) {
        HomeSupportingLink(
            HomeUtilityGlyph.GUIDE,
            R.string.home_guide_title,
            R.string.home_summary_guide_caption,
            onGuide
        )
        HomeSupportingLink(
            HomeUtilityGlyph.APPS,
            R.string.home_domain_apps,
            R.string.home_summary_apps_caption,
            onAppAccess
        )
        if (hasAssessment) {
            HomeSupportingLink(
                HomeUtilityGlyph.ASSESSMENT,
                R.string.home_gallery_assessment,
                R.string.home_summary_assessment_caption,
                onAssessment
            )
        }
    }
}

@Composable
private fun HomeSupportingLink(
    icon: HomeUtilityGlyph,
    title: Int,
    supporting: Int,
    onClick: () -> Unit
) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().heightIn(min = 65.dp).shadow(2.dp, SecureXShapes.control)
            .background(colors.homeUtility)
            .border(1.dp, colors.line, SecureXShapes.control)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HomeUtilityIcon(icon)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink
            )
            Text(
                stringResource(supporting),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                ),
                color = colors.muted
            )
        }
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            null,
            Modifier.size(18.dp),
            tint = colors.ink
        )
    }
}

private enum class HomeUtilityGlyph(val accent: String, val ink: String) {
    GUIDE(
        "M2 18 V4 Q7 2 12 6 Q17 2 22 4 V18",
        "M2 18 Q7 16 12 21 Q17 16 22 18 M12 6 V21"
    ),
    APPS(
        "M3 3 H9 V9 H3 Z M15 3 H21 V9 H15 Z M15 15 H21 V21 H15 Z",
        "M3 15 H9 V21 H3 Z"
    ),
    ASSESSMENT(
        "M4 21 V14 H7 V21 Z M10.5 21 V5 H13.5 V21 Z M17 21 V10 H20 V21 Z",
        "M4 21 V17 M10.5 21 V12"
    )
}

@Composable
private fun HomeUtilityIcon(glyph: HomeUtilityGlyph) {
    val colors = SecureXTheme.colors
    val accent = remember(glyph) { PathParser().parsePathString(glyph.accent).toPath() }
    val ink = remember(glyph) { PathParser().parsePathString(glyph.ink).toPath() }
    Box(
        Modifier.size(38.dp).background(colors.homeIconTile, SecureXShapes.control),
        Alignment.Center
    ) {
        Canvas(Modifier.size(24.dp)) {
            val stroke = Stroke(width = 1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            scale(size.width / 24f, pivot = Offset.Zero) {
                drawPath(accent, colors.homeGlyphAccent, style = stroke)
                drawPath(ink, colors.ink, style = stroke)
            }
        }
    }
}
