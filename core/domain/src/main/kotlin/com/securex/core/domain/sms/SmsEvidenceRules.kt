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
        val otp = otpPattern.requestedIn(text)
        val credentials = credentialsPattern.requestedIn(text)
        val remoteAccess = remotePattern.requestedIn(text)
        val redirect = redirectPattern.requestedIn(text)
        val payment = urgency && paymentPattern.containsMatchIn(text)
        val impersonation = impersonationPattern.containsMatchIn(text)
        return buildList {
            if (remoteAccess) {
                add(
                    Evidence(EvidenceType.SMS_REMOTE_ACCESS, EvidenceSource.HEURISTIC)
                )
            }
            if (redirect) {
                add(
                    Evidence(EvidenceType.SMS_MONEY_REDIRECTION, EvidenceSource.HEURISTIC)
                )
            }
            if (otp) add(Evidence(EvidenceType.SMS_OTP_REQUEST, EvidenceSource.HEURISTIC))
            if (credentials) {
                add(
                    Evidence(EvidenceType.SMS_CREDENTIAL_REQUEST, EvidenceSource.HEURISTIC)
                )
            }
            if (payment) add(Evidence(EvidenceType.SMS_PAYMENT_PRESSURE, EvidenceSource.HEURISTIC))
            if (urgency) add(Evidence(EvidenceType.SMS_URGENCY, EvidenceSource.HEURISTIC))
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

    // Suppress direct warnings only. Keep checking for later, independent requests.
    private fun Regex.requestedIn(text: String): Boolean = findAll(text).any { match ->
        val start = match.range.first
        !negation.containsMatchIn(text.substring(maxOf(0, start - 40), start))
    }

    private val negation = Regex(
        """(?<![\p{L}\p{N}])(?:never|do not|don['’]t|will not|won['’]t|لا|لن|مش|اوعى|أوعى)\s+(?:ever\s+|أبدا\s+)?$"""
    )
    private val gap = """(?![\p{L}\p{N}])[^.!?؟،;؛]{0,40}?(?<![\p{L}\p{N}])"""
    private val otpPattern = wordPattern(
        """(?:send|share|provide|reply with|forward|tell me|read out|read back|give me)$gap""" +
            """(?:otp|verification code|security code|login code""" +
            """|one[- ]time (?:password|code|passcode)|code we sent)|""" +
            """(?:ارسل|أرسل|شارك|زودنا|ابعت|إبعت|ابعتلي|ابعث|هات|قوللي|قولي|اقرأ|اديني)$gap""" +
            """(?:رمز التحقق|رمز التأكيد|كود التحقق|كود التأكيد|الكود اللي (?:وصلك|جالك)|رمز الدخول|otp)"""
    )
    private val credentialsPattern = wordPattern(
        """(?:send|share|provide|enter|confirm|reply with|give me)$gap""" +
            """(?:password|login details|card number|pin|cvv|cvc|card security code)|""" +
            """(?:ارسل|أرسل|ادخل|أدخل|شارك|ابعت|ابعتلي|قوللي|قولي|هات)$gap""" +
            """(?:كلمة المرور|رقم البطاقة|الرقم السري|الباسورد|رقم الكارت|cvv|cvc)"""
    )
    private val remotePattern = wordPattern(
        """(?:install|download|open|run)$gap""" +
            """(?:anydesk|teamviewer|quicksupport|rustdesk|remote desktop)|""" +
            """(?:allow|grant|enable|give me)$gap(?:remote access|remote control)|""" +
            """(?:نزل|حمل|ثبت|افتح|سطب)$gap""" +
            """(?:anydesk|teamviewer|quicksupport|rustdesk|اني ديسك|أني ديسك|تيم فيور)|""" +
            """(?:اسمح|فعل|امنح)$gap(?:بالتحكم عن بعد|التحكم عن بعد|الوصول عن بعد)"""
    )
    private val redirectPattern = wordPattern(
        """(?:transfer|move|send|wire)$gap(?:safe|secure|holding|temporary) account|""" +
            """(?:حول|انقل|ابعت|ارسل|أرسل)$gap(?:لحساب|حساب|للحساب|الحساب) (?:آمن|امن|مؤقت|الآمن|المؤقت)"""
    )
    private val paymentPattern = wordPattern("pay|payment|transfer|fee|ادفع|دفع|حول|تحويل|رسوم")
    private val impersonationPattern =
        wordPattern(
            "(?:we are|this is|from) (?:your bank|the bank|customer support|the police)|(?:نحن|معك|من) (?:البنك|خدمة العملاء|الشرطة)"
        )

    private fun wordPattern(expression: String) =
        Regex("(?<![\\p{L}\\p{N}])(?:$expression)(?![\\p{L}\\p{N}])")
}
