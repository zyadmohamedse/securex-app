# Kotlin file index

484 Kotlin source and test files, grouped by Gradle module and source set.
The third column lists representative top-level declarations. Open the file for member functions and implementation.
See the [codebase guide](CODEBASE.md) for responsibilities, resource folders and end-to-end feature paths.

## Modules

[app](#app) · [benchmark](#benchmark) · [build-logic/convention](#build-logicconvention) · [core/data](#coredata) · [core/designsystem](#coredesignsystem) · [core/domain](#coredomain) · [core/ml](#coreml) · [core/model](#coremodel) · [core/security](#coresecurity) · [core/testing](#coretesting) · [core/ui](#coreui) · [feature/analyze](#featureanalyze) · [feature/applock](#featureapplock) · [feature/awareness](#featureawareness) · [feature/home](#featurehome) · [feature/onboarding](#featureonboarding) · [feature/permissioninspector](#featurepermissioninspector) · [feature/securityscore](#featuresecurityscore) · [feature/settings](#featuresettings) · [feature/smsscanner](#featuresmsscanner) · [feature/urlscanner](#featureurlscanner) · [feature/wifianalyzer](#featurewifianalyzer)

## app

[Module files](../app/) · [Build configuration](../app/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [MainActivity.kt](../app/src/main/kotlin/com/securex/MainActivity.kt) | `kotlin/com/securex` | `MainActivity` |
| [MainActivityViewModel.kt](../app/src/main/kotlin/com/securex/MainActivityViewModel.kt) | `kotlin/com/securex` | `MainUiState`, `MainActivityViewModel` |
| [SecureXApplication.kt](../app/src/main/kotlin/com/securex/SecureXApplication.kt) | `kotlin/com/securex` | `SecureXApplication` |
| [AppLockActivity.kt](../app/src/main/kotlin/com/securex/applock/AppLockActivity.kt) | `kotlin/com/securex/applock` | `AppLockActivity`, `enforcementMode` |
| [AppLockBiometrics.kt](../app/src/main/kotlin/com/securex/applock/AppLockBiometrics.kt) | `kotlin/com/securex/applock` | `Context.hasAppLockBiometrics`, `Context.showAppLockBiometricPrompt` |
| [AppLockExclusions.kt](../app/src/main/kotlin/com/securex/applock/AppLockExclusions.kt) | `kotlin/com/securex/applock` | `appLockExclusions` |
| [AppLockLabels.kt](../app/src/main/kotlin/com/securex/applock/AppLockLabels.kt) | `kotlin/com/securex/applock` | `appLockDisplayLabel` |
| [AppLockService.kt](../app/src/main/kotlin/com/securex/applock/AppLockService.kt) | `kotlin/com/securex/applock` | `AppLockRuntime`, `AppLockService`, `lockObservationEnabled` |
| [DeviceAppLockCard.kt](../app/src/main/kotlin/com/securex/applock/DeviceAppLockCard.kt) | `kotlin/com/securex/applock` | `DeviceAppLockCard` |
| [LockRecreation.kt](../app/src/main/kotlin/com/securex/applock/LockRecreation.kt) | `kotlin/com/securex/applock` | `configurationLockTarget` |
| [LockSettings.kt](../app/src/main/kotlin/com/securex/applock/LockSettings.kt) | `kotlin/com/securex/applock` | `appLockSettingsIntent`, `openAppLockSettings`, `ownAppLockAccessGranted` |
| [SystemAuthenticationSurface.kt](../app/src/main/kotlin/com/securex/applock/SystemAuthenticationSurface.kt) | `kotlin/com/securex/applock` | `isSystemAuthenticationSurface` |
| [ApkCheckDestination.kt](../app/src/main/kotlin/com/securex/navigation/ApkCheckDestination.kt) | `kotlin/com/securex/navigation` | `ApkCheckDestination` |
| [HealthSettingsNavigator.kt](../app/src/main/kotlin/com/securex/navigation/HealthSettingsNavigator.kt) | `kotlin/com/securex/navigation` | `openWifiSettings`, `openHealthSettings`, `openPrivateDnsSetup`, `openDeveloperOptions` and 1 more |
| [InspectorSettingsNavigator.kt](../app/src/main/kotlin/com/securex/navigation/InspectorSettingsNavigator.kt) | `kotlin/com/securex/navigation` | `packagePattern`, `openInspectedAppSettings`, `openSpecialAccessSettings`, `openInspectorIntent` |
| [IntroductionNavigation.kt](../app/src/main/kotlin/com/securex/navigation/IntroductionNavigation.kt) | `kotlin/com/securex/navigation` | `FirstRunNetworkDestination`, `finishIntroduction` |
| [SecureXNavHost.kt](../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt) | `kotlin/com/securex/navigation` | `SecureXNavHost`, `NavDestination.isWorkspace` |
| [TopLevelDestination.kt](../app/src/main/kotlin/com/securex/navigation/TopLevelDestination.kt) | `kotlin/com/securex/navigation` | `TopLevelDestination`, `NavController.navigateToTopLevel` |
| [TaskPreviewProtection.kt](../app/src/main/kotlin/com/securex/privacy/TaskPreviewProtection.kt) | `kotlin/com/securex/privacy` | `TaskPreviewProtection` |
| [SharedAnalysisIntake.kt](../app/src/main/kotlin/com/securex/share/SharedAnalysisIntake.kt) | `kotlin/com/securex/share` | `SharedAnalysisKind`, `SharedAnalysisInput`, `SharedAnalysisIntake` |
| [SecureXApp.kt](../app/src/main/kotlin/com/securex/ui/SecureXApp.kt) | `kotlin/com/securex/ui` | `SecureXApp`, `SecureXNavigationShell` |
| [StartupErrorScreen.kt](../app/src/main/kotlin/com/securex/ui/StartupErrorScreen.kt) | `kotlin/com/securex/ui` | `StartupErrorScreen` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ApkMalwarePresentationTest.kt](../app/src/test/kotlin/com/securex/ApkMalwarePresentationTest.kt) | `kotlin/com/securex` | `ApkMalwarePresentationTest` |
| [ContentGalleryRenderTest.kt](../app/src/test/kotlin/com/securex/ContentGalleryRenderTest.kt) | `kotlin/com/securex` | `ContentGalleryRenderTest` |
| [MainActivityViewModelTest.kt](../app/src/test/kotlin/com/securex/MainActivityViewModelTest.kt) | `kotlin/com/securex` | `MainActivityViewModelTest` |
| [NativeConsumerGalleryRenderTest.kt](../app/src/test/kotlin/com/securex/NativeConsumerGalleryRenderTest.kt) | `kotlin/com/securex` | `NativeConsumerGalleryRenderTest` |
| [ScanAuditRenderTest.kt](../app/src/test/kotlin/com/securex/ScanAuditRenderTest.kt) | `kotlin/com/securex` | `ScanAuditRenderTest` |
| [ScanDashboardIntegrationTest.kt](../app/src/test/kotlin/com/securex/ScanDashboardIntegrationTest.kt) | `kotlin/com/securex` | `ScanDashboardIntegrationTest` |
| [LockLaunchStateTest.kt](../app/src/test/kotlin/com/securex/applock/LockLaunchStateTest.kt) | `kotlin/com/securex/applock` | `LockLaunchStateTest` |
| [LockRecreationTest.kt](../app/src/test/kotlin/com/securex/applock/LockRecreationTest.kt) | `kotlin/com/securex/applock` | `LockRecreationTest` |
| [LockServiceLifecycleTest.kt](../app/src/test/kotlin/com/securex/applock/LockServiceLifecycleTest.kt) | `kotlin/com/securex/applock` | `LockServiceLifecycleTest` |
| [HealthSettingsNavigatorTest.kt](../app/src/test/kotlin/com/securex/navigation/HealthSettingsNavigatorTest.kt) | `kotlin/com/securex/navigation` | `HealthSettingsNavigatorTest` |
| [InspectorSettingsNavigatorTest.kt](../app/src/test/kotlin/com/securex/navigation/InspectorSettingsNavigatorTest.kt) | `kotlin/com/securex/navigation` | `InspectorSettingsNavigatorTest` |
| [TaskPreviewProtectionTest.kt](../app/src/test/kotlin/com/securex/privacy/TaskPreviewProtectionTest.kt) | `kotlin/com/securex/privacy` | `TaskPreviewProtectionTest` |
| [SharedAnalysisIntakeTest.kt](../app/src/test/kotlin/com/securex/share/SharedAnalysisIntakeTest.kt) | `kotlin/com/securex/share` | `SharedAnalysisIntakeTest` |
| [DefaultIconContrastTest.kt](../app/src/test/kotlin/com/securex/ui/DefaultIconContrastTest.kt) | `kotlin/com/securex/ui` | `DefaultIconContrastTest` |
| [NavigationShellTest.kt](../app/src/test/kotlin/com/securex/ui/NavigationShellTest.kt) | `kotlin/com/securex/ui` | `NavigationShellTest`, `ComposeTestActivityRule` |
| [PageMotionTest.kt](../app/src/test/kotlin/com/securex/ui/PageMotionTest.kt) | `kotlin/com/securex/ui` | `PageMotionTest` |

### Device tests

| File | Package path below `src/androidTest` | Declarations |
| --- | --- | --- |
| [AppLockLatencyDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/AppLockLatencyDeviceTest.kt) | `kotlin/com/securex` | `AppLockLatencyDeviceTest` |
| [AppLockRepositoryDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/AppLockRepositoryDeviceTest.kt) | `kotlin/com/securex` | `AppLockRepositoryDeviceTest` |
| [AppLockRotationDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/AppLockRotationDeviceTest.kt) | `kotlin/com/securex` | `AppLockRotationDeviceTest` |
| [BoundCredentialLatencyDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/BoundCredentialLatencyDeviceTest.kt) | `kotlin/com/securex` | `BoundCredentialLatencyDeviceTest` |
| [DeviceOnboarding.kt](../app/src/androidTest/kotlin/com/securex/DeviceOnboarding.kt) | `kotlin/com/securex` | `AndroidComposeTestRule` |
| [DeviceStartupTest.kt](../app/src/androidTest/kotlin/com/securex/DeviceStartupTest.kt) | `kotlin/com/securex` | `DeviceStartupTest` |
| [E8UrlIntegrationDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/E8UrlIntegrationDeviceTest.kt) | `kotlin/com/securex` | `E8UrlIntegrationDeviceTest` |
| [PatternGestureDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/PatternGestureDeviceTest.kt) | `kotlin/com/securex` | `PatternGestureDeviceTest` |
| [ReleaseNavigationDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/ReleaseNavigationDeviceTest.kt) | `kotlin/com/securex` | `ReleaseNavigationDeviceTest` |
| [StorageBoundaryDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/StorageBoundaryDeviceTest.kt) | `kotlin/com/securex` | `StorageBoundaryDeviceTest` |
| [UiAuditCaptureTest.kt](../app/src/androidTest/kotlin/com/securex/UiAuditCaptureTest.kt) | `kotlin/com/securex` | `UiAuditCaptureTest` |
| [WebRiskQuotaDeviceTest.kt](../app/src/androidTest/kotlin/com/securex/WebRiskQuotaDeviceTest.kt) | `kotlin/com/securex` | `WebRiskQuotaDeviceTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [AppLockRepairFixture.kt](../app/src/debug/kotlin/com/securex/AppLockRepairFixture.kt) | `kotlin/com/securex` | `AppLockRepairFixture` |
| [RepairAuditFixtures.kt](../app/src/debug/kotlin/com/securex/RepairAuditFixtures.kt) | `kotlin/com/securex` | `repairHealthFixture`, `RepairDeviceFixture`, `DeviceTabAuditFixture` |
| [UiAuditActivity.kt](../app/src/debug/kotlin/com/securex/UiAuditActivity.kt) | `kotlin/com/securex` | `UiAuditActivity` |

## benchmark

[Module files](../benchmark/) · [Build configuration](../benchmark/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [BaselineProfileGenerator.kt](../benchmark/src/main/java/com/securex/benchmark/BaselineProfileGenerator.kt) | `java/com/securex/benchmark` | `BaselineProfileGenerator` |
| [CameraPermissionDeviceTest.kt](../benchmark/src/main/java/com/securex/benchmark/CameraPermissionDeviceTest.kt) | `java/com/securex/benchmark` | `CameraPermissionDeviceTest` |
| [NavigationBenchmark.kt](../benchmark/src/main/java/com/securex/benchmark/NavigationBenchmark.kt) | `java/com/securex/benchmark` | `NavigationBenchmark` |
| [PrimaryNavigation.kt](../benchmark/src/main/java/com/securex/benchmark/PrimaryNavigation.kt) | `java/com/securex/benchmark` | `APP_PACKAGE`, `primaryNavigation` |
| [StartupBenchmark.kt](../benchmark/src/main/java/com/securex/benchmark/StartupBenchmark.kt) | `java/com/securex/benchmark` | `StartupBenchmark` |

## build-logic/convention

[Module files](../build-logic/convention/) · [Build configuration](../build-logic/convention/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AndroidApplicationConventionPlugin.kt](../build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt) | `kotlin` | `AndroidApplicationConventionPlugin` |
| [AndroidFeatureConventionPlugin.kt](../build-logic/convention/src/main/kotlin/AndroidFeatureConventionPlugin.kt) | `kotlin` | `AndroidFeatureConventionPlugin` |
| [AndroidLibraryComposeConventionPlugin.kt](../build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt) | `kotlin` | `AndroidLibraryComposeConventionPlugin` |
| [AndroidLibraryConventionPlugin.kt](../build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt) | `kotlin` | `AndroidLibraryConventionPlugin` |
| [AndroidTestConventionPlugin.kt](../build-logic/convention/src/main/kotlin/AndroidTestConventionPlugin.kt) | `kotlin` | `AndroidTestConventionPlugin` |
| [ArchitectureConventionPlugin.kt](../build-logic/convention/src/main/kotlin/ArchitectureConventionPlugin.kt) | `kotlin` | `ArchitectureConventionPlugin` |
| [HiltConventionPlugin.kt](../build-logic/convention/src/main/kotlin/HiltConventionPlugin.kt) | `kotlin` | `HiltConventionPlugin` |
| [JvmLibraryConventionPlugin.kt](../build-logic/convention/src/main/kotlin/JvmLibraryConventionPlugin.kt) | `kotlin` | `JvmLibraryConventionPlugin` |
| [ArchitectureGuard.kt](../build-logic/convention/src/main/kotlin/com/securex/buildlogic/ArchitectureGuard.kt) | `kotlin/com/securex/buildlogic` | `Project.installArchitectureGuard` |
| [SecureXBuildConfig.kt](../build-logic/convention/src/main/kotlin/com/securex/buildlogic/SecureXBuildConfig.kt) | `kotlin/com/securex/buildlogic` | `SecureXBuildConfig`, `Project.libs`, `VersionCatalog.lib` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ArchitectureGuardTest.kt](../build-logic/convention/src/test/kotlin/ArchitectureGuardTest.kt) | `kotlin` | `ArchitectureGuardTest` |

## core/data

[Module files](../core/data/) · [Build configuration](../core/data/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AndroidApkInspector.kt](../core/data/src/main/kotlin/com/securex/core/data/apk/AndroidApkInspector.kt) | `kotlin/com/securex/core/data/apk` | `AndroidApkInspector` |
| [ApkFingerprint.kt](../core/data/src/main/kotlin/com/securex/core/data/apk/ApkFingerprint.kt) | `kotlin/com/securex/core/data/apk` | `copyApkAndFingerprint` |
| [ApkInspectionModule.kt](../core/data/src/main/kotlin/com/securex/core/data/apk/ApkInspectionModule.kt) | `kotlin/com/securex/core/data/apk` | `ApkInspectionModule` |
| [AndroidAppLockRepository.kt](../core/data/src/main/kotlin/com/securex/core/data/applock/AndroidAppLockRepository.kt) | `kotlin/com/securex/core/data/applock` | `AndroidAppLockRepository` |
| [BoundLockCredential.kt](../core/data/src/main/kotlin/com/securex/core/data/applock/BoundLockCredential.kt) | `kotlin/com/securex/core/data/applock` | `BoundLockCredential`, `KeystoreLockCredential` |
| [EncryptedLockFile.kt](../core/data/src/main/kotlin/com/securex/core/data/applock/EncryptedLockFile.kt) | `kotlin/com/securex/core/data/applock` | `LockStorage`, `EncryptedLockFile` |
| [LockCredential.kt](../core/data/src/main/kotlin/com/securex/core/data/applock/LockCredential.kt) | `kotlin/com/securex/core/data/applock` | `LockCredential` |
| [DataModule.kt](../core/data/src/main/kotlin/com/securex/core/data/di/DataModule.kt) | `kotlin/com/securex/core/data/di` | `DataModule` |
| [AndroidAppInspector.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidAppInspector.kt) | `kotlin/com/securex/core/data/health` | `AndroidAppInspector` |
| [AndroidApplicationHealthProvider.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidApplicationHealthProvider.kt) | `kotlin/com/securex/core/data/health` | `AndroidApplicationHealthProvider` |
| [AndroidDeviceProtectionProvider.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidDeviceProtectionProvider.kt) | `kotlin/com/securex/core/data/health` | `AndroidHealthClock`, `AndroidDeviceProtectionProvider`, `patchAgeDays` |
| [AndroidNetworkPostureProvider.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidNetworkPostureProvider.kt) | `kotlin/com/securex/core/data/health` | `AndroidNetworkPostureProvider`, `mapWifiSecurity` |
| [AndroidRouterSecurityProbe.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidRouterSecurityProbe.kt) | `kotlin/com/securex/core/data/health` | `AndroidRouterSecurityProbe`, `classifyConnectionFailure`, `isPrivateGateway`, `readGatewayService` and 2 more |
| [AndroidSecureConnectionProbe.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidSecureConnectionProbe.kt) | `kotlin/com/securex/core/data/health` | `AndroidSecureConnectionProbe`, `classifySecureResponse`, `classifyHandshakeFailure` |
| [AndroidSpecialAccessReader.kt](../core/data/src/main/kotlin/com/securex/core/data/health/AndroidSpecialAccessReader.kt) | `kotlin/com/securex/core/data/health` | `AndroidSpecialAccessReader` |
| [GatewayUpnpProbe.kt](../core/data/src/main/kotlin/com/securex/core/data/health/GatewayUpnpProbe.kt) | `kotlin/com/securex/core/data/health` | `upnpInFlight`, `upnpWorker`, `probeGatewayUpnp`, `classifyUpnpResponse` |
| [HealthDatabase.kt](../core/data/src/main/kotlin/com/securex/core/data/health/HealthDatabase.kt) | `kotlin/com/securex/core/data/health` | `HealthSnapshotRow`, `HealthCheckRow`, `HealthIssueRow`, `HealthEventRow` and 2 more |
| [InspectionLabel.kt](../core/data/src/main/kotlin/com/securex/core/data/health/InspectionLabel.kt) | `kotlin/com/securex/core/data/health` | `MAX_LABEL_INPUT_UNITS`, `MAX_LABEL_OUTPUT_UNITS`, `inspectionLabel` |
| [PermissionClassification.kt](../core/data/src/main/kotlin/com/securex/core/data/health/PermissionClassification.kt) | `kotlin/com/securex/core/data/health` | `grantedClusters`, `clusters` |
| [RoomHealthRepository.kt](../core/data/src/main/kotlin/com/securex/core/data/health/RoomHealthRepository.kt) | `kotlin/com/securex/core/data/health` | `RoomHealthRepository` |
| [RoomUrlHistoryRepository.kt](../core/data/src/main/kotlin/com/securex/core/data/history/RoomUrlHistoryRepository.kt) | `kotlin/com/securex/core/data/history` | `RoomUrlHistoryRepository` |
| [UrlHistoryDatabase.kt](../core/data/src/main/kotlin/com/securex/core/data/history/UrlHistoryDatabase.kt) | `kotlin/com/securex/core/data/history` | `UrlHistoryEntity`, `UrlHistoryDao`, `UrlHistoryDatabase` |
| [AndroidDnsDiagnostics.kt](../core/data/src/main/kotlin/com/securex/core/data/network/AndroidDnsDiagnostics.kt) | `kotlin/com/securex/core/data/network` | `AndroidDnsDiagnostics`, `classifyDnsAnswer`, `DnsDiagnosticsModule` |
| [AndroidInternetFirewall.kt](../core/data/src/main/kotlin/com/securex/core/data/network/AndroidInternetFirewall.kt) | `kotlin/com/securex/core/data/network` | `AndroidInternetFirewall` |
| [AndroidLocalDeviceDiscovery.kt](../core/data/src/main/kotlin/com/securex/core/data/network/AndroidLocalDeviceDiscovery.kt) | `kotlin/com/securex/core/data/network` | `AndroidLocalDeviceDiscovery`, `DeviceDiscoveryModule` |
| [AndroidNetworkDiagnostics.kt](../core/data/src/main/kotlin/com/securex/core/data/network/AndroidNetworkDiagnostics.kt) | `kotlin/com/securex/core/data/network` | `AndroidNetworkDiagnostics` |
| [AndroidTrafficReadings.kt](../core/data/src/main/kotlin/com/securex/core/data/network/AndroidTrafficReadings.kt) | `kotlin/com/securex/core/data/network` | `AndroidTrafficReadings` |
| [BlockedAttemptRecorder.kt](../core/data/src/main/kotlin/com/securex/core/data/network/BlockedAttemptRecorder.kt) | `kotlin/com/securex/core/data/network` | `BlockedAttemptRecorder` |
| [DiscardedConnection.kt](../core/data/src/main/kotlin/com/securex/core/data/network/DiscardedConnection.kt) | `kotlin/com/securex/core/data/network` | `DiscardedConnection`, `discardedConnection` |
| [FirewallBootReceiver.kt](../core/data/src/main/kotlin/com/securex/core/data/network/FirewallBootReceiver.kt) | `kotlin/com/securex/core/data/network` | `FirewallBootReceiver` |
| [FirewallRuleStore.kt](../core/data/src/main/kotlin/com/securex/core/data/network/FirewallRuleStore.kt) | `kotlin/com/securex/core/data/network` | `SavedFirewallRules`, `FirewallRuleStore` |
| [InternetFirewallService.kt](../core/data/src/main/kotlin/com/securex/core/data/network/InternetFirewallService.kt) | `kotlin/com/securex/core/data/network` | `InternetFirewallService`, `VpnService.createDiscardTunnel` |
| [LocalPilotUrlReputationLookup.kt](../core/data/src/main/kotlin/com/securex/core/data/network/LocalPilotUrlReputationLookup.kt) | `kotlin/com/securex/core/data/network` | `LocalPilotUrlReputationLookup` |
| [NetworkDiagnosticsClient.kt](../core/data/src/main/kotlin/com/securex/core/data/network/NetworkDiagnosticsClient.kt) | `kotlin/com/securex/core/data/network` | `NetworkDiagnosticsClient`, `SpeedObservation` |
| [NetworkDiagnosticsProtocol.kt](../core/data/src/main/kotlin/com/securex/core/data/network/NetworkDiagnosticsProtocol.kt) | `kotlin/com/securex/core/data/network` | `NetworkDiagnosticsProtocol`, `PublicIpResponse` |
| [PublicIpLiteral.kt](../core/data/src/main/kotlin/com/securex/core/data/network/PublicIpLiteral.kt) | `kotlin/com/securex/core/data/network` | `PublicIpFamily`, `PublicIpLiteral`, `parsePublicIpLiteral`, `isPublicIpv4` and 1 more |
| [AppCompatLanguageController.kt](../core/data/src/main/kotlin/com/securex/core/data/preferences/AppCompatLanguageController.kt) | `kotlin/com/securex/core/data/preferences` | `AppCompatLanguageController` |
| [DataStoreUserPreferencesRepository.kt](../core/data/src/main/kotlin/com/securex/core/data/preferences/DataStoreUserPreferencesRepository.kt) | `kotlin/com/securex/core/data/preferences` | `DataStoreUserPreferencesRepository` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ApkFingerprintTest.kt](../core/data/src/test/kotlin/com/securex/core/data/apk/ApkFingerprintTest.kt) | `kotlin/com/securex/core/data/apk` | `ApkFingerprintTest` |
| [InterruptedInspectionTest.kt](../core/data/src/test/kotlin/com/securex/core/data/apk/InterruptedInspectionTest.kt) | `kotlin/com/securex/core/data/apk` | `InterruptedInspectionTest` |
| [AppLockRepositoryTest.kt](../core/data/src/test/kotlin/com/securex/core/data/applock/AppLockRepositoryTest.kt) | `kotlin/com/securex/core/data/applock` | `AppLockRepositoryTest` |
| [AppInspectionRaceTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/AppInspectionRaceTest.kt) | `kotlin/com/securex/core/data/health` | `AppInspectionRaceTest`, `DisappearingInstallSourceShadow` |
| [AppInspectorProviderTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/AppInspectorProviderTest.kt) | `kotlin/com/securex/core/data/health` | `AppInspectorProviderTest` |
| [ConnectionRefusalTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/ConnectionRefusalTest.kt) | `kotlin/com/securex/core/data/health` | `ConnectionRefusalTest` |
| [DeviceProtectionProviderTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/DeviceProtectionProviderTest.kt) | `kotlin/com/securex/core/data/health` | `DeviceProtectionProviderTest` |
| [HealthSecondCycleStorageTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/HealthSecondCycleStorageTest.kt) | `kotlin/com/securex/core/data/health` | `HealthSecondCycleStorageTest` |
| [HealthStorageTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/HealthStorageTest.kt) | `kotlin/com/securex/core/data/health` | `HealthStorageTest` |
| [HealthTimelineStorageTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/HealthTimelineStorageTest.kt) | `kotlin/com/securex/core/data/health` | `HealthTimelineStorageTest` |
| [InspectionLabelBoundaryTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/InspectionLabelBoundaryTest.kt) | `kotlin/com/securex/core/data/health` | `InspectionLabelBoundaryTest` |
| [NetworkActiveProbeTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/NetworkActiveProbeTest.kt) | `kotlin/com/securex/core/data/health` | `NetworkActiveProbeTest` |
| [NetworkFactIsolationTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/NetworkFactIsolationTest.kt) | `kotlin/com/securex/core/data/health` | `NetworkFactIsolationTest`, `DeniedWifiSecurityShadow` |
| [NetworkPostureProviderTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/NetworkPostureProviderTest.kt) | `kotlin/com/securex/core/data/health` | `NetworkPostureProviderTest`, `ControlledConnectivityShadow` |
| [NetworkProbeAdapterTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/NetworkProbeAdapterTest.kt) | `kotlin/com/securex/core/data/health` | `NetworkProbeAdapterTest`, `ProbeNetworkShadow`, `ProbeHttpsConnection`, `ProbeSocket` |
| [PermissionClassificationTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/PermissionClassificationTest.kt) | `kotlin/com/securex/core/data/health` | `PermissionClassificationTest` |
| [SecondCyclePlatformFaultTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/SecondCyclePlatformFaultTest.kt) | `kotlin/com/securex/core/data/health` | `SecondCyclePlatformFaultTest` |
| [SpecialAccessReaderTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/SpecialAccessReaderTest.kt) | `kotlin/com/securex/core/data/health` | `SpecialAccessReaderTest` |
| [StoredCodeCompatibilityTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/StoredCodeCompatibilityTest.kt) | `kotlin/com/securex/core/data/health` | `StoredCodeCompatibilityTest` |
| [WifiSecurityMappingTest.kt](../core/data/src/test/kotlin/com/securex/core/data/health/WifiSecurityMappingTest.kt) | `kotlin/com/securex/core/data/health` | `WifiSecurityMappingTest` |
| [RoomUrlHistoryRepositoryTest.kt](../core/data/src/test/kotlin/com/securex/core/data/history/RoomUrlHistoryRepositoryTest.kt) | `kotlin/com/securex/core/data/history` | `RoomUrlHistoryRepositoryTest` |
| [DiscardTunnelTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/DiscardTunnelTest.kt) | `kotlin/com/securex/core/data/network` | `DiscardTunnelTest`, `DiscardBuilderShadow` |
| [DiscardedConnectionTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/DiscardedConnectionTest.kt) | `kotlin/com/securex/core/data/network` | `DiscardedConnectionTest` |
| [DnsDiagnosticsTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/DnsDiagnosticsTest.kt) | `kotlin/com/securex/core/data/network` | `DnsDiagnosticsTest` |
| [FirewallRulesTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/FirewallRulesTest.kt) | `kotlin/com/securex/core/data/network` | `FirewallRulesTest` |
| [FirewallServiceStopTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/FirewallServiceStopTest.kt) | `kotlin/com/securex/core/data/network` | `FirewallServiceStopTest` |
| [NetworkDiagnosticsProtocolTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/NetworkDiagnosticsProtocolTest.kt) | `kotlin/com/securex/core/data/network` | `NetworkDiagnosticsProtocolTest` |
| [PilotResponseTest.kt](../core/data/src/test/kotlin/com/securex/core/data/network/PilotResponseTest.kt) | `kotlin/com/securex/core/data/network` | `PilotResponseTest` |
| [DataStoreUserPreferencesRepositoryTest.kt](../core/data/src/test/kotlin/com/securex/core/data/preferences/DataStoreUserPreferencesRepositoryTest.kt) | `kotlin/com/securex/core/data/preferences` | `DataStoreUserPreferencesRepositoryTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [HostedPilotDiagnostics.kt](../core/data/src/debug/kotlin/com/securex/core/data/network/HostedPilotDiagnostics.kt) | `kotlin/com/securex/core/data/network` | `logHostedPilotResult` |

### Release

| File | Package path below `src/release` | Declarations |
| --- | --- | --- |
| [HostedPilotDiagnostics.kt](../core/data/src/release/kotlin/com/securex/core/data/network/HostedPilotDiagnostics.kt) | `kotlin/com/securex/core/data/network` | `logHostedPilotResult` |

## core/designsystem

[Module files](../core/designsystem/) · [Build configuration](../core/designsystem/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [BottomBar.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/BottomBar.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXBottomBar`, `RowScope.SecureXBottomBarItem` |
| [Buttons.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Buttons.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXPrimaryButton`, `SectionGap`, `SecureXSecondaryButton` |
| [Cards.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Cards.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXLeadCard`, `LocalRowGroupFrame`, `SecureXListGroup`, `SecureXListDivider` and 4 more |
| [ConnectionMap.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ConnectionMap.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXConnectionMap` |
| [ConsumerControls.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ConsumerControls.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXScanButton`, `SecureXOverviewTile`, `SecureXSegment`, `SecureXSegments` and 1 more |
| [GalleryPage.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/GalleryPage.kt) | `kotlin/com/securex/core/designsystem/component` | `GalleryGutter`, `SecureXGalleryPage`, `SecureXLazyGalleryPage`, `GalleryFrame` and 1 more |
| [GallerySwitch.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/GallerySwitch.kt) | `kotlin/com/securex/core/designsystem/component` | `gallerySwitchOnBorder`, `gallerySwitchOnThumb`, `SecureXGallerySwitch` |
| [InputActions.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/InputActions.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXInputActions` |
| [ManualGuide.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ManualGuide.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXManualBadge`, `SecureXManualAccordion`, `SecureXManualSteps`, `SecureXGuideSteps` |
| [Masthead.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Masthead.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXMasthead`, `MastheadPreview` |
| [NavigationColors.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/NavigationColors.kt) | `kotlin/com/securex/core/designsystem/component` | `NavigationColors`, `toolbarColors`, `navigationColors` |
| [NavigationRail.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/NavigationRail.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXNavigationRail`, `SecureXNavigationRailItem` |
| [Page.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Page.kt) | `kotlin/com/securex/core/designsystem/component` | `LocalSecureXCompactPage`, `LocalSecureXInlineContent`, `LocalSecureXWorkspaceHeader`, `SecureXPage` and 1 more |
| [PageMotion.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/PageMotion.kt) | `kotlin/com/securex/core/designsystem/component` | `PAGE_MILLIS`, `EXIT_MILLIS`, `FADE_DELAY_MILLIS`, `secureXDetailOffset` and 5 more |
| [QuickActions.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/QuickActions.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXQuickAction`, `SecureXQuickActions`, `QuickActionTile` |
| [ReviewComponents.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ReviewComponents.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXCard`, `SecureXMetric`, `secureXNumber`, `SecureXMetrics` and 2 more |
| [RootMasthead.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/RootMasthead.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXRootMasthead` |
| [RootNavigation.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/RootNavigation.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXNavigationIndicator`, `SecureXDestinationRow`, `SecureXUtilityRow` |
| [ScanOrb.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ScanOrb.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXScanOrb` |
| [ScopeCaption.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ScopeCaption.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXScopeCaption` |
| [SecureXSwitchIndicator.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/SecureXSwitchIndicator.kt) | `kotlin/com/securex/core/designsystem/component` | `SwitchIndicatorColors`, `switchIndicatorColors`, `SecureXSwitchIndicator` |
| [TextField.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/TextField.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXTextField` |
| [Tone.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Tone.kt) | `kotlin/com/securex/core/designsystem/component` | `Tone`, `ToneColors`, `Tone.colors` |
| [ToolbarAction.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ToolbarAction.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXToolbarAction` |
| [Wordmark.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/Wordmark.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXWordmark` |
| [WorkIndicator.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/WorkIndicator.kt) | `kotlin/com/securex/core/designsystem/component` | `SecureXWorkIndicator` |
| [SecureXIcons.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/icon/SecureXIcons.kt) | `kotlin/com/securex/core/designsystem/icon` | `SecureXIcons` |
| [Color.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Color.kt) | `kotlin/com/securex/core/designsystem/theme` | `SecureXColors`, `LightSecureXColors`, `DarkSecureXColors` |
| [ContentTheme.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/ContentTheme.kt) | `kotlin/com/securex/core/designsystem/theme` | `SecureXColors.contentSubtle`, `SecureXColors.contentHighlight`, `SecureXColors.gallerySubtle`, `SecureXColors.galleryHighlight` and 4 more |
| [Dimens.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Dimens.kt) | `kotlin/com/securex/core/designsystem/theme` | `SecureXSpacing`, `SecureXShapes`, `MinTouchTarget` |
| [Numbering.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Numbering.kt) | `kotlin/com/securex/core/designsystem/theme` | `LatinNumbering`, `Locale.withLatinDigits`, `secureXDateTime`, `secureXDate` |
| [Theme.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Theme.kt) | `kotlin/com/securex/core/designsystem/theme` | `LocalSecureXColors`, `SecureXTheme`, `SecureXColors.toMaterial`, `SecureXNetworkTheme` |
| [Type.kt](../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Type.kt) | `kotlin/com/securex/core/designsystem/theme` | `PlexSansArabic`, `Almarai`, `consumerTypography`, `style` and 3 more |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ToneContrastTest.kt](../core/designsystem/src/test/kotlin/com/securex/core/designsystem/component/ToneContrastTest.kt) | `kotlin/com/securex/core/designsystem/component` | `ToneContrastTest` |

## core/domain

[Module files](../core/domain/) · [Build configuration](../core/domain/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [ApkInspector.kt](../core/domain/src/main/kotlin/com/securex/core/domain/apk/ApkInspector.kt) | `kotlin/com/securex/core/domain/apk` | `ApkInspectionStage`, `ApkInspector`, `checkApkPublisher` |
| [ApkMalwareCatalog.kt](../core/domain/src/main/kotlin/com/securex/core/domain/apk/ApkMalwareCatalog.kt) | `kotlin/com/securex/core/domain/apk` | `ApkMalwareCatalog` |
| [AppLockRepository.kt](../core/domain/src/main/kotlin/com/securex/core/domain/applock/AppLockRepository.kt) | `kotlin/com/securex/core/domain/applock` | `LockMethod`, `LockAuthentication`, `LockAuthorizationRequired`, `LockChallenge` and 3 more |
| [SmsThreatDetector.kt](../core/domain/src/main/kotlin/com/securex/core/domain/detector/SmsThreatDetector.kt) | `kotlin/com/securex/core/domain/detector` | `SmsThreatDetector` |
| [UrlThreatDetector.kt](../core/domain/src/main/kotlin/com/securex/core/domain/detector/UrlThreatDetector.kt) | `kotlin/com/securex/core/domain/detector` | `UrlThreatDetector` |
| [AppInspectionPolicy.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/AppInspectionPolicy.kt) | `kotlin/com/securex/core/domain/health` | `AppInspector`, `AppInspectionPolicy` |
| [CalculateSecurityHealth.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/CalculateSecurityHealth.kt) | `kotlin/com/securex/core/domain/health` | `CalculateSecurityHealth`, `CheckOutcome.isAssessed` |
| [CreateHealthCheck.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/CreateHealthCheck.kt) | `kotlin/com/securex/core/domain/health` | `policyHealthCheck` |
| [DeviceProtectionPolicy.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/DeviceProtectionPolicy.kt) | `kotlin/com/securex/core/domain/health` | `DeviceProtectionFacts`, `DeviceProtectionPolicy` |
| [HealthPorts.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthPorts.kt) | `kotlin/com/securex/core/domain/health` | `HealthCheckProvider`, `HealthRepository`, `HealthClock` |
| [HealthPresentationCategory.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthPresentationCategory.kt) | `kotlin/com/securex/core/domain/health` | `HealthPresentationCategory`, `SecurityDomain.presentationCategory`, `HealthPresentationCategory.checkIds` |
| [HealthTimelineChanges.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthTimelineChanges.kt) | `kotlin/com/securex/core/domain/health` | `healthTimelineChanges`, `HealthCheck.hasAssessment` |
| [NetworkPosturePolicy.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/NetworkPosturePolicy.kt) | `kotlin/com/securex/core/domain/health` | `NetworkPostureFacts`, `NetworkPosturePolicy` |
| [NormalizeHealthCheck.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/NormalizeHealthCheck.kt) | `kotlin/com/securex/core/domain/health` | `HealthCheck.normalizedForAssessment` |
| [ProjectHealthActions.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) | `kotlin/com/securex/core/domain/health` | `HealthActionItem`, `HealthActions`, `ProjectHealthActions`, `HealthSnapshot.isReconfirmed` |
| [RouterSecurityProbe.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/RouterSecurityProbe.kt) | `kotlin/com/securex/core/domain/health` | `RouterService`, `RouterServiceResult`, `RouterServiceCheck`, `RouterSecurityProbe` and 1 more |
| [RunSecurityHealthRefresh.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) | `kotlin/com/securex/core/domain/health` | `RunSecurityHealthRefresh` |
| [SecureConnectionProbe.kt](../core/domain/src/main/kotlin/com/securex/core/domain/health/SecureConnectionProbe.kt) | `kotlin/com/securex/core/domain/health` | `SecureConnectionResult`, `SecureConnectionProbe`, `RunSecureConnectionCheck` |
| [UrlHistoryRepository.kt](../core/domain/src/main/kotlin/com/securex/core/domain/history/UrlHistoryRepository.kt) | `kotlin/com/securex/core/domain/history` | `UrlHistoryRepository` |
| [BlockedHistory.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/BlockedHistory.kt) | `kotlin/com/securex/core/domain/network` | `ConnectionProtocol`, `BlockedAttempt`, `BlockedHistory` |
| [DnsDiagnostics.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/DnsDiagnostics.kt) | `kotlin/com/securex/core/domain/network` | `ResolverNetworkFacts`, `ResolverOutcome`, `ResolverObservation`, `DnsDiagnostics` |
| [InternetFirewall.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/InternetFirewall.kt) | `kotlin/com/securex/core/domain/network` | `FirewallStatus`, `FirewallMode`, `FirewallApp`, `FirewallState` and 2 more |
| [LocalDeviceDiscovery.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/LocalDeviceDiscovery.kt) | `kotlin/com/securex/core/domain/network` | `LocalDeviceDiscovery`, `DiscoveryScope`, `VisibleDevice`, `DeviceDiscoveryResult` |
| [NetworkDiagnostics.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/NetworkDiagnostics.kt) | `kotlin/com/securex/core/domain/network` | `EndpointSpeed`, `DownloadSample`, `EgressDetails`, `NetworkDiagnostics` |
| [TrafficReadings.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/TrafficReadings.kt) | `kotlin/com/securex/core/domain/network` | `TrafficPeriod`, `TrafficWindow`, `TrafficInterval`, `TrafficBytes` and 5 more |
| [TrafficSessionTotals.kt](../core/domain/src/main/kotlin/com/securex/core/domain/network/TrafficSessionTotals.kt) | `kotlin/com/securex/core/domain/network` | `TrafficEventKind`, `TrafficSessionSnapshot`, `TrafficSessionTotals` |
| [RiskVerdictPolicy.kt](../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt) | `kotlin/com/securex/core/domain/policy` | `RiskVerdictPolicy` |
| [AppLanguageController.kt](../core/domain/src/main/kotlin/com/securex/core/domain/preferences/AppLanguageController.kt) | `kotlin/com/securex/core/domain/preferences` | `AppLanguageController` |
| [UserPreferencesRepository.kt](../core/domain/src/main/kotlin/com/securex/core/domain/preferences/UserPreferencesRepository.kt) | `kotlin/com/securex/core/domain/preferences` | `UserPreferencesRepository` |
| [AnalyzeSmsUseCase.kt](../core/domain/src/main/kotlin/com/securex/core/domain/sms/AnalyzeSmsUseCase.kt) | `kotlin/com/securex/core/domain/sms` | `InvalidSmsReason`, `SmsAnalysisStage`, `SmsAnalysisOutcome`, `AnalyzeSmsUseCase` |
| [SmsEvidenceRules.kt](../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsEvidenceRules.kt) | `kotlin/com/securex/core/domain/sms` | `SmsEvidenceRules` |
| [SmsTextNormalizer.kt](../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsTextNormalizer.kt) | `kotlin/com/securex/core/domain/sms` | `SmsTextNormalizer` |
| [SmsUrlExtractor.kt](../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsUrlExtractor.kt) | `kotlin/com/securex/core/domain/sms` | `ExtractedSmsUrls`, `SmsUrlExtractor` |
| [AnalyzeUrlUseCase.kt](../core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt) | `kotlin/com/securex/core/domain/url` | `UrlAnalysisStage`, `UrlAnalysisProgress`, `AnalyzeUrlUseCase` |
| [UrlAnalysisOutcome.kt](../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlAnalysisOutcome.kt) | `kotlin/com/securex/core/domain/url` | `UrlAnalysisOutcome`, `InvalidUrlReason` |
| [UrlEvidenceRules.kt](../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlEvidenceRules.kt) | `kotlin/com/securex/core/domain/url` | `UrlEvidenceRules` |
| [UrlParser.kt](../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlParser.kt) | `kotlin/com/securex/core/domain/url` | `ParsedUrl`, `UrlParseOutcome`, `UrlParser` |
| [UrlReputationLookup.kt](../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlReputationLookup.kt) | `kotlin/com/securex/core/domain/url` | `UrlReputationLookup` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ApkMalwareCatalogTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/apk/ApkMalwareCatalogTest.kt) | `kotlin/com/securex/core/domain/apk` | `ApkMalwareCatalogTest` |
| [ApkPublisherCheckTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/apk/ApkPublisherCheckTest.kt) | `kotlin/com/securex/core/domain/apk` | `ApkPublisherCheckTest` |
| [LockSecretsTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/applock/LockSecretsTest.kt) | `kotlin/com/securex/core/domain/applock` | `LockSecretsTest` |
| [AppInspectionPolicyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/AppInspectionPolicyTest.kt) | `kotlin/com/securex/core/domain/health` | `AppInspectionPolicyTest` |
| [HealthConstructionTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthConstructionTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthConstructionTest` |
| [HealthEvidenceConsistencyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthEvidenceConsistencyTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthEvidenceConsistencyTest` |
| [HealthPolicyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthPolicyTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthPolicyTest` |
| [HealthRefreshBudgetTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthRefreshBudgetTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthRefreshBudgetTest` |
| [HealthRefreshIntegrityTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthRefreshIntegrityTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthRefreshIntegrityTest` |
| [HealthRefreshSharingTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthRefreshSharingTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthRefreshSharingTest` |
| [HealthTimelineChangesTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthTimelineChangesTest.kt) | `kotlin/com/securex/core/domain/health` | `HealthTimelineChangesTest` |
| [NetworkPosturePolicyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/NetworkPosturePolicyTest.kt) | `kotlin/com/securex/core/domain/health` | `NetworkPosturePolicyTest` |
| [NetworkProbeConsentTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/NetworkProbeConsentTest.kt) | `kotlin/com/securex/core/domain/health` | `NetworkProbeConsentTest` |
| [Phase8ProjectionTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/health/Phase8ProjectionTest.kt) | `kotlin/com/securex/core/domain/health` | `Phase8ProjectionTest` |
| [TrafficSampleTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/network/TrafficSampleTest.kt) | `kotlin/com/securex/core/domain/network` | `TrafficSampleTest` |
| [TrafficSessionTotalsTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/network/TrafficSessionTotalsTest.kt) | `kotlin/com/securex/core/domain/network` | `TrafficSessionTotalsTest` |
| [RiskVerdictPolicyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/policy/RiskVerdictPolicyTest.kt) | `kotlin/com/securex/core/domain/policy` | `RiskVerdictPolicyTest` |
| [UrlRiskPolicyTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/policy/UrlRiskPolicyTest.kt) | `kotlin/com/securex/core/domain/policy` | `UrlRiskPolicyTest` |
| [SmsAnalysisTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/sms/SmsAnalysisTest.kt) | `kotlin/com/securex/core/domain/sms` | `SmsAnalysisTest` |
| [SmsUrlExtractorTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/sms/SmsUrlExtractorTest.kt) | `kotlin/com/securex/core/domain/sms` | `SmsUrlExtractorTest` |
| [AnalyzeUrlUseCaseTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCaseTest.kt) | `kotlin/com/securex/core/domain/url` | `AnalyzeUrlUseCaseTest` |
| [StrictUrlReputationTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/url/StrictUrlReputationTest.kt) | `kotlin/com/securex/core/domain/url` | `StrictUrlReputationTest` |
| [UrlParserAndRulesTest.kt](../core/domain/src/test/kotlin/com/securex/core/domain/url/UrlParserAndRulesTest.kt) | `kotlin/com/securex/core/domain/url` | `UrlParserAndRulesTest` |

## core/ml

[Module files](../core/ml/) · [Build configuration](../core/ml/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [UnavailableSmsThreatDetector.kt](../core/ml/src/main/kotlin/com/securex/core/ml/UnavailableSmsThreatDetector.kt) | `kotlin/com/securex/core/ml` | `UnavailableSmsThreatDetector` |
| [UnavailableUrlThreatDetector.kt](../core/ml/src/main/kotlin/com/securex/core/ml/UnavailableUrlThreatDetector.kt) | `kotlin/com/securex/core/ml` | `UnavailableUrlThreatDetector` |
| [DetectorModule.kt](../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) | `kotlin/com/securex/core/ml/di` | `DetectorModule` |
| [E8UrlThreatDetector.kt](../core/ml/src/main/kotlin/com/securex/core/ml/e8/E8UrlThreatDetector.kt) | `kotlin/com/securex/core/ml/e8` | `E8UrlThreatDetector` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [FakeDetection.kt](../core/ml/src/test/kotlin/com/securex/core/ml/fake/FakeDetection.kt) | `kotlin/com/securex/core/ml/fake` | `FakeDetection` |
| [FakeSmsThreatDetector.kt](../core/ml/src/test/kotlin/com/securex/core/ml/fake/FakeSmsThreatDetector.kt) | `kotlin/com/securex/core/ml/fake` | `FakeSmsThreatDetector` |
| [FakeUrlThreatDetector.kt](../core/ml/src/test/kotlin/com/securex/core/ml/fake/FakeUrlThreatDetector.kt) | `kotlin/com/securex/core/ml/fake` | `FakeUrlThreatDetector` |
| [FakeUrlThreatDetectorTest.kt](../core/ml/src/test/kotlin/com/securex/core/ml/fake/FakeUrlThreatDetectorTest.kt) | `kotlin/com/securex/core/ml/fake` | `FakeUrlThreatDetectorTest` |

## core/model

[Module files](../core/model/) · [Build configuration](../core/model/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AppInspection.kt](../core/model/src/main/kotlin/com/securex/core/model/AppInspection.kt) | `kotlin/com/securex/core/model` | `PermissionCluster`, `SpecialAccess`, `InstallSourceStatus`, `InspectedApp` and 1 more |
| [Confidence.kt](../core/model/src/main/kotlin/com/securex/core/model/Confidence.kt) | `kotlin/com/securex/core/model` | `Confidence` |
| [EngineInfo.kt](../core/model/src/main/kotlin/com/securex/core/model/EngineInfo.kt) | `kotlin/com/securex/core/model` | `EngineInfo`, `EngineKind` |
| [Evidence.kt](../core/model/src/main/kotlin/com/securex/core/model/Evidence.kt) | `kotlin/com/securex/core/model` | `Evidence`, `EvidenceType`, `EvidenceSource` |
| [RecommendedAction.kt](../core/model/src/main/kotlin/com/securex/core/model/RecommendedAction.kt) | `kotlin/com/securex/core/model` | `RecommendedAction` |
| [RiskVerdict.kt](../core/model/src/main/kotlin/com/securex/core/model/RiskVerdict.kt) | `kotlin/com/securex/core/model` | `RiskVerdict` |
| [Severity.kt](../core/model/src/main/kotlin/com/securex/core/model/Severity.kt) | `kotlin/com/securex/core/model` | `Severity` |
| [SmsAnalysisResult.kt](../core/model/src/main/kotlin/com/securex/core/model/SmsAnalysisResult.kt) | `kotlin/com/securex/core/model` | `SmsAnalysisResult`, `SmsLinkCheck`, `SmsLinkStatus` |
| [ThreatSignal.kt](../core/model/src/main/kotlin/com/securex/core/model/ThreatSignal.kt) | `kotlin/com/securex/core/model` | `ThreatSignal` |
| [UrlAnalysisResult.kt](../core/model/src/main/kotlin/com/securex/core/model/UrlAnalysisResult.kt) | `kotlin/com/securex/core/model` | `UrlAnalysisResult` |
| [UrlHistoryEntry.kt](../core/model/src/main/kotlin/com/securex/core/model/UrlHistoryEntry.kt) | `kotlin/com/securex/core/model` | `UrlHistoryEntry` |
| [UrlReputation.kt](../core/model/src/main/kotlin/com/securex/core/model/UrlReputation.kt) | `kotlin/com/securex/core/model` | `UrlReputationStatus`, `UrlLookupQuota`, `UrlReputation` |
| [Verdict.kt](../core/model/src/main/kotlin/com/securex/core/model/Verdict.kt) | `kotlin/com/securex/core/model` | `Verdict` |
| [ApkInspection.kt](../core/model/src/main/kotlin/com/securex/core/model/apk/ApkInspection.kt) | `kotlin/com/securex/core/model/apk` | `ApkReference`, `ApkPublisherCheck`, `ApkCapability`, `ApkMalwareCampaign` and 3 more |
| [CapabilityAvailability.kt](../core/model/src/main/kotlin/com/securex/core/model/health/CapabilityAvailability.kt) | `kotlin/com/securex/core/model/health` | `CapabilityAvailability` |
| [CheckOutcome.kt](../core/model/src/main/kotlin/com/securex/core/model/health/CheckOutcome.kt) | `kotlin/com/securex/core/model/health` | `CheckOutcome` |
| [HealthAssessment.kt](../core/model/src/main/kotlin/com/securex/core/model/health/HealthAssessment.kt) | `kotlin/com/securex/core/model/health` | `HealthCheckId`, `HealthObservation`, `HealthAction`, `WifiSecurityType` and 4 more |
| [HealthRefreshProgress.kt](../core/model/src/main/kotlin/com/securex/core/model/health/HealthRefreshProgress.kt) | `kotlin/com/securex/core/model/health` | `HealthRefreshProgress` |
| [HealthTimelineEvent.kt](../core/model/src/main/kotlin/com/securex/core/model/health/HealthTimelineEvent.kt) | `kotlin/com/securex/core/model/health` | `HealthChange`, `HealthTimelineEvent` |
| [SecurityDomain.kt](../core/model/src/main/kotlin/com/securex/core/model/health/SecurityDomain.kt) | `kotlin/com/securex/core/model/health` | `SecurityDomain` |
| [SecurityIssue.kt](../core/model/src/main/kotlin/com/securex/core/model/health/SecurityIssue.kt) | `kotlin/com/securex/core/model/health` | `SecurityIssue`, `IssueStatus` |
| [UserPreferences.kt](../core/model/src/main/kotlin/com/securex/core/model/preferences/UserPreferences.kt) | `kotlin/com/securex/core/model/preferences` | `UserPreferences`, `ThemeMode`, `AppLanguage` |

## core/security

[Module files](../core/security/) · [Build configuration](../core/security/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [UrlRedactor.kt](../core/security/src/main/kotlin/com/securex/core/security/UrlRedactor.kt) | `kotlin/com/securex/core/security` | `UrlRedactor` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [UrlRedactorTest.kt](../core/security/src/test/kotlin/com/securex/core/security/UrlRedactorTest.kt) | `kotlin/com/securex/core/security` | `UrlRedactorTest` |

## core/testing

[Module files](../core/testing/) · [Build configuration](../core/testing/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [FakeAppInspector.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeAppInspector.kt) | `kotlin/com/securex/core/testing` | `FakeAppInspector` |
| [FakeAppLockRepository.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeAppLockRepository.kt) | `kotlin/com/securex/core/testing` | `FakeAppLockRepository` |
| [FakeHealth.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeHealth.kt) | `kotlin/com/securex/core/testing` | `FakeHealthRepository`, `FakeHealthClock`, `FakeHealthProvider` |
| [FakeInternetFirewall.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeInternetFirewall.kt) | `kotlin/com/securex/core/testing` | `FakeInternetFirewall` |
| [FakePreferences.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakePreferences.kt) | `kotlin/com/securex/core/testing` | `FakeUserPreferencesRepository`, `FakeAppLanguageController` |
| [FakeRouterSecurityProbe.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeRouterSecurityProbe.kt) | `kotlin/com/securex/core/testing` | `FakeRouterSecurityProbe` |
| [FakeSecureConnectionProbe.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeSecureConnectionProbe.kt) | `kotlin/com/securex/core/testing` | `FakeSecureConnectionProbe` |
| [FakeSmsThreatDetector.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeSmsThreatDetector.kt) | `kotlin/com/securex/core/testing` | `FakeSmsThreatDetector` |
| [FakeUrlAnalysis.kt](../core/testing/src/main/kotlin/com/securex/core/testing/FakeUrlAnalysis.kt) | `kotlin/com/securex/core/testing` | `FakeUrlThreatDetector`, `FakeUrlHistoryRepository` |
| [MainDispatcherRule.kt](../core/testing/src/main/kotlin/com/securex/core/testing/MainDispatcherRule.kt) | `kotlin/com/securex/core/testing` | `MainDispatcherRule` |

## core/ui

[Module files](../core/ui/) · [Build configuration](../core/ui/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [FeaturePlaceholderScreen.kt](../core/ui/src/main/kotlin/com/securex/core/ui/FeaturePlaceholderScreen.kt) | `kotlin/com/securex/core/ui` | `FeaturePlaceholderScreen`, `FeaturePlaceholderPreview` |
| [InstalledAppIcon.kt](../core/ui/src/main/kotlin/com/securex/core/ui/InstalledAppIcon.kt) | `kotlin/com/securex/core/ui` | `InstalledAppIcon` |
| [ContentArtwork.kt](../core/ui/src/main/kotlin/com/securex/core/ui/content/ContentArtwork.kt) | `kotlin/com/securex/core/ui/content` | `ContentArt`, `ContentIllustration`, `DrawScope.drawIllustration`, `DrawScope.drawCheckArtwork` and 26 more |
| [ContentCheckProgress.kt](../core/ui/src/main/kotlin/com/securex/core/ui/content/ContentCheckProgress.kt) | `kotlin/com/securex/core/ui/content` | `ContentCheckStep`, `ContentCheckProgress`, `ContentCheckRow`, `ContentCheckDial` and 1 more |
| [ContentResultParts.kt](../core/ui/src/main/kotlin/com/securex/core/ui/content/ContentResultParts.kt) | `kotlin/com/securex/core/ui/content` | `ContentResultHero`, `ContentSubject`, `ContentNote`, `ContentSectionTitle` and 3 more |
| [ContentToolPage.kt](../core/ui/src/main/kotlin/com/securex/core/ui/content/ContentToolPage.kt) | `kotlin/com/securex/core/ui/content` | `ContentGutter`, `ContentToolPage`, `ContentHeader`, `ContentButtonStyle` and 2 more |
| [HealthCoverageStrip.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthCoverageStrip.kt) | `kotlin/com/securex/core/ui/health` | `HealthCoverageStrip` |
| [HealthObservationRow.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthObservationRow.kt) | `kotlin/com/securex/core/ui/health` | `HealthCheckId.icon`, `HealthObservationRow` |
| [HealthPresentation.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthPresentation.kt) | `kotlin/com/securex/core/ui/health` | `HealthUiState`, `HealthCheckId.titleRes`, `HealthCheckId.bodyRes`, `SecurityDomain.titleRes` and 2 more |
| [HealthResultStatus.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthResultStatus.kt) | `kotlin/com/securex/core/ui/health` | `HealthResultStatus` |
| [HealthReviewProjection.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthReviewProjection.kt) | `kotlin/com/securex/core/ui/health` | `HealthUiState.reviewCount`, `HealthUiState.retainedReviewCount`, `HealthUiState.failureMessageRes` |
| [HealthScaffold.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthScaffold.kt) | `kotlin/com/securex/core/ui/health` | `HealthScaffold` |
| [HealthScanStages.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthScanStages.kt) | `kotlin/com/securex/core/ui/health` | `HealthScanStages` |
| [HealthStateController.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthStateController.kt) | `kotlin/com/securex/core/ui/health` | `HealthStateController` |
| [HealthSummaryCard.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthSummaryCard.kt) | `kotlin/com/securex/core/ui/health` | `HealthSummaryCard`, `HealthCheckList` |
| [NetworkCheckupProjection.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/NetworkCheckupProjection.kt) | `kotlin/com/securex/core/ui/health` | `NetworkCheckup`, `HealthUiState.networkCheckup` |
| [NetworkFacts.kt](../core/ui/src/main/kotlin/com/securex/core/ui/health/NetworkFacts.kt) | `kotlin/com/securex/core/ui/health` | `NetworkFacts` |
| [ContentVerdict.kt](../core/ui/src/main/kotlin/com/securex/core/ui/verdict/ContentVerdict.kt) | `kotlin/com/securex/core/ui/verdict` | `contentVerdictLabel`, `ContentVerdictHero`, `ContentVerdictAdvice`, `ContentEvidenceRow` and 2 more |
| [RiskVerdictView.kt](../core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt) | `kotlin/com/securex/core/ui/verdict` | `RiskVerdictView`, `VerdictHeadline`, `RiskVerdictViewPreview` |
| [UrlDestinationView.kt](../core/ui/src/main/kotlin/com/securex/core/ui/verdict/UrlDestinationView.kt) | `kotlin/com/securex/core/ui/verdict` | `UrlDestinationView`, `UrlDetail` |
| [VerdictPresentation.kt](../core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt) | `kotlin/com/securex/core/ui/verdict` | `Verdict.tone`, `Verdict.icon`, `Verdict.titleRes`, `Verdict.bodyRes` and 4 more |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [HealthReviewProjectionTest.kt](../core/ui/src/test/kotlin/com/securex/core/ui/health/HealthReviewProjectionTest.kt) | `kotlin/com/securex/core/ui/health` | `HealthReviewProjectionTest` |
| [HealthStateControllerTest.kt](../core/ui/src/test/kotlin/com/securex/core/ui/health/HealthStateControllerTest.kt) | `kotlin/com/securex/core/ui/health` | `HealthStateControllerTest` |

## feature/analyze

[Module files](../feature/analyze/) · [Build configuration](../feature/analyze/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AnalyzeScreen.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/AnalyzeScreen.kt) | `kotlin/com/securex/feature/analyze` | `AnalyzeDestination`, `ContentOtherTools`, `ContentToolEntry`, `NavGraphBuilder.analyzeScreen` and 2 more |
| [DeviceAdditionalScreen.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/DeviceAdditionalScreen.kt) | `kotlin/com/securex/feature/analyze` | `DeviceAdditionalDestination`, `NavGraphBuilder.deviceAdditionalScreen`, `DeviceAdditionalScreen` |
| [DeviceScreen.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/DeviceScreen.kt) | `kotlin/com/securex/feature/analyze` | `NavGraphBuilder.deviceScreen`, `DeviceScreen` |
| [ApkInspectionScreen.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/apk/ApkInspectionScreen.kt) | `kotlin/com/securex/feature/analyze/apk` | `ApkInspectionRoute`, `ApkInspectionScreen`, `ApkUiState.pageDepth`, `ApkInspectionPage` and 4 more |
| [ApkInspectionViewModel.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/apk/ApkInspectionViewModel.kt) | `kotlin/com/securex/feature/analyze/apk` | `ApkUiState`, `ApkInspectionViewModel` |
| [ApkReport.kt](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/apk/ApkReport.kt) | `kotlin/com/securex/feature/analyze/apk` | `ApkReport`, `ApkHeadline`, `ApkMatchWarning`, `ApkManifestDetails` and 2 more |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ApkInspectionViewModelTest.kt](../feature/analyze/src/test/kotlin/com/securex/feature/analyze/apk/ApkInspectionViewModelTest.kt) | `kotlin/com/securex/feature/analyze/apk` | `ApkInspectionViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/analyze/src/debug/kotlin/com/securex/feature/analyze/UiAuditFixtures.kt) | `kotlin/com/securex/feature/analyze` | `RenderAnalyzeAudit` |
| [ApkGalleryFixture.kt](../feature/analyze/src/debug/kotlin/com/securex/feature/analyze/apk/ApkGalleryFixture.kt) | `kotlin/com/securex/feature/analyze/apk` | `RenderApkGalleryFixture` |

## feature/applock

[Module files](../feature/applock/) · [Build configuration](../feature/applock/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AppLockScreen.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/AppLockScreen.kt) | `kotlin/com/securex/feature/applock` | `AppLockScreen`, `LockGalleryFooter`, `LockToggle`, `LockAction` and 1 more |
| [AppLockViewModel.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/AppLockViewModel.kt) | `kotlin/com/securex/feature/applock` | `LockStage`, `LockMessage`, `AppLockUiState`, `AppLockViewModel` |
| [ConsumerLockHalo.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/ConsumerLockHalo.kt) | `kotlin/com/securex/feature/applock` | `ConsumerLockHalo` |
| [DeviceAppLockCard.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/DeviceAppLockCard.kt) | `kotlin/com/securex/feature/applock` | `DeviceAppLockViewModel`, `DeviceAppLockCard`, `DeviceAppLockCardContent` |
| [LockInputStatus.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockInputStatus.kt) | `kotlin/com/securex/feature/applock` | `LockInputStatus` |
| [LockManagement.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockManagement.kt) | `kotlin/com/securex/feature/applock` | `LockManagement` |
| [LockMethodChoices.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockMethodChoices.kt) | `kotlin/com/securex/feature/applock` | `LockMethodChoices` |
| [LockRecovery.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockRecovery.kt) | `kotlin/com/securex/feature/applock` | `LockRecovery`, `LockRecoveryCode` |
| [LockRejectionFeedback.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockRejectionFeedback.kt) | `kotlin/com/securex/feature/applock` | `lockRejectionOffset` |
| [LockSecretInput.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockSecretInput.kt) | `kotlin/com/securex/feature/applock` | `LockSecretInput`, `LockSecretInputContent`, `PatternInput` |
| [LockServiceGuide.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/LockServiceGuide.kt) | `kotlin/com/securex/feature/applock` | `LockServiceGuide` |
| [PatternGeometry.kt](../feature/applock/src/main/kotlin/com/securex/feature/applock/PatternGeometry.kt) | `kotlin/com/securex/feature/applock` | `patternSegmentHits` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [AppLockScreenTest.kt](../feature/applock/src/test/kotlin/com/securex/feature/applock/AppLockScreenTest.kt) | `kotlin/com/securex/feature/applock` | `AppLockScreenTest` |
| [AppLockViewModelTest.kt](../feature/applock/src/test/kotlin/com/securex/feature/applock/AppLockViewModelTest.kt) | `kotlin/com/securex/feature/applock` | `AppLockViewModelTest` |
| [ConsumerLockRenderTest.kt](../feature/applock/src/test/kotlin/com/securex/feature/applock/ConsumerLockRenderTest.kt) | `kotlin/com/securex/feature/applock` | `ConsumerLockRenderTest` |
| [LockInputFeedbackTest.kt](../feature/applock/src/test/kotlin/com/securex/feature/applock/LockInputFeedbackTest.kt) | `kotlin/com/securex/feature/applock` | `LockInputFeedbackTest` |
| [PatternGeometryTest.kt](../feature/applock/src/test/kotlin/com/securex/feature/applock/PatternGeometryTest.kt) | `kotlin/com/securex/feature/applock` | `PatternGeometryTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [DeviceAppLockAudit.kt](../feature/applock/src/debug/kotlin/com/securex/feature/applock/DeviceAppLockAudit.kt) | `kotlin/com/securex/feature/applock` | `RenderDeviceAppLockAudit` |

## feature/awareness

[Module files](../feature/awareness/) · [Build configuration](../feature/awareness/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AwarenessScreen.kt](../feature/awareness/src/main/kotlin/com/securex/feature/awareness/AwarenessScreen.kt) | `kotlin/com/securex/feature/awareness` | `AwarenessDestination`, `NavController.navigateToAwareness`, `NavGraphBuilder.awarenessScreen`, `AwarenessScreen` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/awareness/src/debug/kotlin/com/securex/feature/awareness/UiAuditFixtures.kt) | `kotlin/com/securex/feature/awareness` | `RenderAwarenessAudit` |

## feature/home

[Module files](../feature/home/) · [Build configuration](../feature/home/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [HomeAppearance.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeAppearance.kt) | `kotlin/com/securex/feature/home` | `HomeGutter`, `SecureXColors.homeCanvas`, `SecureXColors.homeSummary`, `SecureXColors.homeReading` and 4 more |
| [HomeAssessment.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeAssessment.kt) | `kotlin/com/securex/feature/home` | `HomeAssessmentStatus`, `HomeAssessment`, `projectHealthActions`, `HealthUiState.homeAssessment` |
| [HomeDashboard.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeDashboard.kt) | `kotlin/com/securex/feature/home` | `HomeQuickChecksHeading`, `HomeSupportingLinks`, `HomeSupportingLink` |
| [HomeLead.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeLead.kt) | `kotlin/com/securex/feature/home` | `HomeLead`, `HomeResultBanner`, `HomeSummaryFooter`, `homeDate` |
| [HomeQuickMark.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeQuickMark.kt) | `kotlin/com/securex/feature/home` | `QuickMark`, `boardPath`, `qrFrame`, `qrCells` and 16 more |
| [HomeScreen.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeScreen.kt) | `kotlin/com/securex/feature/home` | `HomeDestination`, `NavGraphBuilder.homeScreen`, `HomeScreen`, `HomeScreenPreview` |
| [HomeSummaryRow.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeSummaryRow.kt) | `kotlin/com/securex/feature/home` | `HomeSummaryRow`, `HealthActionItem` |
| [HomeViewModel.kt](../feature/home/src/main/kotlin/com/securex/feature/home/HomeViewModel.kt) | `kotlin/com/securex/feature/home` | `HomeViewModel` |
| [OverviewProjection.kt](../feature/home/src/main/kotlin/com/securex/feature/home/OverviewProjection.kt) | `kotlin/com/securex/feature/home` | `OverviewStatus`, `OverviewProjection`, `HealthUiState.overview` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ConsumerDashboardRenderTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/ConsumerDashboardRenderTest.kt) | `kotlin/com/securex/feature/home` | `ConsumerDashboardRenderTest` |
| [HomeScreenTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/HomeScreenTest.kt) | `kotlin/com/securex/feature/home` | `HomeScreenTest` |
| [HomeTestAssessment.kt](../feature/home/src/test/kotlin/com/securex/feature/home/HomeTestAssessment.kt) | `kotlin/com/securex/feature/home` | `usbWarning`, `usbDisabled`, `openWifi`, `homeTestAssessment` |
| [HomeViewModelTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/HomeViewModelTest.kt) | `kotlin/com/securex/feature/home` | `HomeViewModelTest` |
| [OverviewProjectionTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/OverviewProjectionTest.kt) | `kotlin/com/securex/feature/home` | `OverviewProjectionTest` |
| [ScanResultFeedbackTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/ScanResultFeedbackTest.kt) | `kotlin/com/securex/feature/home` | `ScanResultFeedbackTest` |
| [VisualScanFeedbackTest.kt](../feature/home/src/test/kotlin/com/securex/feature/home/VisualScanFeedbackTest.kt) | `kotlin/com/securex/feature/home` | `VisualScanFeedbackTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/home/src/debug/kotlin/com/securex/feature/home/UiAuditFixtures.kt) | `kotlin/com/securex/feature/home` | `RenderHomeAudit` |

## feature/onboarding

[Module files](../feature/onboarding/) · [Build configuration](../feature/onboarding/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [OnboardingArtwork.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/OnboardingArtwork.kt) | `kotlin/com/securex/feature/onboarding` | `shape`, `outline`, `connections`, `shield` and 6 more |
| [OnboardingFrame.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/OnboardingFrame.kt) | `kotlin/com/securex/feature/onboarding` | `OnboardingFrame`, `ContinueToHome` |
| [OnboardingViewModel.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/OnboardingViewModel.kt) | `kotlin/com/securex/feature/onboarding` | `OnboardingViewModel`, `OnboardingUiState` |
| [SetupScreen.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/SetupScreen.kt) | `kotlin/com/securex/feature/onboarding` | `SetupScreen`, `CameraAccess` |
| [WelcomeScreen.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/WelcomeScreen.kt) | `kotlin/com/securex/feature/onboarding` | `WelcomeScreen` |
| [OnboardingNavigation.kt](../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/navigation/OnboardingNavigation.kt) | `kotlin/com/securex/feature/onboarding/navigation` | `OnboardingGraph`, `NavGraphBuilder.onboardingSection`, `hasUsageAccess` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ConsumerOnboardingTest.kt](../feature/onboarding/src/test/kotlin/com/securex/feature/onboarding/ConsumerOnboardingTest.kt) | `kotlin/com/securex/feature/onboarding` | `ConsumerOnboardingTest` |
| [ConsumerWelcomeRenderTest.kt](../feature/onboarding/src/test/kotlin/com/securex/feature/onboarding/ConsumerWelcomeRenderTest.kt) | `kotlin/com/securex/feature/onboarding` | `ConsumerWelcomeRenderTest` |
| [OnboardingAccessTest.kt](../feature/onboarding/src/test/kotlin/com/securex/feature/onboarding/OnboardingAccessTest.kt) | `kotlin/com/securex/feature/onboarding` | `OnboardingAccessTest` |
| [OnboardingViewModelTest.kt](../feature/onboarding/src/test/kotlin/com/securex/feature/onboarding/OnboardingViewModelTest.kt) | `kotlin/com/securex/feature/onboarding` | `OnboardingViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/onboarding/src/debug/kotlin/com/securex/feature/onboarding/UiAuditFixtures.kt) | `kotlin/com/securex/feature/onboarding` | `RenderOnboardingAudit` |

## feature/permissioninspector

[Module files](../feature/permissioninspector/) · [Build configuration](../feature/permissioninspector/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [DeviceApplicationsPanel.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/DeviceApplicationsPanel.kt) | `kotlin/com/securex/feature/permissioninspector` | `DeviceApplicationsPanel`, `DeviceSpecialAccessPanel` |
| [DevicePermissionIcons.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/DevicePermissionIcons.kt) | `kotlin/com/securex/feature/permissioninspector` | `DevicePermissionIconsViewModel`, `DevicePermissionIcons` |
| [InspectorAppRow.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/InspectorAppRow.kt) | `kotlin/com/securex/feature/permissioninspector` | `InspectorScope`, `SpecialAccess.titleRes`, `PermissionCluster.titleRes`, `InspectorAppDetails` and 1 more |
| [InspectorOverviewAction.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/InspectorOverviewAction.kt) | `kotlin/com/securex/feature/permissioninspector` | `InspectorOverviewAction` |
| [InspectorPermissionDetail.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/InspectorPermissionDetail.kt) | `kotlin/com/securex/feature/permissioninspector` | `InspectorPermissionDetail`, `PermissionCluster.shortPurposeRes`, `PermissionCluster.purposeRes` |
| [InspectorSearch.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/InspectorSearch.kt) | `kotlin/com/securex/feature/permissioninspector` | `InspectorSearch` |
| [PermissionGallery.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/PermissionGallery.kt) | `kotlin/com/securex/feature/permissioninspector` | `PermissionAppOverview`, `PermissionCount`, `PermissionAppListRow`, `PermissionAppIdentity` and 5 more |
| [PermissionGroups.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/PermissionGroups.kt) | `kotlin/com/securex/feature/permissioninspector` | `PermissionGroups`, `primaryPermissions` |
| [PermissionInspectorScreen.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/PermissionInspectorScreen.kt) | `kotlin/com/securex/feature/permissioninspector` | `PermissionInspectorDestination`, `NavController.navigateToPermissionInspector`, `NavGraphBuilder.permissionInspectorScreen`, `PermissionInspectorScreen` and 3 more |
| [PermissionInspectorViewModel.kt](../feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/PermissionInspectorViewModel.kt) | `kotlin/com/securex/feature/permissioninspector` | `InspectorUiState`, `InspectorUiState.appsWithReportedSpecialAccess`, `InspectorUiState.visibleApps`, `PermissionInspectorViewModel` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ConsumerAccessRenderTest.kt](../feature/permissioninspector/src/test/kotlin/com/securex/feature/permissioninspector/ConsumerAccessRenderTest.kt) | `kotlin/com/securex/feature/permissioninspector` | `ConsumerAccessRenderTest` |
| [PermissionInspectorScreenTest.kt](../feature/permissioninspector/src/test/kotlin/com/securex/feature/permissioninspector/PermissionInspectorScreenTest.kt) | `kotlin/com/securex/feature/permissioninspector` | `PermissionInspectorScreenTest` |
| [PermissionInspectorViewModelTest.kt](../feature/permissioninspector/src/test/kotlin/com/securex/feature/permissioninspector/PermissionInspectorViewModelTest.kt) | `kotlin/com/securex/feature/permissioninspector` | `PermissionInspectorViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/permissioninspector/src/debug/kotlin/com/securex/feature/permissioninspector/UiAuditFixtures.kt) | `kotlin/com/securex/feature/permissioninspector` | `RenderPermissioninspectorAudit` |

## feature/securityscore

[Module files](../feature/securityscore/) · [Build configuration](../feature/securityscore/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [ActionCenterScreen.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterScreen.kt) | `kotlin/com/securex/feature/securityscore` | `NavGraphBuilder.actionCenterScreen`, `ActionCenterScreen`, `Severity.actionLabel`, `ActionCenterPanel` |
| [ActionCenterViewModel.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterViewModel.kt) | `kotlin/com/securex/feature/securityscore` | `ActionCenterUiState`, `ActionCenterViewModel` |
| [ConsumerReviewPanel.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ConsumerReviewPanel.kt) | `kotlin/com/securex/feature/securityscore` | `ConsumerReviewPanel` |
| [DeviceAssessmentGallery.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceAssessmentGallery.kt) | `kotlin/com/securex/feature/securityscore` | `NavGraphBuilder.deviceAssessmentScreen`, `ScanRead`, `DeviceAssessmentScreen`, `DeviceScanProgress` and 5 more |
| [DeviceReviewPresentation.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceReviewPresentation.kt) | `kotlin/com/securex/feature/securityscore` | `DeviceReviewLead`, `DeviceReviewStatus`, `deviceReviewDay`, `deviceReviewTime` and 1 more |
| [DeviceScanDial.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceScanDial.kt) | `kotlin/com/securex/feature/securityscore` | `DeviceScanDial`, `DrawScope.drawHandset` |
| [DeviceScanEntry.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceScanEntry.kt) | `kotlin/com/securex/feature/securityscore` | `scanScopes`, `DeviceScanEntryArtwork`, `ScanEntryScope`, `ScanEntryPhone` and 1 more |
| [HealthTimelineScreen.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/HealthTimelineScreen.kt) | `kotlin/com/securex/feature/securityscore` | `HealthTimelineUiState`, `HealthTimelineViewModel`, `NavGraphBuilder.healthTimelineScreen`, `InlineHealthTimeline` and 1 more |
| [IssueDetailScreen.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/IssueDetailScreen.kt) | `kotlin/com/securex/feature/securityscore` | `IssueDetailDestination`, `NavController.navigateToIssueDetail`, `NavGraphBuilder.issueDetailScreen`, `IssueDetailScreen` |
| [SecurityHealthViewModel.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityHealthViewModel.kt) | `kotlin/com/securex/feature/securityscore` | `SecurityHealthViewModel` |
| [SecurityScoreScreen.kt](../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityScoreScreen.kt) | `kotlin/com/securex/feature/securityscore` | `SecurityScoreDestination`, `NavController.navigateToSecurityScore`, `NavController.navigateToDeviceProtection`, `NavGraphBuilder.securityScoreScreen` and 10 more |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ActionCenterScreenTest.kt](../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/ActionCenterScreenTest.kt) | `kotlin/com/securex/feature/securityscore` | `ActionCenterScreenTest` |
| [ActionCenterViewModelTest.kt](../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/ActionCenterViewModelTest.kt) | `kotlin/com/securex/feature/securityscore` | `ActionCenterViewModelTest` |
| [DeviceGalleryRenderTest.kt](../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/DeviceGalleryRenderTest.kt) | `kotlin/com/securex/feature/securityscore` | `DeviceGalleryRenderTest` |
| [HealthScreenTest.kt](../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/HealthScreenTest.kt) | `kotlin/com/securex/feature/securityscore` | `HealthScreenTest` |
| [SecurityHealthViewModelTest.kt](../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/SecurityHealthViewModelTest.kt) | `kotlin/com/securex/feature/securityscore` | `SecurityHealthViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/securityscore/src/debug/kotlin/com/securex/feature/securityscore/UiAuditFixtures.kt) | `kotlin/com/securex/feature/securityscore` | `RenderSecurityscoreAudit`, `RenderInlineReviewAudit` |

## feature/settings

[Module files](../feature/settings/) · [Build configuration](../feature/settings/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AppearanceScreen.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/AppearanceScreen.kt) | `kotlin/com/securex/feature/settings` | `AppearanceRoute`, `AppearanceScreen` |
| [DataControlsScreen.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/DataControlsScreen.kt) | `kotlin/com/securex/feature/settings` | `DataControlsRoute`, `DataControlsScreen`, `HealthDataControls`, `HealthDataRow` and 1 more |
| [HealthDataControls.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/HealthDataControls.kt) | `kotlin/com/securex/feature/settings` | `HealthDataState`, `HealthDataViewModel` |
| [HistoryScreens.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/HistoryScreens.kt) | `kotlin/com/securex/feature/settings` | `HistoryRoute`, `HistoryScreen`, `HistoryRow`, `historyDate` |
| [HistoryViewModel.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/HistoryViewModel.kt) | `kotlin/com/securex/feature/settings` | `HistoryUiState`, `HistoryViewModel` |
| [InfoScreens.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/InfoScreens.kt) | `kotlin/com/securex/feature/settings` | `CapabilitiesScreen`, `AboutScreen` |
| [LanguageScreen.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/LanguageScreen.kt) | `kotlin/com/securex/feature/settings` | `LanguageRoute`, `LanguageScreen` |
| [PrivacyScreen.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/PrivacyScreen.kt) | `kotlin/com/securex/feature/settings` | `PrivacyScreen`, `DetailedPolicy`, `PolicySection` |
| [SettingsArtwork.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsArtwork.kt) | `kotlin/com/securex/feature/settings` | `SettingsScene`, `SettingsFeature`, `SettingsArt`, `DrawScope.drawPanel` and 5 more |
| [SettingsDeletion.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsDeletion.kt) | `kotlin/com/securex/feature/settings` | `DeletionScope`, `DeletionPage`, `DeletionPrompt`, `DeletionButtons` |
| [SettingsGalleryComponents.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsGalleryComponents.kt) | `kotlin/com/securex/feature/settings` | `SettingsSectionTitle`, `SettingsRow`, `SettingsEndIcon`, `SettingsDivider` and 3 more |
| [SettingsScaffold.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsScaffold.kt) | `kotlin/com/securex/feature/settings` | `SettingsScaffold`, `effectiveLanguage` |
| [SettingsScreen.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsScreen.kt) | `kotlin/com/securex/feature/settings` | `SettingsActions`, `SettingsRoute`, `SettingsScreen`, `SettingsHelp` and 4 more |
| [SettingsStatus.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsStatus.kt) | `kotlin/com/securex/feature/settings` | `SettingsStatus` |
| [SettingsViewModel.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsViewModel.kt) | `kotlin/com/securex/feature/settings` | `SettingsUiState`, `SettingsError`, `SettingsViewModel` |
| [SettingsNavigation.kt](../feature/settings/src/main/kotlin/com/securex/feature/settings/navigation/SettingsNavigation.kt) | `kotlin/com/securex/feature/settings/navigation` | `SettingsDestination`, `NavGraphBuilder.settingsSection` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ConsumerSettingsRenderTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/ConsumerSettingsRenderTest.kt) | `kotlin/com/securex/feature/settings` | `ConsumerSettingsRenderTest` |
| [ConsumerSettingsTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/ConsumerSettingsTest.kt) | `kotlin/com/securex/feature/settings` | `ConsumerSettingsTest` |
| [DataControlsScreenTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/DataControlsScreenTest.kt) | `kotlin/com/securex/feature/settings` | `DataControlsScreenTest` |
| [HealthDataControlsTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/HealthDataControlsTest.kt) | `kotlin/com/securex/feature/settings` | `HealthDataControlsTest` |
| [HealthDataViewModelTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/HealthDataViewModelTest.kt) | `kotlin/com/securex/feature/settings` | `HealthDataViewModelTest` |
| [HistoryViewModelTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/HistoryViewModelTest.kt) | `kotlin/com/securex/feature/settings` | `HistoryViewModelTest` |
| [PrivacyScreenTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/PrivacyScreenTest.kt) | `kotlin/com/securex/feature/settings` | `PrivacyScreenTest` |
| [SettingsViewModelTest.kt](../feature/settings/src/test/kotlin/com/securex/feature/settings/SettingsViewModelTest.kt) | `kotlin/com/securex/feature/settings` | `SettingsViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/settings/src/debug/kotlin/com/securex/feature/settings/UiAuditFixtures.kt) | `kotlin/com/securex/feature/settings` | `RenderSettingsAudit`, `sampleHistory`, `sampleEntry` |

## feature/smsscanner

[Module files](../feature/smsscanner/) · [Build configuration](../feature/smsscanner/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [SmsResultPage.kt](../feature/smsscanner/src/main/kotlin/com/securex/feature/smsscanner/SmsResultPage.kt) | `kotlin/com/securex/feature/smsscanner` | `SmsResultPage`, `SmsLinkPage`, `SmsScannerUiState.Success.hostAt`, `SmsLinkCheck.errorRes` |
| [SmsScannerScreen.kt](../feature/smsscanner/src/main/kotlin/com/securex/feature/smsscanner/SmsScannerScreen.kt) | `kotlin/com/securex/feature/smsscanner` | `SmsScannerDestination`, `NavController.navigateToSmsScanner`, `SharedSmsInput`, `NavGraphBuilder.smsScannerScreen` and 6 more |
| [SmsScannerViewModel.kt](../feature/smsscanner/src/main/kotlin/com/securex/feature/smsscanner/SmsScannerViewModel.kt) | `kotlin/com/securex/feature/smsscanner` | `SmsScannerUiState`, `SmsScannerViewModel` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [SmsScannerScreenTest.kt](../feature/smsscanner/src/test/kotlin/com/securex/feature/smsscanner/SmsScannerScreenTest.kt) | `kotlin/com/securex/feature/smsscanner` | `SmsScannerScreenTest` |
| [SmsScannerViewModelTest.kt](../feature/smsscanner/src/test/kotlin/com/securex/feature/smsscanner/SmsScannerViewModelTest.kt) | `kotlin/com/securex/feature/smsscanner` | `SmsScannerViewModelTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/smsscanner/src/debug/kotlin/com/securex/feature/smsscanner/UiAuditFixtures.kt) | `kotlin/com/securex/feature/smsscanner` | `RenderSmsscannerAudit` |

## feature/urlscanner

[Module files](../feature/urlscanner/) · [Build configuration](../feature/urlscanner/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [LinkResultPage.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/LinkResultPage.kt) | `kotlin/com/securex/feature/urlscanner` | `LinkProgressPage`, `LinkResultPage` |
| [SharedUrlInput.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/SharedUrlInput.kt) | `kotlin/com/securex/feature/urlscanner` | `SharedUrlInput` |
| [UrlScannerRoute.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerRoute.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerRoute`, `plainClipboardText` |
| [UrlScannerScreen.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerScreen.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerScreen`, `UrlScannerUiState.pageDepth`, `LinkInputPage`, `ContentModeSwitch` and 3 more |
| [UrlScannerUiState.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerUiState.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerUiState`, `UrlScannerError` |
| [UrlScannerViewModel.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerViewModel.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerViewModel` |
| [UrlScannerNavigation.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/navigation/UrlScannerNavigation.kt) | `kotlin/com/securex/feature/urlscanner/navigation` | `UrlScannerDestination`, `NavController.navigateToUrlScanner`, `NavController.navigateToQrScanner`, `NavGraphBuilder.urlScannerScreen` |
| [LuminancePlane.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/LuminancePlane.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `readLuminancePlane` |
| [QrDestinationPage.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrDestinationPage.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `DecodedQrPage`, `QrAddressLine`, `UnsupportedQrPage` |
| [QrFrameDecoder.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrFrameDecoder.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `QrFrameDecoder` |
| [QrScannerScreen.kt](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrScannerScreen.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `QrScannerRoute`, `QrScannerScreen`, `CameraFrame`, `QrCameraPreview` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [UrlScannerScreenTest.kt](../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/UrlScannerScreenTest.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerScreenTest` |
| [UrlScannerViewModelTest.kt](../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/UrlScannerViewModelTest.kt) | `kotlin/com/securex/feature/urlscanner` | `UrlScannerViewModelTest` |
| [LuminancePlaneTest.kt](../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/qr/LuminancePlaneTest.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `LuminancePlaneTest` |
| [QrFrameDecoderTest.kt](../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/qr/QrFrameDecoderTest.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `QrFrameDecoderTest` |
| [QrScannerScreenTest.kt](../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/qr/QrScannerScreenTest.kt) | `kotlin/com/securex/feature/urlscanner/qr` | `QrScannerScreenTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [UiAuditFixtures.kt](../feature/urlscanner/src/debug/kotlin/com/securex/feature/urlscanner/UiAuditFixtures.kt) | `kotlin/com/securex/feature/urlscanner` | `RenderUrlscannerAudit` |

## feature/wifianalyzer

[Module files](../feature/wifianalyzer/) · [Build configuration](../feature/wifianalyzer/build.gradle.kts)

### Production

| File | Package path below `src/main` | Declarations |
| --- | --- | --- |
| [AppTrafficScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/AppTrafficScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `AppTrafficScreen`, `BlockedAttemptsPanel` |
| [CountryOutline.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/CountryOutline.kt) | `kotlin/com/securex/feature/wifianalyzer` | `CountryOutline` |
| [DiagnosticBanner.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/DiagnosticBanner.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DiagnosticBanner` |
| [DiagnosticsViewModel.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/DiagnosticsViewModel.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DiagnosticsUi`, `DiagnosticsViewModel` |
| [DnsDiagnosticsScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/DnsDiagnosticsScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DnsDiagnosticsScreen`, `DnsDiagnosticsContent`, `ResolverFacts`, `ConnectionIllustration` and 5 more |
| [DnsDiagnosticsViewModel.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/DnsDiagnosticsViewModel.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DnsDiagnosticsUiState`, `DnsDiagnosticsViewModel` |
| [InternetAccessScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/InternetAccessScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `InternetAccessScreen`, `InternetAccessFilters`, `InternetAccessAppRow` |
| [InternetAccessViewModel.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/InternetAccessViewModel.kt) | `kotlin/com/securex/feature/wifianalyzer` | `InternetAppFilter`, `InternetAccessState`, `InternetAccessViewModel` |
| [InternetActivityScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/InternetActivityScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `InternetActivityScreen`, `TrafficOverview`, `AppUsagePanel`, `UsageRange` |
| [MeasuredTrace.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/MeasuredTrace.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DrawScope.drawMeasuredTrace`, `Path.curveBetween`, `tangent` |
| [NetworkActionProgress.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkActionProgress.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkActionProgress`, `NetworkWorkRow`, `NetworkCancelButton` |
| [NetworkConsentDialog.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkConsentDialog.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkConsentDialog` |
| [NetworkDevicesRoute.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkDevicesRoute.kt) | `kotlin/com/securex/feature/wifianalyzer` | `DevicesUi`, `NetworkDevicesViewModel`, `NetworkDevicesRoute`, `NetworkDevicesScreen` and 1 more |
| [NetworkGallery.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkGallery.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkPanel`, `rootLabels`, `NetworkChoicePair`, `NetworkPanel.isRoot` and 2 more |
| [NetworkHubScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkHubScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkHubScreen`, `NetworkLinkFact`, `NetworkAdditionalEntry` |
| [NetworkLinkDetails.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkLinkDetails.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkLinkDetails`, `rememberNetworkLinkDetails`, `NetworkCapabilities.linkDetails` |
| [NetworkMeasurementScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkMeasurementScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkMeasurementScreen`, `NetworkMeasurementContent`, `MeasurementResult`, `LocalAddresses` and 4 more |
| [NetworkNumbers.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkNumbers.kt) | `kotlin/com/securex/feature/wifianalyzer` | `compactPacketCount` |
| [NetworkPostureViewModel.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPostureViewModel.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkWork`, `NetworkTestSession`, `NetworkPostureViewModel` |
| [NetworkPresentation.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPresentation.kt) | `kotlin/com/securex/feature/wifianalyzer` | `HealthUiState.networkChecks`, `NetworkMessage`, `HealthUiState.networkMessage`, `HealthCheck.networkAdvice` |
| [NetworkProtectionPanels.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkProtectionPanels.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkAdditionalScreen`, `PrivateDnsGuide`, `DnsStep`, `ManualAccordion` and 2 more |
| [NetworkReferenceParts.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkReferenceParts.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkBadge`, `NetworkMasterRule`, `GalleryToolRow` |
| [NetworkRoute.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkRoute.kt) | `kotlin/com/securex/feature/wifianalyzer` | `WifiAnalyzerDestination`, `NavController.navigateToWifiAnalyzer`, `NavGraphBuilder.wifiAnalyzerScreen`, `NetworkPanel.depth` |
| [NetworkScanDetails.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkScanDetails.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkScanDetails` |
| [NetworkScanMark.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkScanMark.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkScanMark` |
| [NetworkScanProgress.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkScanProgress.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkScanProgress` |
| [NetworkScanVisuals.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkScanVisuals.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkScanVisuals`, `NetworkRescanButton`, `NetworkScanEmblem` |
| [NetworkTestResults.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkTestResults.kt) | `kotlin/com/securex/feature/wifianalyzer` | `TestStatus`, `NetworkTestRow`, `networkTestRows`, `RouterService.title` and 6 more |
| [NetworkTrafficPresentation.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkTrafficPresentation.kt) | `kotlin/com/securex/feature/wifianalyzer` | `trafficRateLabel`, `trafficBytesLabel`, `liveTrafficRateLabel`, `byteUnits` and 7 more |
| [NetworkTrafficViewModel.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkTrafficViewModel.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkTrafficUi`, `NetworkTrafficViewModel` |
| [NetworkWorkDial.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkWorkDial.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkWorkDial`, `NetworkDialFace`, `androidx.compose.ui.graphics.drawscope.DrawScope.drawGlobe` |
| [RouterSecurityGuide.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/RouterSecurityGuide.kt) | `kotlin/com/securex/feature/wifianalyzer` | `RouterSecurityGuide`, `disclosureState` |
| [TrafficPeriodChart.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/TrafficPeriodChart.kt) | `kotlin/com/securex/feature/wifianalyzer` | `TrafficPeriod.label`, `clock`, `secondClock`, `trafficClock` and 3 more |
| [WifiAnalyzerScreen.kt](../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/WifiAnalyzerScreen.kt) | `kotlin/com/securex/feature/wifianalyzer` | `WifiAnalyzerScreen`, `NetworkActionFindings` |

### Host tests

| File | Package path below `src/test` | Declarations |
| --- | --- | --- |
| [ConsumerNetworkRenderTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/ConsumerNetworkRenderTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `ConsumerNetworkRenderTest` |
| [InternetAccessViewModelTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/InternetAccessViewModelTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `InternetAccessViewModelTest` |
| [NetworkCodePreviewTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkCodePreviewTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkCodePreviewTest` |
| [NetworkDevicesViewModelTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkDevicesViewModelTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkDevicesViewModelTest` |
| [NetworkFixtures.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkFixtures.kt) | `kotlin/com/securex/feature/wifianalyzer` | `networkFixture` |
| [NetworkNumberingTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkNumberingTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkNumberingTest` |
| [NetworkPostureViewModelTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkPostureViewModelTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkPostureViewModelTest` |
| [NetworkPresentationTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkPresentationTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkPresentationTest` |
| [NetworkProtectionRenderTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkProtectionRenderTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkProtectionRenderTest` |
| [NetworkRepairTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkRepairTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkRepairTest` |
| [NetworkScreenTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkScreenTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkScreenTest` |
| [NetworkTestSessionTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkTestSessionTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkTestSessionTest` |
| [NetworkTrafficPresentationTest.kt](../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkTrafficPresentationTest.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkTrafficPresentationTest` |

### Debug

| File | Package path below `src/debug` | Declarations |
| --- | --- | --- |
| [NetworkCodeAdditional.kt](../feature/wifianalyzer/src/debug/kotlin/com/securex/feature/wifianalyzer/NetworkCodeAdditional.kt) | `kotlin/com/securex/feature/wifianalyzer` | `NetworkCodeAdditional` |
| [NetworkCodePreview.kt](../feature/wifianalyzer/src/debug/kotlin/com/securex/feature/wifianalyzer/NetworkCodePreview.kt) | `kotlin/com/securex/feature/wifianalyzer` | `CodeNetworkPage`, `NetworkCodePreview`, `CodeNetworkResult`, `codeNetworkResultTitle` and 4 more |
| [UiAuditFixtures.kt](../feature/wifianalyzer/src/debug/kotlin/com/securex/feature/wifianalyzer/UiAuditFixtures.kt) | `kotlin/com/securex/feature/wifianalyzer` | `RenderWifianalyzerAudit` |
