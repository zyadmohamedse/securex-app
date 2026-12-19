package com.securex.feature.analyze.apk

import androidx.compose.runtime.Composable
import com.securex.core.domain.apk.ApkInspectionStage
import com.securex.core.model.apk.ApkCapability
import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkMalwareCampaign
import com.securex.core.model.apk.ApkMalwareCheck
import com.securex.core.model.apk.ApkManifestEvidence
import com.securex.core.model.apk.ApkPublisherCheck
import com.securex.core.model.apk.ApkReference

/** Synthetic visuals for the approved examples. No files are opened or matched. */
@Composable
fun RenderApkGalleryFixture(name: String) {
    val manifest = ApkManifestEvidence(
        packageName = "com.example.fixture",
        versionCode = 1,
        publisher = ApkPublisherCheck.NO_REFERENCE,
        capabilities = setOf(ApkCapability.READ_SMS)
    )
    val state = when (name) {
        "apk-reading", "apk-working", "apk-declarations" -> ApkUiState(
            working = true,
            stage = when (name) {
                "apk-reading" -> ApkInspectionStage.READING
                "apk-declarations" -> ApkInspectionStage.DECLARATIONS
                else -> ApkInspectionStage.FINGERPRINT
            },
            displayName = "sample.apk"
        )

        "apk-result" -> ApkUiState(
            displayName = "sample.apk",
            result = ApkInspection.Report(
                ApkMalwareCheck.NoKnownMatch(124_770, "fixture"),
                manifest
            )
        )

        "apk-match" -> ApkUiState(
            displayName = "sample.apk",
            result = ApkInspection.Report(
                ApkMalwareCheck.KnownMatch(ApkMalwareCampaign.ZIMPERIUM_ZLABS, "fixture"),
                manifest
            )
        )

        "apk-publisher" -> ApkUiState(reference = ApkReference.SIGNAL_WEBSITE)

        "apk-picker-error" -> ApkUiState(pickerUnavailable = true)

        "apk-too-large" -> ApkUiState(result = ApkInspection.TooLarge)

        "apk-unavailable" -> ApkUiState(
            displayName = "sample.apk",
            result = ApkInspection.Report(ApkMalwareCheck.Unavailable, null)
        )

        "apk-unreadable" -> ApkUiState(result = ApkInspection.Unreadable)

        else -> ApkUiState()
    }
    ApkInspectionScreen(state, {}, {}, {}, {}, animateScan = false)
}
