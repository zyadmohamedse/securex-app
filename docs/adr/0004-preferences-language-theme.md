# ADR-0004: Preferences, language and theme

- **Status:** Accepted, 2026-10-02
- **Decides:** how SecureX stores settings, switches language, and supports dark mode (Phase 2).

## Decisions

1. **DataStore (Preferences) stores small settings.** It holds the theme mode and the onboarding flag in `core:data`.
   - It is behind the domain port `UserPreferencesRepository`, exposed as a `Flow`, so it is the single source of truth.
   - Room is not used, because there is no structured data yet (Phase 0: "Room only where needed").
2. **Language uses Android's per-app language API (AppCompat), not our own storage.**
   - Android 13+ stores the choice itself and also shows it under *System settings → Apps → SecureX → Language*.
   - On older versions, AppCompat stores it through `AppLocalesMetadataHolderService` (`autoStoreLocales`).
   - `generateLocaleConfig` plus `res/resources.properties` (`unqualifiedResLocale=ar`) declare that we ship Arabic (default) and English.
   - Consequence: `MainActivity` is an `AppCompatActivity`, and the window theme is an AppCompat theme.
3. **Dark theme palette.** The brand kit defines no dark palette, so `DarkSecureXColors` is derived from Black Gold:
   - same roles, near-black surfaces, a gold primary button (as on the dark welcome screen);
   - every text pair checked for WCAG 4.5:1;
   - to be replaced if the designer delivers official dark tokens.
4. **Accessible status text shades.** Each status color has a darker `…Text` shade in light mode and a lighter one in dark mode. The palette's amber and coral fail contrast as text on their soft backgrounds.
5. **Splash and first run.**
   - The `core-splashscreen` splash stays visible until preferences load, so there is no flash of the wrong theme or screen.
   - Onboarding (Welcome → Setup) is shown once, decided when the app starts.
   - Onboarding is removed from the back stack when it finishes.

## Alternatives considered
- **Storing the language in DataStore and wrapping `Context` manually.** Rejected: fragile, and it duplicates what Android provides.
- **Following the system theme only.** Rejected: the design includes an Appearance screen with three choices.

## Moved out of Phase 2
- **`core:security` → Phase 3.** Nothing sensitive is persisted yet, so a redaction module would be empty.
- **detekt/ktlint → Phase 9.** Android Lint runs everywhere, and third-party analyzers often lag behind new Kotlin versions.

## Phase 9 update (2026-10-10)

Phase 9 adds an isolated pinned ktlint CLI with an explicit historical style baseline and a new-debt
CI gate. New Phase 9 handwritten files are formatted; this does not claim all legacy source is clean.
Detekt type-resolution remains deferred against the app's newer Kotlin compiler. See
[ADR-0012](0012-release-hardening-and-device-tests.md) for compatibility and verification choices.
