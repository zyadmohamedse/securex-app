# ADR-0005: Offline URL rules, ZXing QR input and opt-in history

- Status: Accepted for Phase 3 implementation, 2026-10-05
- Context: Phase 3 is authorized before the URL model is delivered. No ML simulation is allowed.

## Decisions

1. Parse with Java URI and IDN in pure Kotlin domain code. Keep original and analytical forms
   distinct; preserve path, query, fragment and percent encoding. Never resolve or open a URL.
2. Offline rules emit Evidence codes with RULE/HEURISTIC provenance. Version 1 only flags
   mixed-script labels, user-info tricks and selected brand-domain mismatches as SUSPICIOUS;
   other indicators remain UNCERTAIN without a model. Rules never independently claim PHISHING
   or NO_SIGNIFICANT_RISK. Qualitative rule confidence stays LOW.
3. Bind an explicit UnavailableUrlThreatDetector instead of the old URL demo stub. The model
   swap still occurs solely in DetectorModule. Leave the SMS demo for Phase 4.
4. Use CameraX 1.5.2 with ZXing core 3.5.4, a local QR decoder, instead of bundled ML Kit.
   This avoids adding a model/runtime and meets the offline boundary. Camera permission is
   requested only when scanning; denial must allow paste and a system-settings recovery path.
5. Android SEND text/plain shares enter the existing launcher activity, the only exported
   activity. Bound and structurally validate external text. Prefill requires user confirmation;
   raw URLs are never navigation arguments or saved-state values.
   Pending shares live in MainActivityViewModel memory across rotation. Only the non-sensitive
   scanQr mode Boolean is a URL-route argument. The debug Compose PreviewActivity is overridden
   to non-exported so the launcher remains the only exported Activity after manifest merging.
6. Room 2.8.5 stores at most 100 opt-in summaries: canonical ASCII host, timestamp, verdict,
   confidence, engine kind/version and policy version. No paths, user info, ports, queries,
   fragments, raw QR payloads or SMS. History defaults OFF. Disabling prevents future records;
   clearing requires confirmation and keeps theme/language/onboarding preferences.
7. core:security owns the host-only storage redactor and documented logging boundary.

## Limits

The rule lists are deliberately small and not a reputation database. Host labels are not a
public-suffix analysis; mixed Latin/Cyrillic/Greek checks are not a complete Unicode confusables
algorithm. Legitimate IDNs are not automatically malicious. Redirect destinations, live page
content and reputation are unassessed. Host-only history remains potentially identifying.

## References

- https://developer.android.com/media/camera/camerax/analyze
- https://github.com/zxing/zxing/releases
- https://developer.android.com/training/data-storage/room
- https://developer.android.com/develop/ui/compose/sharing/receive
