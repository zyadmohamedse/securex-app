package com.securex.core.domain.url

import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import javax.inject.Inject

/** Bounded offline indicators. None proves that a destination is malicious. */
class UrlEvidenceRules @Inject constructor() {
    fun evaluate(url: ParsedUrl): List<Evidence> = buildList {
        fun record(type: EvidenceType, source: EvidenceSource = EvidenceSource.HEURISTIC) {
            add(Evidence(type, source))
        }
        if (url.isIpAddress) record(EvidenceType.IP_ADDRESS_HOST, EvidenceSource.RULE)
        if (url.asciiHost.split('.').any {
                it.startsWith("xn--")
            }
        ) {
            record(EvidenceType.INTERNATIONALIZED_HOST, EvidenceSource.RULE)
        }
        if (url.unicodeHost.split(
                '.'
            ).any(::hasMixedScripts)
        ) {
            record(EvidenceType.MIXED_SCRIPT_HOST)
        }
        if (!url.isIpAddress &&
            url.asciiHost.split('.').size >= 5
        ) {
            record(EvidenceType.DEEP_SUBDOMAINS)
        }
        if (url.hasUserInfo) record(EvidenceType.USER_INFO_TRICK, EvidenceSource.RULE)
        if (url.port >= 0 &&
            url.port != (
                if (url.scheme ==
                    "https"
                ) {
                    443
                } else {
                    80
                }
                )
        ) {
            record(EvidenceType.UNUSUAL_PORT, EvidenceSource.RULE)
        }
        if (url.asciiHost in shorteners) record(EvidenceType.SHORTENED_URL)
        if (brands.any { (brand, domains) ->
                val mentionsBrand = url.asciiHost.split('.', '-').any { it == brand }
                mentionsBrand &&
                    domains.none { url.asciiHost == it || url.asciiHost.endsWith(".$it") }
            }
        ) {
            record(EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN)
        }
    }

    private fun hasMixedScripts(label: String): Boolean {
        val scripts = label.codePoints().toArray().filter(Character::isLetter)
            .map(Character.UnicodeScript::of).filter {
                it != Character.UnicodeScript.COMMON &&
                    it != Character.UnicodeScript.INHERITED
            }.toSet()
        return Character.UnicodeScript.LATIN in scripts &&
            scripts.any {
                it == Character.UnicodeScript.CYRILLIC ||
                    it == Character.UnicodeScript.GREEK
            }
    }

    companion object {
        private val shorteners =
            setOf("bit.ly", "t.co", "tinyurl.com", "goo.gl", "ow.ly", "is.gd", "buff.ly", "cutt.ly")
        private val brands = mapOf(
            "paypal" to setOf("paypal.com", "paypal.me"),
            "google" to setOf("google.com"),
            "microsoft" to setOf("microsoft.com", "microsoftonline.com"),
            "apple" to setOf("apple.com", "icloud.com")
        )
    }
}
