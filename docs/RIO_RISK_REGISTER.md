# RIO Studio — Risk Register

**Date:** 2026-12-02
**Status:** Initial. Risks are reviewed at each phase gate.

| ID | Risk | Likelihood | Impact | Mitigation / owner | Gate |
|----|------|-----------|--------|-------------------|------|
| R-01 | No Android SDK/JDK/Gradle/NDK/ffmpeg in this sandbox; cannot build APK or run on-device tests here | High (this session) | High | Write complete, buildable source; document exact build requirements; verify Gradle build on a machine with Android tooling; produce APK there | Phase 0 / Release |
| R-02 | HyperFrames stack (Node + headless Chromium/Puppeteer + FFmpeg) may not run reliably on Android ARM64 within POCO RAM/thermal limits | High | High | Technical proof-of-concept required before committing to on-device rendering; if unproven, publish Architecture Decision Record + clean adapter boundary; do not fake HyperFrames | Phase 1 / Gate 1 |
| R-03 | Kokoro ONNX may not run acceptably on-device (model size, RAM, speed, ARM64 native build) | Medium | High | Benchmark model variants; prefer Kotlin/ONNX Runtime; model manager with first-run install; controlled fallback interface if unworkable | Phase 1 / Gate 4 |
| R-04 | Host is x86_64, target is ARM64; cannot validate native ABIs or thermal behaviour on real POCO X6 Pro | High | High | Document clearly; all device measurements deferred to target hardware; use emulator only for logic tests where available | Phase 6 |
| R-05 | Retention Planner source not yet supplied; cannot merge or validate real rules | High | Medium | Create import contract + pending state now; do not invent planner contents; merge only when real source arrives | Phase 2 / Gate 2 |
| R-06 | Reference Training Pack timing is approximate, audio not transcribed; risk of treating one example as universal law | Medium | High | Enforce merge rules (factual integrity > retention > aesthetics); mark pack as single example, not template; conditional rules with confidence | Phase 2 |
| R-07 | 12 GB RAM is generous but sustained thermal headroom is limited; concurrent TTS + render + indexing can overheat/throttle | Medium | High | Resource Manager with bounded concurrency, thermal monitoring, sequential render queue, adaptive quality | Phase 6 / Gate 6 |
| R-08 | Importing executable code/plugins is a security risk; arbitrary code must not auto-run | Medium | Critical | Quarantine by default, static scan, explicit user approval, permission diff, constrained plugin adapter, Android Keystore for secrets | Phase 6 |
| R-09 | Large model/domain packs could bloat APK or exhaust storage | Medium | High | Model manager + lazy load, separate managed directories, checksums, storage preflight, cache manager screen | Phase 6 |
| R-10 | Claiming quality percentages (80–92% coverage, 96% semantic accuracy) without measured validation set | Medium | Medium | Never invent scores; measure on representative validation set before claiming; document actual measured results | Phase 7 |
| R-11 | No existing code to preserve/regress against; building from scratch increases surface for defects | Medium | High | Small verifiable increments, unit+integration tests at each phase, checkpoint after each gate | All phases |

**Unverified items (cannot be completed in this sandbox):**
- APK build (debug/release)
- On-device HyperFrames proof-of-concept
- On-device Kokoro proof-of-concept
- POCO X6 Pro CPU/RAM/thermal/storage benchmarks
- Instrumented device tests
- Real Retention Planner merge (source not supplied)
