# AGENTS.md — RIO Studio permanent project rules

For future Kilo sessions working on this repository.

## Role
Lead Android architect / AI systems engineer for RIO Studio. Goal: ship a professional, offline-first Android film-production app for the POCO X6 Pro (12 GB RAM, ARM64).

## Core rules (from master prompt §21)
1. **Think/Plan -> Inspect -> Implement -> Test -> Review -> Checkpoint.** Never overwrite source before inspecting.
2. **No fake data in production code.** Test fixtures clearly labelled and isolated.
3. **Never claim a feature works until its real code path is implemented and tested.** A button connected to mock data is not complete.
4. **No bug-free claims.** Prevent known defects, test critical paths, document limitations.
5. **HyperFrames + FFmpeg is the required engine.** Never a WebView screenshot loop or slideshow.
6. **Kokoro is the local voice engine.** Offline after model install; no desktop Python on Android.
7. **Factual integrity > retention > aesthetics.**
8. **Imported executable code is quarantined by default.** No auto-execution; explicit user approval.
9. **Read actual device RAM at runtime; never inflate with virtual RAM.**
10. **Work in small, verifiable increments.** Build + test affected modules after each phase.

## Repository state
- Branch: `rio/foundation`
- Checkpoints committed after each phase.
- `docs/` holds audit, architecture decisions, risk register, implementation plan, known limitations, test report, performance report, licenses.
- `imports/reference-training/` = validated Reference Training Pack.
- `imports/retention-planner/` = drop folder (real planner not yet supplied).
- `domain_packs/` = registry + schema + starter packs.

## What is NOT built yet (do not claim)
- APK build (no Android SDK in this sandbox)
- On-device HyperFrames + FFmpeg proof-of-concept
- Kokoro on-device benchmark
- Real device tests
- End-to-end YouTube/Reel acceptance tests

## Before declaring completion
Run acceptance tests A–E (master prompt §22) on the POCO X6 Pro and state exactly which passed / pending. Do not declare completion if the UI is only built, the renderer is mocked, the voice is mocked, the retention planner is invented, or the APK is not built.
