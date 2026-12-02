# RIO Studio — Test Report

**Date:** 2026-12-02
**Status:** No tests executed in this session (no Android SDK, Kotlin compiler, device, or emulator available in the sandbox). All test entries below are planned, not run.

> Rule applied (master prompt §17): no test is marked PASS unless the command ran and the result was observed. Therefore nothing here is marked PASS.

## Unit tests (planned)
- Reference pack parsing & schema validation
- Domain pack loading / classification
- FileId content-based identification
- SafeExtractor path-traversal / decompression-bomb rejection
- Timing calculations & frame ranges
- Narration/caption mapping
- Telemetry CPU delta & memory calculations
- Render job state transitions & checkpoint serialization
- Registry entry activation states

## Integration tests (planned)
- Kokoro sample narration (offline)
- Android audio playback/export
- Real HyperFrames composition + FFmpeg MP4 output
- Scene-level repair/re-render
- Project persistence & resume
- Reference training pack import
- Retention planner import (when real source supplied)
- Multi-domain project resolution
- Export to YouTube profile and Reel profile

## Instrumentation / device tests (planned)
- Cold app start
- Project creation & autosave
- Model install/import & checksum validation
- Render interruption & resume
- Low-storage & low-memory behavior
- Thermal throttling behavior
- Background/foreground transitions
- Screen rotation/configuration changes
- **Actual POCO X6 Pro performance benchmark** (device not available)

## Regression tests (planned)
- Kokoro audio behavior baseline
- Planner/domain engine behavior
- Project files & existing exports

## Static / build checks (planned)
- Gradle build & dependency resolution
- Kotlin compilation & lint
- Manifest/permission review
- Dependency/license audit
- ProGuard/R8 rules & native library packaging
- ABI validation
- App size & model asset management
- Crash & ANR checks

## Acceptance tests (master prompt §22) — status
| Test | Status |
|------|--------|
| A — YouTube 10–15 min film | NOT RUN |
| B — Instagram Reel 60s | NOT RUN |
| C — Resource & recovery | NOT RUN |
| D — Reference learning | NOT RUN |
| E — Domain understanding | NOT RUN |

## Verification actually performed
- The four Reference Training Pack JSON files parse correctly (Node).
- JDK 21 and Gradle 8.11.1 installed in sandbox.
- Android SDK command-line tools downloaded; sdkmanager could not fetch the repository manifest (no platform/build-tools installed).
