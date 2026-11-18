# Phase 2 Learning Guide: Platform Foundation

> Updated behavior after the 2026-10-08 audit: startup/settings failures are recoverable,
> and onboarding saves once before navigation. See [audit repairs](audit-repairs.md).

> **What Phase 2 added:**
> - first-run onboarding;
> - a real Settings tab (Language, Appearance, Capabilities, How it works, History, Data controls);
> - saved preferences (DataStore);
> - Arabic/English switching and dark mode;
> - a splash screen;
> - automatic checks on GitHub (CI).
>
> **Study checkpoint deferred:** You chose to answer the Phase 1 and Phase 2 exercises and the
> nine-step URL-flow question together during the Phase 3 study review. No answers are due now.
> Keep [the Phase 1 question](phase-1-foundation.md)
> and Section 5 below for that review. Phase 2 implementation is complete; Phase 3 starts only
> when you request it.

---

## 1. Three flows to understand

### Flow A: what happens when the app starts
| # | Where | What happens |
|---|---|---|
| 1 | [MainActivity.kt](../../app/src/main/kotlin/com/securex/MainActivity.kt) | `installSplashScreen()` shows the black tile with the gold mark. |
| 2 | [MainActivityViewModel.kt](../../app/src/main/kotlin/com/securex/MainActivityViewModel.kt) | Starts reading preferences from disk. The state is `Loading`, so the splash stays (`setKeepOnScreenCondition`). |
| 3 | [DataStoreUserPreferencesRepository.kt](../../core/data/src/main/kotlin/com/securex/core/data/preferences/DataStoreUserPreferencesRepository.kt) | Reads the theme and the onboarding flag. The state becomes `Ready`. |
| 4 | MainActivity | Picks dark or light (`ThemeMode` + the device setting), then draws `SecureXTheme { SecureXApp(...) }`. |
| 5 | [SecureXApp.kt](../../app/src/main/kotlin/com/securex/ui/SecureXApp.kt) → [SecureXNavHost.kt](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt) | On first launch, the start screen is `OnboardingGraph`; otherwise `HomeDestination`. The bottom bar is hidden during onboarding. |

### Flow B: switching to dark mode
1. [AppearanceScreen.kt](../../feature/settings/src/main/kotlin/com/securex/feature/settings/AppearanceScreen.kt): you tap "Dark", which calls `viewModel.setThemeMode(DARK)`.
2. [SettingsViewModel.kt](../../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsViewModel.kt) calls `preferencesRepository.setThemeMode(...)`. That's the **port**, so it doesn't know about DataStore.
3. DataStore writes the file. Its `Flow` emits new preferences to **every** observer.
4. `MainActivityViewModel` observes the same Flow, so `MainActivity` recomposes with `darkTheme = true`.
5. `SecureXTheme` swaps `LightSecureXColors` for `DarkSecureXColors`, and every screen recolors.

**The lesson:** no screen tells another screen "the theme changed". There is **one source of truth** (DataStore), and everyone observes it. This is the "single source of truth" principle from Phase 0 §15.

