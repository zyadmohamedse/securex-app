package com.securex.core.designsystem.theme

import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** Keep the selected language and RTL; use the owner's 0–9 numbering convention everywhere. */
@Composable
internal fun LatinNumbering(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val original = LocalConfiguration.current
    val configuration = remember(original) {
        Configuration(original).apply {
            setLocales(
                LocaleList(
                    *Array(original.locales.size()) { index ->
                        original.locales[index].withLatinDigits()
                    }
                )
            )
        }
    }
    val localized = remember(context, configuration) {
        android.view.ContextThemeWrapper(context, 0).apply {
            applyOverrideConfiguration(configuration)
        }
    }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides configuration,
        content = content
    )
}

fun Locale.withLatinDigits(): Locale =
    Locale.Builder().setLocale(this).setUnicodeLocaleKeyword("nu", "latn").build()

/** Resource and date formatting share the language and numeral system; no process-global locale. */
@Composable
fun secureXDateTime(millis: Long, short: Boolean = false): String {
    val locale = LocalConfiguration.current.locales[0].withLatinDigits()
    val style = if (short) DateFormat.SHORT else DateFormat.DEFAULT
    // Android's Arabic short dates embed RTL marks between numeric fields. The UI isolates
    // dates as LTR, so remove those formatter marks to keep the original field order readable.
    return DateFormat.getDateTimeInstance(style, style, locale).format(Date(millis))
        .filterNot { it == '\u200e' || it == '\u200f' || it == '\u061c' }
}

@Composable
fun secureXDate(millis: Long): String = DateFormat.getDateInstance(
    DateFormat.LONG,
    LocalConfiguration.current.locales[0].withLatinDigits()
).format(Date(millis))
