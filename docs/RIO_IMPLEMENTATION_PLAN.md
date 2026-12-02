# RIO Studio — Implementation Plan

**Date:** 2026-12-02
**Target:** POCO X6 Pro (12 GB RAM, ARM64)
**Application ID:** `com.riostudio.app` (proposed; no existing project)
**Build environment note:** This sandbox lacks JDK/Android SDK/Gradle/NDK. Source is written to be built on a machine with Android tooling. APK verification is deferred.

---

## Phase 0 — Audit and Checkpoint (this session)

- [x] Inspect workspace: no Android project found (only unrelated `package.json`)
- [x] Write `docs/RIO_PROJECT_AUDIT.md`
- [x] Write `docs/RIO_CURRENT_ARCHITECTURE.md`
- [x] Write `docs/RIO_RISK_REGISTER.md`
- [ ] Write `docs/RIO_IMPLEMENTATION_PLAN.md` (this file)
- [ ] Validate Reference Training Pack JSON against schema (Node, only runtime available)
- [ ] Create Retention Planner import contract + pending state (`imports/retention-planner/`)
- [ ] Create git checkpoint of audit docs + contracts

**Gate 0:** User can inspect audit; Kilo explains what is being preserved (nothing yet — building from scratch) and why.

---

## Phase 1 — Project scaffolding + telemetry + data model

- [ ] Scaffold Android Studio project: `com.riostudio.app`, Gradle Kotlin DSL, JDK 17, Compose BOM, current compileSdk/targetSdk
- [ ] AndroidManifest.xml: minimal permissions (no contacts/SMS/mic/location/camera unless feature needs them), share intent filter for Knowledge & Skills import
- [ ] Navigation graph (Compose): Studio home, New production, Director workspace, Preview/edit, Render centre, Library, Performance, Settings, Knowledge & Skills, Project history
- [ ] Theme: RIO dark palette (#0E1013 / #15181D / #1C2027 / #E8EAED / #A3A9B3 / #4C8DFF / #3FB27F / #E5A93B / #E5534B)
- [ ] Compact network/CPU/RAM telemetry indicator (genuine telemetry via ConnectivityManager, ProcessStats/CPU delta, ActivityManager memory info)
- [ ] Expanded Performance diagnostics panel
- [ ] Typed, versioned data model contracts (Room entities + data classes)
- [ ] Project autosave + version snapshots + checkpoint serialization

**Gate 1:** Project compiles (on machine with Android SDK); telemetry reads real values; data model round-trips through Room.

---

## Phase 2 — Director knowledge foundation

- [ ] Copy supplied Reference Training Pack into `imports/reference-training/`
- [ ] JSON schema validator for `rio_director_training_schema.json`
- [ ] Normalize reference records into versioned director knowledge
- [ ] Reference reconstruction mode vs. generalized learning mode (distinct)
- [ ] Extend/normalize domain pack registry + schema (`domain_packs/registry.json`, `domain_packs/schema/`)
- [ ] Starter domain packs (science, physics, computing, engineering, medicine/health with verification, etc.)
- [ ] RetentionPlannerSource contract + RetentionPlannerAdapter + validator/migration routine
- [ ] Source manifest + version field + synthetic test fixtures (clearly labelled)
- [ ] Conflict log, source map, migration report, regression tests

**Gate 2:** Knowledge merge runs with traceability + conflict rules; both modes distinct.

---

## Phase 3 — RIO Director pipeline

- [ ] Executive Producer + finite-state production workflow
- [ ] 15 departments as typed contracts (Research, Truth & Evidence, Creative Intelligence, Story Architect, Script & Narration, Retention, Domain Intelligence, Semantic Visual Translator, Asset & Reference Resolver, World & Scene-Graph, Storyboard Director, Camera & Composition, Animation & Motion, Audio & Editorial, Quality/Continuity/Learning)
- [ ] Finite state machine with iteration limits, escalation, structured failure reasons (no infinite loops)
- [ ] Complete film plan produced before rendering (YouTube 10–15 min profile + Reel 60s profile)

**Gate 3:** Full storyboard plan generated + validated for each platform profile without rendering full film.

---

## Phase 4 — Kokoro voice integration

- [ ] Kokoro ONNX integration (offline after model install)
- [ ] Model manager: first-run install, progress, checksum, storage check, offline reuse, model size display
- [ ] Scene-level narration generation, pronunciation dictionary, speed/pause control
- [ ] Regenerate one scene's narration without full film
- [ ] Audio duration measurement, waveform inspection, caption timestamp alignment
- [ ] Audio cache keyed by text+voice+speed+model version; integrity checks
- [ ] Music/SFX with narration ducking + peak checks
- [ ] Regression test vs. prior Kokoro behavior (if any prior code existed — none here, so baseline)

**Gate 4:** Complete spoken test sequence generated, played, measured, exported correctly.

---

## Phase 5 — HyperFrames + FFmpeg production

- [ ] HyperFrames project adapter (real engine, not WebView screenshot loop)
- [ ] FFmpeg encode + audio mix, H.264/AAC MP4 defaults, documented bitrate
- [ ] Short test film: multiple moving scenes, camera moves, transitions, text, narration, sound
- [ ] Quality inspection + targeted repair
- [ ] Vertical Reel + landscape YouTube project
- [ ] Bounded scene/chunk rendering with checkpoints + disk-space preflight
- [ ] Frame-seekable/deterministic animations

**Gate 5:** Final MP4 confirmed from genuine HyperFrames + FFmpeg pipeline + passes media validation (ffprobe).

---

## Phase 6 — Android Studio UX + resource management

- [ ] Complete native Compose UI (all essential screens)
- [ ] Render queue with pause/resume/cancel/retry + foreground notification for long renders
- [ ] Storage preflight + cache manager
- [ ] Adaptive resource manager (CPU/RAM/thermal/storage/battery)
- [ ] Crash recovery + render resume from checkpoint
- [ ] Test on actual device (deferred — no device access in this sandbox)

**Gate 6:** No known blocking crashes/data-loss bugs in core workflow; resource usage measured + documented.

---

## Phase 7 — Release build

- [ ] Debug APK (build on machine with Android tooling; path + build log)
- [ ] Release APK only when signing config supplied
- [ ] `README.md`, `AGENTS.md`, `CHANGELOG.md`
- [ ] `docs/RIO_TEST_REPORT.md`, `docs/RIO_PERFORMANCE_REPORT.md`, `docs/RIO_LICENSES_AND_THIRD_PARTY_NOTICES.md`, `docs/RIO_KNOWN_LIMITATIONS.md`
- [ ] Verified debug APK when build succeeds

**Final acceptance:** Tests A–E (master prompt §22) — state exactly which passed / pending. Do not claim completion if UI only, renderer mocked, voice mocked, retention planner invented, or APK not built.