### Flow C: switching language
1. [LanguageScreen.kt](../../feature/settings/src/main/kotlin/com/securex/feature/settings/LanguageScreen.kt) calls `viewModel.setLanguage(ENGLISH)`.
2. The `AppLanguageController` port goes to [AppCompatLanguageController.kt](../../core/data/src/main/kotlin/com/securex/core/data/preferences/AppCompatLanguageController.kt), which calls `AppCompatDelegate.setApplicationLocales(...)`.
3. Android saves the choice and **recreates the screen**. Resources now come from `values-en/`, and the layout direction flips to left-to-right automatically.
4. The ViewModel survives the recreation (that's what ViewModels are for), so you stay on the Language screen.

---

## 2. New concepts

### DataStore
- A small key-value file in app-private storage. Here it holds `theme_mode` and `onboarding_completed`;
  Phase 3 also uses the shared file for history consent, so a silent reset would affect consent.
- It's **asynchronous**: reading never freezes the screen, and it exposes a `Flow` that emits every change.
- It replaces the older `SharedPreferences`.
- It's provided as a `@Singleton` in [DataModule.kt](../../core/data/src/main/kotlin/com/securex/core/data/di/DataModule.kt), because two DataStore objects on one file would corrupt it.

### StateFlow and recoverable reads
The original Phase 2 used `map(...).stateIn(...)`. After the audit, each ViewModel exposes a read-only
`StateFlow` backed by a private `MutableStateFlow`, with an explicitly managed observation job.
- Startup begins reading immediately and transitions from `Loading` to `Ready` or `Failed`.
  A failure dismisses the splash into a retry screen; it does not fabricate stored preferences.
- Settings exposes loading, busy and typed error states. Retry cancels the old observer and starts
  another collection. Writes and language changes handle failure without falsely changing selection.
- Canceling a coroutine is not a storage failure. Re-throw `CancellationException`.
- Observation jobs belong to `viewModelScope` and are canceled when the ViewModel is cleared.

### Ports again (consistent with Phase 1)
- `UserPreferencesRepository` and `AppLanguageController` live in **core:domain**.
- Their implementations live in **core:data**.
- **Test:** `SettingsViewModelTest` swaps in in-memory fakes from [core:testing](../../core/testing/src/main/kotlin/com/securex/core/testing/FakePreferences.kt). The same pattern as the fake detector.

### Theming with semantic tokens
- [Color.kt](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Color.kt) has two palettes with **the same names**: `LightSecureXColors` and `DarkSecureXColors`.
- Screens never say "white". They say `colors.paper` or `colors.onGold`, and the theme decides the actual value.
- That's why dark mode needed **zero changes** in most screens.
- `onX` means "the text color to use on X".

### Accessibility: contrast
WCAG requires a contrast ratio of at least **4.5:1** for normal text and 3:1 for icons. The palette's amber text on its soft background scored 2.2:1, which fails. So each status color has a `…Text` shade (e.g. `amberText`) that passes in both themes. The checks are recorded in ADR-0004.

### Per-app language
- Android 13+ has a built-in per-app language setting.
- AppCompat brings the same feature to older Android versions.
- We declared our languages with `generateLocaleConfig` and `resources.properties`.
- Try it: on Android 13+, open *Settings → Apps → SecureX → Language*.

### Splash screen
`core-splashscreen` gives every Android version the Android 12+ splash style.

### Nested navigation graph
- Onboarding is one **graph** (`OnboardingGraph`) containing Welcome and Setup.
- When it finishes, `popUpTo<OnboardingGraph> { inclusive = true }` removes the whole graph from history, so the Back button can't return to the welcome screen.
- See [OnboardingNavigation.kt](../../feature/onboarding/src/main/kotlin/com/securex/feature/onboarding/navigation/OnboardingNavigation.kt).

### Continuous Integration (CI)
- [.github/workflows/android.yml](../../.github/workflows/android.yml) runs on GitHub's servers after every push: build, tests, lint.
- A ✅ or ❌ appears next to each commit on GitHub.
- **Defense value:** "every change is automatically verified".

---

## 3. A bug the tests caught, and the lesson

`SettingsViewModelTest` failed at first. The ViewModel was created as a class property, which runs **before** the test rule (`MainDispatcherRule`) installs the test dispatcher. Its coroutines then ran somewhere the test couldn't control.

The fix was `by lazy { ... }`, which creates the ViewModel inside the test.

**Lesson:** in coroutine tests, *when* objects are created matters.

---

## 4. Defense Q&A (Phase 2)

**Q: Where are settings stored, and is that safe?**
In a DataStore file in app-private storage. Other apps can't read it, and it's excluded from backups. It contains only the theme and the onboarding flag, nothing about the user's security.

**Q: Why DataStore and not a database?**
Two values don't need a database. Phase 0 says to use Room only for structured data, and that arrives in Phase 3 with history.

**Q: How does dark mode work without changing every screen?**
Screens use semantic color names, and the theme supplies a light or dark palette with the same names. The choice is stored once and observed by the whole app.

**Q: How does the Arabic/English switch work?**
Through Android's per-app language API. Android stores the choice, reloads resources from `values/` (Arabic) or `values-en/` (English), and mirrors the layout direction.

**Q: Why is there no flash of the wrong theme at startup?**
The splash stays while preferences are loading (`setKeepOnScreenCondition`). Successful reads choose
the stored theme before drawing the app; failed reads show an explicitly labeled retry screen using
the system theme, without inferring saved settings or onboarding completion.

**Q: What is CI and why use it?**
An automated server that builds, tests and lints every push, so broken code is detected immediately.

**Q: How did you make sure the colors are accessible?**
We calculated WCAG contrast ratios for every text/background pair and added darker or lighter text shades where the palette failed.

---

## 5. Exercises (save for the Phase 3 study review)

1. **Single source of truth.** Switch to Dark in Appearance, then go to Home. Explain in one paragraph *which object* told Home to recolor. Hint: none did directly.
2. **Add a theme option.** Add `ThemeMode.HIGH_CONTRAST` to the enum and build. Read the compiler errors: every `when` that must handle it is listed. Then revert.
3. **Language on Android 13+.** Change SecureX's language from *Android system settings*, open the app, and check that the Language screen shows the change.
4. **Write a test.** In `DataStoreUserPreferencesRepositoryTest`, add a test proving that `setThemeMode(LIGHT)` followed by `setThemeMode(DARK)` leaves `DARK`.
5. **Read CI.** Open the repository on GitHub → *Actions*, open the latest run, and find the "Unit tests" step log.

## 6. Questions to think about (save for the same review)

1. If the phone uses dark mode but SecureX is set to Light, which value wins? Trace it from
   DataStore through `MainActivity` to `SecureXTheme`.
2. Why does changing a language recreate the Activity, while changing a theme can redraw Compose
   in place? Which state survives both changes?
3. What would a first-time user see if the preferences file is still loading? What prevents Home
   from appearing briefly before onboarding?
4. What is the difference between a color's fill token, its `…Text` token, and its `on…` token?
   Use the warning card as an example.
5. Which Settings pages display real saved state today, and which explain features that will be
   implemented in later phases? How would you prove the distinction to a professor?

Use the three flows in Section 1 and the linked code as your study notes. When you answer, explain
the path through the files in your own words; memorizing class names alone is not the goal.
