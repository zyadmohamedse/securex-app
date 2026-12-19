package com.securex.feature.analyze.apk

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.apk.ApkCapability
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkMalwareCampaign
import com.securex.core.model.apk.ApkMalwareCheck
import com.securex.core.model.apk.ApkManifestEvidence
import com.securex.core.model.apk.ApkPublisherCheck
import com.securex.core.model.apk.ApkReference
import com.securex.core.ui.content.ContentDisclosure
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentRow
import com.securex.feature.analyze.R

@Composable
internal fun ApkReport(
    report: ApkInspection.Report,
    state: ApkUiState,
    onOfficialSource: (ApkReference) -> Unit
) {
    val malware = report.malware
    val title = when (malware) {
        is ApkMalwareCheck.KnownMatch -> if (malware.campaign == ApkMalwareCampaign.DROIDWARE_V2) {
            R.string.apk_malware_dataset_match
        } else {
            R.string.apk_malware_match
        }

        is ApkMalwareCheck.NoKnownMatch -> R.string.apk_malware_no_match

        ApkMalwareCheck.Unavailable -> R.string.apk_malware_unavailable
    }
    val summary = when (malware) {
        is ApkMalwareCheck.KnownMatch -> R.string.content_apk_match_summary
        is ApkMalwareCheck.NoKnownMatch -> R.string.content_apk_catalog_limit
        ApkMalwareCheck.Unavailable -> R.string.apk_malware_unavailable_body
    }
    ApkComparisonHeader(
        title = stringResource(title),
        summary = stringResource(summary),
        file = state.displayName,
        check = malware
    )
    when (malware) {
        is ApkMalwareCheck.KnownMatch -> ApkMatchWarning(malware.campaign)

        is ApkMalwareCheck.NoKnownMatch -> ContentNote(
            Art.drawable.sx_solar_info,
            stringResource(R.string.apk_review_caution),
            Tone.CAUTION
        )

        ApkMalwareCheck.Unavailable -> Unit
    }
    ApkFingerprintDetails(malware)
    val manifest = report.manifest
    if (manifest != null) {
        ApkManifestDetails(manifest, state, malware is ApkMalwareCheck.KnownMatch, onOfficialSource)
    } else {
        ContentNote(Art.drawable.sx_solar_info, stringResource(R.string.apk_metadata_unavailable))
    }
}

