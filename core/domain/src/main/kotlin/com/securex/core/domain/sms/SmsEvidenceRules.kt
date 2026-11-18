package com.securex.core.domain.sms

import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import javax.inject.Inject

/** Limited phrase observations, not an intent classifier. Negation and quoted text may match. */
class SmsEvidenceRules @Inject constructor(private val normalizer: SmsTextNormalizer) {
    fun evaluate(message: String): List<Evidence> {
        val text = normalizer.ruleText(message)
        val urgency = urgencyPattern.containsMatchIn(text)
        val otp = otpPattern.containsMatchIn(text)
        val credentials = credentialsPattern.containsMatchIn(text)
        val payment = urgency && paymentPattern.containsMatchIn(text)
        val impersonation = impersonationPattern.containsMatchIn(text)
        return buildList {
            if (urgency) add(Evidence(EvidenceType.SMS_URGENCY, EvidenceSource.HEURISTIC))
            if (otp) add(Evidence(EvidenceType.SMS_OTP_REQUEST, EvidenceSource.HEURISTIC))
            if (credentials) {
                add(
                    Evidence(EvidenceType.SMS_CREDENTIAL_REQUEST, EvidenceSource.HEURISTIC)
                )
            }
            if (payment) add(Evidence(EvidenceType.SMS_PAYMENT_PRESSURE, EvidenceSource.HEURISTIC))
            if (impersonation) {
                add(
                    Evidence(EvidenceType.SMS_IMPERSONATION, EvidenceSource.HEURISTIC)
                )
            }
        }
    }

    private val urgencyPattern =
        wordPattern(
            "urgent|immediately|within \\d+ (?:minutes|hours)|act now|عاجل|فورا|خلال \\d+ (?:دقائق|ساعات)"
        )
    private val otpPattern =
        wordPattern(
            "(?:send|share|provide|reply with)(?![\\p{L}\\p{N}]).{0,40}(?<![\\p{L}\\p{N}])(?:otp|verification code|one.time password)|(?:ارسل|أرسل|شارك|زودنا)(?![\\p{L}\\p{N}]).{0,40}(?<![\\p{L}\\p{N}])(?:رمز التحقق|رمز التأكيد|كود التحقق)"
        )
    private val credentialsPattern =
        wordPattern(
            "(?:send|share|provide|enter|confirm)(?![\\p{L}\\p{N}]).{0,40}(?<![\\p{L}\\p{N}])(?:password|login details|card number|pin)|(?:ارسل|أرسل|ادخل|أدخل|شارك)(?![\\p{L}\\p{N}]).{0,40}(?<![\\p{L}\\p{N}])(?:كلمة المرور|رقم البطاقة|الرقم السري)"
        )
    private val paymentPattern = wordPattern("pay|payment|transfer|fee|ادفع|دفع|حول|تحويل|رسوم")
    private val impersonationPattern =
        wordPattern(
            "(?:we are|this is|from) (?:your bank|the bank|customer support|the police)|(?:نحن|معك|من) (?:البنك|خدمة العملاء|الشرطة)"
        )

    private fun wordPattern(expression: String) =
        Regex("(?<![\\p{L}\\p{N}])(?:$expression)(?![\\p{L}\\p{N}])")
}
