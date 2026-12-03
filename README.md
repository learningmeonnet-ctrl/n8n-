# RIO Studio

Autonomous AI film-production studio for Android. Built for the POCO X6 Pro (12 GB RAM, ARM64) but written as a generic Android app. Offline-first: core production works after models/assets are installed; network is optional for research/downloads.

**Target device:** POCO X6 Pro
**Application ID:** `com.riostudio.app` (proposed)

## What this repository contains
- Complete Android Studio project source (Kotlin, Jetpack Compose, Gradle Kotlin DSL)
- Director orchestration pipeline (Executive Producer finite-state machine + 15 department contracts)
- Knowledge & Skills import system (Sharesheet + Storage Access Framework, content-based file ID, safe archive extraction, Room registry, skill manifest, plugin quarantine)
- Reference Training Pack (validated) at `imports/reference-training/`
- Retention Planner import contract + real source at `imports/retention-planner/rio_retention_planner.json`
- Versioned domain pack registry + starter packs at `domain_packs/`
- Genuine network/CPU/RAM telemetry indicator
- HyperFrames + FFmpeg render engine interface + adapter contract
- Kokoro voice engine interface + model manager contract
- Resource manager (CPU/RAM/thermal/storage/battery adaptive)

## Build requirements (NOT met in this sandbox)
This sandbox lacks the Android SDK, NDK, build-tools, platform, and ffmpeg. Build on a machine with:
- JDK 17 or 21
- Android SDK (compileSdk/targetSdk 35, build-tools 34.0.0, platform android-35)
- Android NDK (if native code is added)
- Gradle 8.11.1 (wrapper included)

```bash
# From the repo root
export ANDROID_HOME=/path/to/Android/Sdk
./gradlew :app:assembleDebug
```

The debug APK (when built) appears at `app/build/outputs/apk/debug/app-debug.apk`.

## What is NOT yet verified
- APK compile/build (no Android SDK in this session)
- On-device HyperFrames + FFmpeg (compatibility gate open — see `docs/RIO_ARCHITECTURE_DECISIONS.md`)
- Kokoro on-device (compatibility gate open)
- Real POCO X6 Pro benchmarks (no device access)
- End-to-end film production (YouTube / Reel acceptance tests)

See `docs/RIO_KNOWN_LIMITATIONS.md` for the full honest list.

## Project structure
```
app/                    Android module
  src/main/
    AndroidManifest.xml
    java/com/riostudio/app/
      app/              RioApplication
      director/         Executive Producer + departments
      domain/           Domain pack registry + classifier
      knowledge/
        imports/        Import pipeline, FileId, SafeExtractor, FormatAdapters, Room registry
        retention/      Retention Planner contract + adapter + validator
      model/            Typed, versioned data contracts
      render/           HyperFrames + FFmpeg engine interface
      resource/         Adaptive resource manager
      telemetry/        Genuine network/CPU/RAM indicator
      ui/               Compose theme + screens
      voice/            Kokoro engine + model manager
    res/
domain_packs/           Versioned domain pack registry + packs + schema
imports/
  reference-training/   Supplied RIO Reference Training Pack (validated)
  retention-planner/    Drop folder for the user's Retention Planner
docs/                   Audit, architecture, risks, plan, test/performance/licenses/limitations reports
```

## Product principles (summary)
- Director + 15 departments, not a template maker.
- Planning and rendering are separate stages; a complete blueprint precedes rendering.
- One primary action: Produce Film.
- Factual integrity > retention > aesthetics.
- Genuine telemetry; no hard-coded demo values.
- HyperFrames + FFmpeg is the real engine (never a WebView screenshot loop or slideshow).
- Kokoro offline voice after model install.
- Quarantine-by-default for imported executable code.
- Offline-first after models/assets installed.

## License
To be determined before release. Third-party notices in `docs/RIO_LICENSES_AND_THIRD_PARTY_NOTICES.md`.