@Composable
private fun ApkFingerprintDetails(check: ApkMalwareCheck) {
    val version = when (check) {
        is ApkMalwareCheck.KnownMatch -> check.version
        is ApkMalwareCheck.NoKnownMatch -> check.version
        ApkMalwareCheck.Unavailable -> return
    }
    ContentDisclosure(
        title = stringResource(R.string.apk_review_fingerprints),
        icon = Art.drawable.sx_solar_fingerprint,
        supporting = if (check is ApkMalwareCheck.NoKnownMatch) {
            stringResource(R.string.apk_malware_no_match_body, check.referenceCount)
        } else {
            stringResource(R.string.content_apk_full_match)
        }
    ) {
        if (check is ApkMalwareCheck.KnownMatch) {
            ContentNote(
                Art.drawable.sx_solar_guide,
                stringResource(
                    R.string.content_apk_match_source,
                    stringResource(check.campaign.labelRes)
                )
            )
        } else {
            ContentNote(Art.drawable.sx_solar_info, stringResource(R.string.apk_review_exact_only))
        }
        Text(
            stringResource(R.string.apk_review_version, version),
            color = SecureXTheme.colors.muted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ApkMatchWarning(campaign: ApkMalwareCampaign) {
    val warning = when (campaign) {
        ApkMalwareCampaign.DROIDWARE_V2 -> stringResource(R.string.apk_malware_droidware_body)
        ApkMalwareCampaign.ZIMPERIUM_ZLABS -> stringResource(R.string.apk_malware_zimperium_body)
        else -> stringResource(R.string.apk_malware_match_body, stringResource(campaign.labelRes))
    }
    ContentNote(SecureXIcons.Alert, warning, Tone.REVIEW)
}

@Composable
private fun ApkManifestDetails(
    report: ApkManifestEvidence,
    state: ApkUiState,
    knownMatch: Boolean,
    onOfficialSource: (ApkReference) -> Unit
) {
    val title = when (report.publisher) {
        ApkPublisherCheck.MATCH -> R.string.apk_match
        ApkPublisherCheck.DIFFERENT_PACKAGE -> R.string.apk_different_package
        ApkPublisherCheck.DIFFERENT_SIGNER -> R.string.apk_different_signer
        ApkPublisherCheck.NO_REFERENCE -> R.string.apk_no_reference
        ApkPublisherCheck.SIGNATURE_UNAVAILABLE -> R.string.apk_signature_unavailable
    }
    val description = when (report.publisher) {
        ApkPublisherCheck.MATCH -> R.string.apk_match_body
        ApkPublisherCheck.NO_REFERENCE -> R.string.content_apk_no_publisher
        else -> R.string.apk_mismatch_body
    }
    val reference = state.reference
    val showPublisher = !knownMatch || report.publisher != ApkPublisherCheck.NO_REFERENCE
    Column {
        if (showPublisher) {
            ContentRow(
                publisherSymbol(report.publisher),
                stringResource(title),
                stringResource(description),
                tone = if (reference != null &&
                    report.publisher != ApkPublisherCheck.MATCH
                ) {
                    Tone.CAUTION
                } else {
                    Tone.NEUTRAL
                }
            )
        }
        if (reference != null && report.publisher != ApkPublisherCheck.MATCH) {
            ContentRow(
                Art.drawable.sx_solar_globe,
                stringResource(R.string.apk_official_source),
                modifier = Modifier.clickable(role = Role.Button) { onOfficialSource(reference) },
                trailing = {
                    Icon(
                        painterResource(SecureXIcons.ChevronForward),
                        null,
                        Modifier.size(16.dp),
                        tint = SecureXTheme.colors.muted
                    )
                }
            )
        }
        if (state.officialSourceUnavailable) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(R.string.apk_browser_unavailable),
                Tone.CAUTION
            )
        }
        ContentDivider()
        ContentDisclosure(
            stringResource(
                if (knownMatch) {
                    R.string.content_apk_permissions
                } else {
                    R.string.content_apk_declarations_title
                }
            ),
            icon = Art.drawable.sx_solar_checklist,
            supporting = if (knownMatch) null else stringResource(report.capabilities.summaryRes)
        ) {
            val colors = SecureXTheme.colors
            val body = MaterialTheme.typography.bodySmall
            Text(
                stringResource(R.string.apk_package, report.packageName),
                style = body,
                color = colors.ink
            )
            Text(
                stringResource(R.string.apk_version, report.versionCode.toString()),
                style = body,
                color = colors.ink
            )
            if (report.capabilities.isEmpty()) {
                Text(stringResource(R.string.apk_access_empty), style = body, color = colors.ink)
            }
            if (report.publisher == ApkPublisherCheck.NO_REFERENCE) {
                Text(
                    stringResource(R.string.apk_no_reference_body),
                    style = body,
                    color = colors.ink
                )
            }
            ApkCapability.entries.filter { it in report.capabilities }.forEach {
                val text = when (it) {
                    ApkCapability.ACCESSIBILITY_SERVICE -> R.string.apk_accessibility
                    ApkCapability.READ_SMS -> R.string.apk_read_sms
                    ApkCapability.RECEIVE_SMS -> R.string.apk_receive_sms
                }
                Text(stringResource(text), style = body, color = colors.ink)
            }
            ContentNote(SecureXIcons.Info, stringResource(R.string.apk_result_scope))
        }
    }
}

internal fun publisherSymbol(check: ApkPublisherCheck): Int = when (check) {
    ApkPublisherCheck.MATCH -> Art.drawable.sx_solar_protection
    ApkPublisherCheck.NO_REFERENCE, ApkPublisherCheck.SIGNATURE_UNAVAILABLE -> SecureXIcons.Question
    ApkPublisherCheck.DIFFERENT_PACKAGE, ApkPublisherCheck.DIFFERENT_SIGNER -> SecureXIcons.Alert
}

private val Set<ApkCapability>.summaryRes: Int
    get() = when (singleOrNull()) {
        ApkCapability.READ_SMS -> R.string.content_apk_declared_read
        ApkCapability.RECEIVE_SMS -> R.string.content_apk_declared_receive
        ApkCapability.ACCESSIBILITY_SERVICE -> R.string.content_apk_declared_service
        null -> R.string.content_apk_declared_scope
    }

private val ApkMalwareCampaign.labelRes: Int
    get() = when (this) {
        ApkMalwareCampaign.SPYLOAN -> R.string.apk_campaign_spyloan
        ApkMalwareCampaign.PROMPTSPY_REPORT -> R.string.apk_campaign_promptspy
        ApkMalwareCampaign.PROSPY_TOSPY -> R.string.apk_campaign_prospy
        ApkMalwareCampaign.BADBAZAAR -> R.string.apk_campaign_bad_bazaar
        ApkMalwareCampaign.EVILVIDEO -> R.string.apk_campaign_evil_video
        ApkMalwareCampaign.GRAVITYRAT -> R.string.apk_campaign_gravity_rat
        ApkMalwareCampaign.KAMRAN -> R.string.apk_campaign_kamran
        ApkMalwareCampaign.NGATE -> R.string.apk_campaign_ngate
        ApkMalwareCampaign.VAJRASPY -> R.string.apk_campaign_vajra_spy
        ApkMalwareCampaign.GHOSTCHAT -> R.string.apk_campaign_ghost_chat
        ApkMalwareCampaign.DROIDWARE_V2 -> R.string.content_apk_source_droidware
        ApkMalwareCampaign.ZIMPERIUM_ZLABS -> R.string.content_apk_source_zimperium
    }
