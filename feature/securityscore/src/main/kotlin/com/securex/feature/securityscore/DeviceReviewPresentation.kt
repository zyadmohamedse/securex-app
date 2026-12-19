package com.securex.feature.securityscore

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.theme.withLatinDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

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
