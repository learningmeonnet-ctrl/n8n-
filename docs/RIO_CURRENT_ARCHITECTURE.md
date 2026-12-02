# RIO Studio — Current Architecture (Intended)

**Status:** Intended / to be implemented. No existing Android project was found (see `docs/RIO_PROJECT_AUDIT.md`).
**Proposed application ID:** `com.riostudio.app`
**Target device:** POCO X6 Pro (12 GB physical RAM, ARM64, MediaTek Dimensity)

---

## 1. High-level architecture

RIO Studio is a single-module Android application (Kotlin + Jetpack Compose) organized into clear layers with typed contracts between them. The app is offline-first: core production works after models/assets are installed; network is optional for research/downloads.

### Layers

| Layer | Responsibility | Key packages (proposed) |
|-------|---------------|-------------------------|
| UI | Jetpack Compose screens, navigation, compact telemetry indicator | `ui.*` |
| Presentation / ViewModel | UI state, user intent → department commands, navigation | `presentation.*` |
| Director / Orchestration | Executive Producer, finite-state production pipeline, 15 departments | `director.*` |
| Domain knowledge | Domain pack registry, taxonomy, semantic visual translator, classifier | `domain.*` |
| Reference & retention | Reference training pack importer, Retention Planner adapter, unified knowledge merge | `knowledge.*` |
| Knowledge & skills import | Sharesheet/SAF intake, format adapters, safe extraction, skill/plugin registry | `knowledge.import.*` |
| Voice (Kokoro) | Offline TTS via ONNX Runtime, model manager, pronunciation dictionary, audio cache | `voice.*` |
| Rendering (HyperFrames + FFmpeg) | Composition manifest → FFmpeg encode, checkpoints, progress, repair | `render.*` |
| Quality & QC | Automated film inspection, targeted repair, quality report/scorecard | `quality.*` |
| Resource manager | CPU/RAM/thermal/storage/battery telemetry, adaptive scheduling | `resource.*` |
| Storage / persistence | Project autosave, version snapshots, checkpoints, Room database, atomic writes | `storage.*` |
| Telemetry / diagnostics | Network, CPU, RAM, storage, thermal diagnostics | `telemetry.*` |

### Navigation (Compose)

- Studio / Produce (home)
- New production (brief input)
- Director workspace (storyboard, beats, scene graph)
- Preview / edit workspace (shot, audio, caption, transition inspection)
- Render centre (progress, pause/resume/cancel)
- Library (domain packs, assets, voices, reference lessons)
- Performance (expanded diagnostics behind the compact indicator)
- Settings / Performance
- Knowledge & Skills hub (import system)
- Project history (snapshots, restore, duplicate, export history)

---

## 2. Production pipeline (finite-state, persisted)

Stage 1 Input Understanding → Stage 2 Research/Fact Model → Stage 3 Creative Intelligence → Stage 4 Unified Director + Retention Plan → Stage 5 Semantic Visual Plan → Stage 6 Asset & Scene Graph → Stage 7 Storyboard & Shot Plan → Stage 8 Narration & Audio → Stage 9 HyperFrames Composition → Stage 10 FFmpeg Render/Encode → Stage 11 Automated Film Inspection → Stage 12 Targeted Repair → Stage 13 Final Delivery → Stage 14 Learning Review.

Each stage writes a typed, versioned manifest to app-private storage and checkpoints so a render survives process death and resumes safely.

---

## 3. Data model (typed, versioned contracts)

`ProductionProject`, `UserBrief`, `PlatformProfile`, `ResearchSource`, `VerifiedFact`, `CreativeBrief`, `DirectorKnowledgeRecord`, `RetentionRule`, `DomainPack`, `DomainEntity`, `FilmPlan`, `StoryBeat`, `ScenePlan`, `ShotPlan`, `AssetReference`, `SceneGraph`, `MotionEvent`, `CameraPlan`, `NarrationSegment`, `CaptionSegment`, `AudioEvent`, `HyperFramesCompositionManifest`, `RenderJob`, `RenderCheckpoint`, `QualityCheck`, `QualityReport`, `RepairTask`, `LearningCandidate`, `ValidatedLearningRule`.

Every ID is stable within a project; every source record carries provenance; schemas are versioned with migration tests.

---

## 4. Telemetry (genuine, not hard-coded)

Compact always-visible indicator: network (connected/offline/reconnecting, metered), CPU (app % vs device %, delta-based over elapsed time), RAM (app PSS/RSS + system available, colour-coded normal/constrained/critical). Expanded diagnostics panel: storage remaining, app cache, render queue, model footprint, thermal state, network state. Sampling at modest intervals, paused when UI invisible. Thermal and low-memory callbacks adapt render concurrency.

---

## 5. Rendering architecture decision (pending verification)

HyperFrames + FFmpeg is the required engine. Whether the full stack (Node, headless Chromium/Puppeteer, FFmpeg) runs reliably on Android ARM64 within POCO resource limits is **unproven** and cannot be tested in this sandbox (no Android SDK/NDK, x86_64 host). The architecture will include a clean `RenderEngine` interface with a local HyperFrames adapter and a documented fallback boundary if on-device rendering is not viable. A WebView screenshot loop is explicitly NOT an acceptable substitute for HyperFrames.

---

## 6. Voice architecture (pending verification)

Kokoro ONNX is the required local voice engine. A Kotlin/ONNX Runtime execution path is preferred over a desktop Python interpreter. Model assets are installed via a model manager (checksum validation, storage check, offline reuse), not embedded blindly in the base APK.

---

## 7. Resource management (POCO X6 Pro)

Bounded worker pools, adaptive quality tiers (Draft/Balanced/High), sequential render queue by default, pause/cooldown on thermal events, storage preflight, low-memory graceful handling. No claim of more physical RAM than the device actually reports.
