package com.securex.core.domain.sms

import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

class SmsTextNormalizer @Inject constructor() {
    /** NFC preserves meaning; no transliteration, Arabic letter substitution or URL rewriting. */
    fun normalize(text: String): String = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)

    /** Derived rule-search view only. Never used for URLs or replacing the displayed message. */
    fun ruleText(text: String): String = normalize(text).lowercase(Locale.ROOT)
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
        .replace(invisibleSeparators, "")
        .replace(Regex("\\s+"), " ")

    companion object {
        const val MAX_LENGTH = 6000
        private val invisibleSeparators = Regex("[\u200B\u2060\uFEFF]")
    }
}
