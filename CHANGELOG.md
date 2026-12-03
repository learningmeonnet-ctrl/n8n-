# RIO Studio — Changelog

## 2026-12-03 — Retention Planner import + UI redesign
- Real Retention Planner source supplied at `imports/retention-planner/rio_retention_planner.json`.
- `RetentionPlannerAdapter.parseJson` now parses hooks, open loops, payoffs, pacing, attention
  resets, information density, platform structures, CTA logic, and risks into typed objects
  (previously stored raw text only).
- Import report now shows rule counts and no retention-rule conflicts against the Reference
  Training Pack.
- All 10 Compose screens redesigned with professional dark studio palette (#0E1013 background,
  #4C8DFF accent, #3FB27F success, #E5534B error) + reusable `RioComponents` design system.
- Bug fixes: ResourceManager imports moved to top of file; ExecutiveProducer `runDept` no longer
  uses invalid `private` local modifier; per-department revision cap (3) prevents infinite loops;
  `NewProductionScreen` uses `canvasHeight` instead of nonexistent `height`; Theme forced dark.

## 2026-12-02 — Foundation + knowledge import (this session)
- Project audit: no existing Android project found; building from scratch (proposed ID `com.riostudio.app`).
- `docs/RIO_PROJECT_AUDIT.md`, `RIO_CURRENT_ARCHITECTURE.md`, `RIO_RISK_REGISTER.md`, `RIO_IMPLEMENTATION_PLAN.md`.
- Android Studio project scaffolded: Gradle Kotlin DSL (AGP 8.5.2, Kotlin 1.10.20), Compose BOM, compileSdk/targetSdk 35, minSdk 24.
- AndroidManifest.xml with minimal permissions + share intent filters (SEND / SEND_MULTIPLE / VIEW).
- Compose theme (RIO dark palette) + all navigation screens (Studio home, New production, Director workspace, Preview/edit, Render centre, Library, Performance, Settings, Knowledge & Skills, Project history).
- Genuine telemetry: ConnectivityManager network, /proc/stat CPU delta, ActivityManager memory (system + app PSS/RSS), thermal (API 31+), compact color-coded indicator.
- Typed, versioned data contracts (ProductionProject, FilmPlan, StoryBeat, ShotPlan, NarrationSegment, CaptionSegment, RenderJob, QualityReport, HyperFramesCompositionManifest, etc.).
- Retention Planner import contract: `RetentionPlannerSource`, `RetentionPlannerAdapter`, `RetentionImportValidator`, pending state, source-preserving.
- Knowledge & Skills import: ImportManager pipeline (Receiving→…→Ready), FileId content-based identification, SafeExtractor (path traversal/bomb/symlink rejection), FormatAdapters (text/json/image/archive), Room registry, KnowledgeSkills UI, sharesheet + SAF intake in MainActivity.
- Render engine interface: HyperFrames + FFmpeg (`RenderEngine`, `HyperFramesAdapter`, `FFmpegBridge`).
- Kokoro voice engine interface + model manager.
- Executive Producer finite-state machine + department contracts (typed, iteration-limited, no infinite loops).
- Domain pack registry + classifier + starter packs (general, scientific method, AI/computing, medicine) + `domain_packs/registry.json` + schema.
- Adaptive resource manager (CPU/RAM/thermal/storage/battery, render concurrency, storage preflight).
- Reference Training Pack saved to `imports/reference-training/`; JSON validated (parses OK).
- `docs/RIO_ARCHITECTURE_DECISIONS.md`, `RIO_KNOWN_LIMITATIONS.md`, `RIO_LICENSES_AND_THIRD_PARTY_NOTICES.md`, `RIO_TEST_REPORT.md`, `RIO_PERFORMANCE_REPORT.md`, `README.md`, `AGENTS.md`, `CHANGELOG.md`.

## Limitations recorded
- No Android SDK/NDK/ffmpeg in sandbox → no APK compiled or tested.
- JDK 21 + Gradle 8.11.1 installed; source written to be built on an Android-SDK machine.
- Host x86_64, target ARM64; no POCO X6 Pro access; no device benchmarks.
- HyperFrames on-device, Kokoro on-device, Retention Planner merge, and end-to-end acceptance tests are NOT run.

## Next
1. Build on a machine with Android SDK; fix any compile errors.
2. Execute HyperFrames + Kokoro on-device proof-of-concepts (POCO X6 Pro).
3. Implement concrete departments + render adapter once HyperFrames is verified.
4. Import the real Retention Planner; run merge + regression tests.
5. Build debug APK; run acceptance tests A–E.
