package com.securex.feature.home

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
            QuickMark.GUIDE,
            R.string.home_guide_title,
            R.string.home_summary_guide_caption,
            onGuide
        )
        HomeSupportingLink(
            QuickMark.APPS,
            R.string.home_domain_apps,
            R.string.home_summary_apps_caption,
            onAppAccess
        )
        if (hasAssessment) {
            HomeSupportingLink(
                QuickMark.ASSESSMENT,
                R.string.home_gallery_assessment,
                R.string.home_summary_assessment_caption,
                onAssessment
            )
        }
    }
}

@Composable
private fun HomeSupportingLink(
    icon: QuickMark,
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
        Box(
            Modifier.size(38.dp).background(colors.homeIconTile, SecureXShapes.control),
            contentAlignment = Alignment.Center
        ) {
            HomeQuickMark(icon, iconSize = 27.dp)
        }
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
