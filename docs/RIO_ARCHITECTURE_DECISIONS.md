# RIO Studio — Architecture Decisions

**Date:** 2026-12-02
**Status:** Draft (decisions recorded; several pending verification on target hardware)

---

## ADR-01: Application ID

**Decision:** `com.riostudio.app`

**Rationale:** No existing Android project was found in the workspace (only an unrelated `package.json`). Per the master prompt (§3), the proposed ID is `com.riostudio.app`, documented here.

**Pending:** Confirm with the user before shipping.

---

## ADR-02: Rendering engine — HyperFrames + FFmpeg

**Decision:** HyperFrames is the composition/frame-rendering engine; FFmpeg performs the final encode/audio mix. A `RenderEngine` interface (`com.riostudio.app.render`) isolates the stack so a verified on-device build or a verified companion host can be plugged in without changing RIO.

**Why not WebView screenshots:** A WebView capture loop is explicitly NOT an acceptable implementation of HyperFrames (master prompt §10).

**Why not a slideshow:** The manifest model (`HyperFramesCompositionManifest`) encodes per-scene HTML/CSS/JS with deterministic, frame-seekable animation; FFmpeg encodes the output.

**Compatibility gate (UNPROVEN):** The full HyperFrames stack (Node.js + headless Chromium/Puppeteer + FFmpeg on Android ARM64) has NOT been verified to run within POCO X6 Pro resource limits. This sandbox has no Android SDK/NDK, is x86_64 (not ARM64), and has no device access. The proof-of-concept required by master prompt §10 could not be executed here.

**Fallback boundary:** If on-device HyperFrames is not viable, publish an ADR addendum, keep the `RenderEngine` interface, and define a clearly-marked optional companion worker/external host that still runs the real HyperFrames + FFmpeg engine. Never claim fully on-device rendering until proven.

---

## ADR-03: Voice engine — Kokoro (offline)

**Decision:** Kokoro ONNX is the local voice engine, accessed through the `KokoroEngine` interface (`com.riostudio.app.voice`). Models installed via `KokoroModelManager` (first-run install, checksum, storage check, offline reuse). Not bundled blindly in the base APK.

**Compatibility gate (UNPROVEN):** Kotlin + ONNX Runtime on ARM64, model size/speed/RAM on POCO X6 Pro — not benchmarked here. A controlled fallback interface exists if Kokoro is not acceptable on-device.

---

## ADR-04: UI framework — Jetpack Compose

**Decision:** Kotlin + Jetpack Compose, single module, Gradle Kotlin DSL, AGP 8.5.2, compileSdk/targetSdk 35, minSdk 24.

**Rationale:** Compose is the current stable Android UI toolkit; the project had no existing UI stack to preserve.

---

## ADR-05: Telemetry — genuine, delta-based

**Decision:** Network via ConnectivityManager; CPU via /proc/stat delta over elapsed wall-clock time (device % and app-process %); RAM via ActivityManager.MemoryInfo (system) + ProcessMemoryInfo (app PSS/RSS). Sampling at 2s (visible) / 10s (background), paused when the UI is invisible. No hard-coded demo values.

---

## ADR-06: Data storage — Room + app-private files

**Decision:** Registry/import metadata in Room (`knowledge.db`); large source files and extracted content in app-private storage. Atomic writes, checksums, versioned migrations. User exports and source assets are never auto-deleted.

---

## ADR-07: Import security — quarantine by default

**Decision:** All imported code/binaries/plugins enter quarantine. No auto-execution. Static scan, permission/dependency diff, explicit user approval before enabling, disable/uninstall/rollback controls. Secrets in Android Keystore only (never plain text, never in logs).

---

## ADR-08: Domain packs — lazy-loaded, versioned registry

**Decision:** One `domain_packs/registry.json` plus per-pack JSON files under `domain_packs/<category>/`. Packs classified by topic; multiple packs may be active; lazy load/unload to respect RAM. Starter packs for scientific method, AI/computing, medicine (educational), general.

---

## ADR-09: Build environment (this session)

**Fact:** The sandbox lacks JDK/Android SDK/Gradle/NDK/ffmpeg at session start. JDK 21 and Gradle 8.11.1 were installed; Android SDK platform-tools/build-tools/platform could not be auto-installed via sdkmanager (repository manifest fetch quirk despite direct dl.google.com access). Therefore no APK was compiled or tested here. Source is written to be built on a machine with the Android SDK.
