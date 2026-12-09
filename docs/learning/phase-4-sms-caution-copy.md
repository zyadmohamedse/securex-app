# Phase 4 SMS verification guidance

**7 December 2026.** The SMS results screen now shows **Verify before acting** for review and inconclusive verdicts. It uses the corresponding Arabic resource when the locale is Arabic. The inconclusive result explains the evidence limit. Both results retain the existing recommendation to open the issuer's official app directly.

The change is in the scanner presentation and its localized resources. The result takes its verdict and actions from the existing domain policy. The alert lab and experimental classifiers run in the separate SecureX-ML workspace. The production scanner continues to use the detector binding and local rules described in [ADR-0006](../adr/0006-sms-analysis-without-model.md).

## Verification

The scanner debug library built and all nine host tests passed. Scanner lint reported no issues, using cached lint output for the untouched dependencies. The new Compose checks verify the caution title and independent verification instruction in English and Arabic. Existing tests cover explicit confirmation on shared text, link details and ViewModel behavior. No phone was used to verify this change.

From the app root, run the scanner tasks with a cached Android SDK and Gradle environment.

    .\gradlew.bat --offline :feature:smsscanner:assembleDebug :feature:smsscanner:testDebugUnitTest
    .\gradlew.bat --offline :feature:smsscanner:lintDebug

Device share, large-text and TalkBack walkthroughs remain part of the phone verification. See the [desktop replay guide](../../SecureX-ML/SecureX%20ML%20SMS/docs/learning/phase-sms-manual-caution-desktop.md) for English false-warning and narrow alert-lab results.
