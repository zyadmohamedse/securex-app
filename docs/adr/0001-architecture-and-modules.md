# ADR-0001: Feature-oriented modular Clean Architecture

21 October 2026: [ADR-0013](0013-app-lock-capability-proposal.md) adds feature:applock with explicit feature-only edges, a private foreground lock activity and an Android-bound service as a scoped exception to the original single-activity shell. Normal navigation still belongs to MainActivity.

- **Status:** Accepted, 2026-10-02
- **Decides:** Phase 0 D-10 and D-11 in concrete Gradle modules; ROADMAP decision D4.

## Context
SecureX needs:
- independent features (URL, SMS, Wi-Fi, permissions, health)
- a domain that can be explained and tested without a phone
- ML models that can be replaced without touching the UI

The Phase 1 prompt suggested `core/common, model, ui, designsystem, data, security`. Phase 0 suggested a `:domain` module.

## Decision
- **Layers:** presentation (`feature:*`) → domain (`core:domain`, `core:model`) ← adapters (`core:ml`, later `core:data`).
- **Pure Kotlin domain:** `core:model` and `core:domain` are pure Kotlin JVM modules, so Android imports cannot compile there.
- **Separate ML module:** `core:ml` holds every detector implementation. It is the only module that may ever depend on an ML runtime.
- **Features are presentation only.** Each one depends on `core:model`, `core:domain`, `core:ui` and `core:designsystem` through the `securex.android.feature` convention plugin. Features never depend on each other or on `core:ml`.
- **Navigation:** the app module wires features together with callbacks (`SecureXNavHost`).
- **Deferred modules:** `core:common`, `core:data`, `core:security` and `core:testing` are created only when they first have real content.
- **Build setup:** a version catalog plus convention plugins in `build-logic/`.

## Alternatives considered
- **Single module with packages.** Simpler, but nothing enforces the boundaries, so AI-generated code can quietly break them.
- **Use cases inside each feature module.** SMS must reuse URL analysis (S-06) without features depending on each other (D-11), so shared use cases belong in `core:domain`.
- **A module per layer per feature.** Over-engineered for this team size.

## Consequences
- The compiler enforces the dependency rule: importing `core:ml` in a feature fails the build.
- 15 modules, but each build file is about 5 lines thanks to convention plugins.
- Keeping `core:model` and `core:domain` free of Android leaves a path to Kotlin Multiplatform (a possible iOS app).

## Security / privacy impact
UI code cannot reach ML or data adapters directly, which limits where sensitive input can flow.
