package com.securex.feature.securityscore

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryGoldLine
import com.securex.core.designsystem.theme.galleryHighlight
import com.securex.core.designsystem.theme.withLatinDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@Composable
internal fun DeviceReviewLead(title: String, subtitle: String, icon: Int) {
    val colors = SecureXTheme.colors
    SecureXCard(
        Modifier.border(1.dp, colors.galleryGoldLine, SecureXShapes.card),
        containerColor = colors.galleryHighlight,
        contentPadding = 13.dp
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 100.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.ink)
            }
            Box(Modifier.size(95.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(77.dp).background(colors.gold.copy(alpha = .26f), CircleShape))
                Box(
                    Modifier.size(68.dp, 54.dp).background(colors.paper, SecureXShapes.control)
                        .border(2.dp, colors.ink, SecureXShapes.control),
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalDivider(
                        Modifier.align(Alignment.TopCenter).padding(top = 11.dp),
                        color = colors.line
                    )
                    Icon(
                        painterResource(icon),
                        null,
                        Modifier.size(24.dp).padding(top = 4.dp),
                        tint = colors.ink
                    )
                }
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(end = 53.dp, bottom = 10.dp)
                        .size(33.dp).background(colors.gold, SecureXShapes.control)
                        .border(2.dp, colors.ink, SecureXShapes.control),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(icon), null, Modifier.size(17.dp), tint = colors.onGold)
                }
            }
        }
    }
}

@Composable
internal fun DeviceReviewStatus(text: String, tone: Tone) {
    val colors = tone.colors()
    Text(
        text,
        Modifier.background(
            colors.container,
            SecureXShapes.control
        ).padding(horizontal = 8.dp, vertical = 5.dp),
        color = colors.accent,
        style = MaterialTheme.typography.labelSmall
    )
}

@Composable
internal fun deviceReviewDay(millis: Long, includeTodayDate: Boolean = false): String {
    val today = DateUtils.isToday(millis)
    if (today && !includeTodayDate) return stringResource(R.string.gallery_review_today)
    val locale = LocalConfiguration.current.locales[0].withLatinDigits()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val record = Calendar.getInstance().apply { timeInMillis = millis }
    val includeYear = record.get(Calendar.YEAR) != currentYear
    val pattern = if (locale.language == "ar") {
        val dayAndMonth = "\u2066d\u2069\u00a0MMMM"
        if (includeYear) "$dayAndMonth \u2066y\u2069" else dayAndMonth
    } else {
        if (includeYear) "MMMM d, y" else "MMMM d"
    }
    val date = SimpleDateFormat(pattern, locale).format(Date(millis))
    return if (today) {
        stringResource(
            R.string.gallery_review_day_time,
            stringResource(R.string.gallery_review_today),
            date
        )
    } else {
        date
    }
}

@Composable
internal fun deviceReviewTime(millis: Long): String {
    val locale = LocalConfiguration.current.locales[0].withLatinDigits()
    val time = SimpleDateFormat("HH:mm", locale).format(Date(millis))
    return "\u2066$time\u2069"
}

@Composable
internal fun deviceReviewWhen(millis: Long): String = stringResource(
    R.string.gallery_review_day_time,
    deviceReviewDay(millis),
    deviceReviewTime(millis)
)
