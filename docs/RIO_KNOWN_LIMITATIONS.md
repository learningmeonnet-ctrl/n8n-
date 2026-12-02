# RIO Studio — Known Limitations

**Date:** 2026-12-02
**Status:** Honest, non-exhaustive. Reviewed at each phase gate.

## Build & verification environment (this session)
- No Android SDK, NDK, build-tools, platform, or ffmpeg available in the sandbox; sdkmanager could not fetch the repository manifest (direct dl.google.com access works). **No APK was compiled, built, or tested here.**
- No Kotlin compiler available; Kotlin source could not be compiled locally.
- JDK 21 + Gradle 8.11.1 installed; source is written to be built on a machine with the Android SDK.
- Host is x86_64; target device POCO X6 Pro is ARM64. Native ABIs and thermal behaviour could not be validated on target hardware.
- No physical POCO X6 Pro or emulator available. All device measurements (CPU/RAM/thermal/storage/battery) are deferred.

## HyperFrames + FFmpeg
- On-device HyperFrames stack (Node + headless Chromium/Puppeteer + FFmpeg on Android ARM64) **not proven**. The `RenderEngine` interface + `HyperFramesAdapter` exist as contracts returning `TODO()` until verified.
- FFmpeg binary not packaged; ABI + license audit pending.
- No real MP4 has been rendered or validated with ffprobe.

## Kokoro voice
- Kokoro ONNX on Android not benchmarked. `KokoroEngine` + `KokoroModelManager` exist as contracts returning defaults/`false` until a model is integrated and measured.
- No narration audio generated, played, or measured.

## Retention Planner
- The real Retention Planner source was **not supplied**. `imports/retention-planner/` is a drop folder with `README_IMPORT.md`. The adapter/validator exist but report a pending state until a real file is present.
- No merge with the Reference Training Pack has been executed against real planner rules.

## Reference Training Pack
- Supplied pack saved to `imports/reference-training/` and JSON validated (parses OK).
- Beat timing is approximate; audio not transcribed. Marked `not_transcribed` / `not_auditioned` per the pack itself. Treated as one example, not a universal template.

## Director pipeline
- `ExecutiveProducer` finite-state machine and department contracts are implemented at the contract level; concrete department implementations (Research, Story Architect, etc.) are placeholders returning typed stubs.
- No full storyboard plan has been generated end-to-end.

## Domain packs
- Starter packs only: general, scientific method, AI/computing, medicine (educational). Not the full 32-domain set from master prompt §8.

## UI
- Compose screens are scaffolds. Studio home is the most complete (includes real telemetry indicator). Other screens are honest skeletons noting which subsystem wires them in.

## Import system
- ImportManager pipeline, FileId, SafeExtractor, FormatAdapters, Room registry, sharesheet/SAF intake implemented.
- Text/JSON/image/zip adapters are basic; PDF/DOCX/OCR not bundled (reported as reference-only/unsupported).
- No actual file import was executed on a device.

## Quality / testing
- No unit, integration, or device tests were executed (no test runner/device available).
- No quality percentages (script coverage, semantic accuracy) measured or claimed.

## Claims not made
- No bug-free claim.
- No "80–92% coverage" or "96% semantic accuracy" claim (no validation set measured).
- No APK existence claim.
- No fully-on-device rendering claim.
- No Kokoro-on-device claim.
