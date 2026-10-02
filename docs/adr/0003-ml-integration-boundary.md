# ADR-0003: ML integration boundary (detector ports)

- **Status:** Accepted, 2026-10-02
- **Decides:** Phase 0 D-15 and §21; Phase 0.5 U-05, M-13, C-15.

## Context
The URL and SMS models are developed in parallel (`SecureX-ML/`) and are not ready yet. The app must work now and accept the real models later without UI changes.

## Decision
1. **Ports.** The domain defines the detector interfaces in `core:domain/detector/`:
   - `UrlThreatDetector.analyze(url): ThreatSignal`
   - `SmsThreatDetector.analyze(message): ThreatSignal`
2. **Evidence, not verdicts.** A detector returns a `ThreatSignal`: its verdict opinion, a qualitative `Confidence`, `Evidence` codes and `EngineInfo`. `RiskVerdictPolicy` (domain) turns the signal into the user-facing `RiskVerdict`.
3. **Implementations live only in `core:ml`.**
   - Today: `FakeUrlThreatDetector` and `FakeSmsThreatDetector`. They are labeled `EngineKind.DEVELOPMENT_STUB` and return `UNCERTAIN` by default.
   - Later: `LiteRtUrlThreatDetector` (preprocessor + `.tflite` asset + output mapping).
4. **One swap point.** Hilt binds interface → implementation in `core:ml/di/DetectorModule.kt`. Swapping the fake for the real model changes one line.
5. **Nothing ML-specific leaves `core:ml`.** No probabilities, tensors, tokenizers or model file names. Only versions as opaque labels.

## Integration checklist (when a model package arrives — see ROADMAP §5)
- [ ] Copy `model.tflite` and its tokenizer/vocab files into `core/ml/src/main/assets/<model>/`.
- [ ] Implement a Kotlin preprocessor that exactly matches `preprocessing_spec.md`.
- [ ] Add a parity test using `golden_vectors.json`.
- [ ] Map scores to `Verdict`/`Confidence` using `thresholds.json`, and pass rule-based evidence alongside.
- [ ] Run inference on `Dispatchers.Default`, load the model once (`@Singleton`), and keep the URL/message out of logs.
- [ ] Benchmark latency and memory on a mid-range phone.
- [ ] Change the `@Binds` line, update the model card, and bump `RiskVerdictPolicy.POLICY_VERSION` if the policy changed.

## Consequences
- The UI, ViewModels and use cases are unaffected by the runtime choice (LiteRT vs ONNX). This is Phase 0's "swap test".
- Fake results are always labeled in the UI ("Development result — no real analysis"), so a demo can never be mistaken for real detection.
