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
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import com.securex.core.ui.content.ContentSubject
import com.securex.feature.analyze.R

@Composable
internal fun ApkReport(
    report: ApkInspection.Report,
    state: ApkUiState,
    onOfficialSource: (ApkReference) -> Unit
) {
    val malware = report.malware
    val (icon, title, caption, tone) = when (malware) {
        is ApkMalwareCheck.KnownMatch -> ApkHeadline(
            SecureXIcons.Alert,
            if (malware.campaign ==
                ApkMalwareCampaign.DROIDWARE_V2
            ) {
                R.string.apk_malware_dataset_match
            } else {
                R.string.apk_malware_match
            },
            R.string.content_apk_match_summary,
            Tone.REVIEW
        )

        is ApkMalwareCheck.NoKnownMatch -> ApkHeadline(
            SecureXIcons.Search,
            R.string.apk_malware_no_match,
            R.string.apk_malware_no_match_body,
            Tone.INFO
        )

        ApkMalwareCheck.Unavailable -> ApkHeadline(
            SecureXIcons.File,
            R.string.apk_malware_unavailable,
            R.string.apk_malware_unavailable_body,
            Tone.CAUTION
        )
    }
    val summary = if (malware is ApkMalwareCheck.NoKnownMatch) {
        stringResource(caption, malware.referenceCount)
    } else {
        stringResource(caption)
    }
    ContentResultHero(icon, stringResource(title), summary, tone)
    ContentSubject(
        state.displayName ?: stringResource(R.string.content_apk_selected),
        forceLtr = state.displayName != null
    )
    when (malware) {
        is ApkMalwareCheck.KnownMatch -> ApkMatchWarning(malware.campaign)

        is ApkMalwareCheck.NoKnownMatch -> ContentNote(
            SecureXIcons.Info,
            stringResource(R.string.content_apk_catalog_limit)
        )

        ApkMalwareCheck.Unavailable -> Unit
    }
    val manifest = report.manifest
    if (manifest != null) {
        ApkManifestDetails(manifest, state, malware is ApkMalwareCheck.KnownMatch, onOfficialSource)
    } else {
        ContentNote(SecureXIcons.Info, stringResource(R.string.apk_metadata_unavailable))
    }
}

private data class ApkHeadline(val icon: Int, val title: Int, val caption: Int, val tone: Tone)

@Composable
private fun ApkMatchWarning(campaign: ApkMalwareCampaign) {
    val warning = when (campaign) {
        ApkMalwareCampaign.DROIDWARE_V2 -> stringResource(R.string.apk_malware_droidware_body)
        ApkMalwareCampaign.ZIMPERIUM_ZLABS -> stringResource(R.string.apk_malware_zimperium_body)
        else -> stringResource(R.string.apk_malware_match_body, stringResource(campaign.labelRes))
    }
    ContentNote(SecureXIcons.Alert, warning, Tone.REVIEW)
    ContentSectionTitle(stringResource(R.string.content_apk_match_details))
    ContentRow(
        SecureXIcons.File,
        stringResource(R.string.content_apk_full_match),
        stringResource(R.string.content_apk_match_source, stringResource(campaign.labelRes)),
        Tone.REVIEW
    )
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
                SecureXIcons.Shield,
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
                SecureXIcons.Link,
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
