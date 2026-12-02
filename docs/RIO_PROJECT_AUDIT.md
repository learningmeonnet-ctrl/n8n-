# RIO Studio Project Audit

**Audited by:** Kilo (lead Android architect / AI systems engineer)
**Date:** 2026-12-02
**Branch:** `kilo/mossy-hash-8rg`
**Workspace root:** `/workspace/app`
**Target device:** POCO X6 Pro (12 GB physical RAM, 512 GB storage, MediaTek Dimensity ARM64)
**Sandbox environment:** Linux x86_64 cloud container (ephemeral; only `/artifacts` persists)

---

## 1. Existing project root and application identity

**No existing Android RIO project exists in this workspace.**

The workspace contains only:
- `.git/` — a clean git repository on branch `kilo/mossy-hash-8rg`, single commit `05acfa7 Create package.json`
- `package.json` — an unrelated Node.js project (`n8n-on-render`, v1.0.0). This is **not** part of RIO Studio and must not be repurposed.

**Proposed application ID:** `com.riostudio.app` (per master prompt §3: use this when no Android project exists). This decision must be documented and confirmed before any package name is baked into source.

**Android modules:** none. No `build.gradle`, `settings.gradle`, `AndroidManifest.xml`, or Kotlin sources exist.

---

## 2. SDK levels, Kotlin, Gradle, UI framework, dependency graph

Not applicable — no Android project exists. No compileSdk/targetSdk, Kotlin version, Gradle version, UI framework, or dependency graph can be audited because no files define them.

Per master prompt §3, choices must use current stable Android requirements at implementation time and must not copy outdated version numbers. This will be decided in the architecture phase once build tooling is available.

---

## 3. Existing planner / director / story / retention / domain / scene / asset / render / audio / export / QC modules

**None found.** No planner, director, story, retention, domain, scene-graph, asset, render, audio, export, or quality-control module exists in this workspace.

Consequences:
- No existing RIO planner or domain package to reuse/extend (master prompt §1.4).
- No existing Kokoro integration (`narrate_scene.py`, `kokoro-onnx`, `kokoro-v1.0.onnx`, `voices-v1.0.bin`) exists (master prompt §1.5).
- No existing HyperFrames/FFmpeg rendering work exists (master prompt §1.9).
- No Reference Training Pack files found in workspace: `rio_reference_video_blueprint.md`, `rio_reference_video_training.json`, `rio_director_training_schema.json`, `rio_reference_training_tasks.json` are **not present** (master prompt §1.7). They were supplied as attached conversation files and must be copied into `imports/reference-training/` and validated.
- No user Retention Planner source files found (master prompt §1.8). Must be created as a pending-import contract, not invented.

---

## 4. Functional / broken status

Everything is non-functional by absence. There is nothing to preserve, fix, or regress against. The first deliverable is scaffolding a real Android project from scratch.

---

## 5. Build tooling available in this sandbox (environment limitation)

| Tool | Available? | Version / notes |
|------|-----------|-----------------|
| Java / JDK | **No** | `java: command not found` |
| Gradle | **No** | `gradle: command not found` |
| Android SDK (`ANDROID_HOME`/`ANDROID_SDK_ROOT`) | **No** | unset, not installed |
| NDK / CMake | **No** | not found |
| `ffmpeg` / `ffprobe` | **No** | not found |
| Node.js | **Yes** | v24.22.1 |
| npm | **Yes** | 11.19.1 |
| Host architecture | x86_64 | NOT ARM64 (target is ARM64) |

**Implications (honest, non-negotiable):**
- I **cannot** compile, build, or sign a debug/release APK in this sandbox.
- I **cannot** run the HyperFrames-on-Android ARM64 proof-of-concept (master prompt §10).
- I **cannot** run the Kokoro-on-Android proof-of-concept on target hardware.
- I **cannot** run instrumented device tests on a POCO X6 Pro.
- I **cannot** measure real POCO X6 Pro CPU/RAM/thermal/storage numbers.

All Android source code, Gradle scripts, and documentation below are written to be **buildable on a machine with JDK 17+, Android SDK, NDK, and Gradle**, but build/output verification is deferred to such a machine. This is recorded in `docs/RIO_KNOWN_LIMITATIONS.md` and `docs/RIO_ARCHITECTURE_DECISIONS.md`.

---

## 6. Checkpoint / branch status

- Current branch: `kilo/mossy-hash-8rg` (clean, one unrelated commit).
- No RIO code exists to back up/branch yet. A recoverable checkpoint will be created once the Android project skeleton is scaffolded (Phase 0 → Phase 1).

---

## 7. Files to be created (audit outputs)

- `docs/RIO_PROJECT_AUDIT.md` (this file) — factual findings above.
- `docs/RIO_CURRENT_ARCHITECTURE.md` — to be written once the project skeleton exists; will describe the intended architecture.
- `docs/RIO_RISK_REGISTER.md` — to be written (build-tooling gap, HyperFrames-on-Android unproven, Kokoro-on-Android unproven, no target device access).
- `docs/RIO_IMPLEMENTATION_PLAN.md` — phased plan (master prompt §19).

---

## 8. Immediate next steps

1. Create `docs/RIO_CURRENT_ARCHITECTURE.md`, `docs/RIO_RISK_REGISTER.md`, `docs/RIO_IMPLEMENTATION_PLAN.md`.
2. Scaffold the Android Studio project (`com.riostudio.app`, Gradle Kotlin DSL, Jetpack Compose).
3. Create a git checkpoint.
4. Validate the supplied Reference Training Pack JSON against its schema using Node (the only runtime available).
5. Create the Retention Planner import contract (`imports/retention-planner/`) as pending.
6. Begin Phase 1 implementation (telemetry, data model, import foundation).
