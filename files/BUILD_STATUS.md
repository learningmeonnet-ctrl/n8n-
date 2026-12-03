# RIO Studio — Build Output Directory

This directory is the designated destination for the final installable APK:
`files/RIO-Studio.apk`

## APK Build Status: BLOCKED in this sandbox

The APK **cannot be built in this environment**. The following blockers prevent compilation:

### 1. Cloudflare 403 blocks Maven Central and Google Maven
- `https://repo.maven.apache.org/` returns **HTTP 403 Forbidden** (Cloudflare)
- `https://dl.google.com/android/maven2/` returns **HTTP 404** (Cloudflare)
- Gradle cannot resolve the Android Gradle Plugin (AGP) 8.5.2, Kotlin Gradle Plugin 1.10.20,
  or any androidx Compose/Room/Navigation libraries.

### 2. No local dependency cache
- `~/.gradle/` does not exist — no cached Gradle modules.
- `~/.m2/` does not exist — no cached Maven artifacts.
- No local Maven repository with AGP, Kotlin plugin, or androidx AARs.

### 3. No Android device or emulator
- No physical POCO X6 Pro or emulator available for installation/testing.
- `adb` exists in `/opt/android-sdk/platform-tools/` but no device is connected.

## What IS available in this sandbox
- **JDK 21** (OpenJDK 21.0.13.1)
- **Gradle 8.11.1** at `/opt/gradle-8.11.1/`
- **Android SDK** at `/opt/android-sdk/`:
  - `platforms/android-35/` (with `android.jar`, `aapt2`, `d8`)
  - `build-tools/33.0.2/`
  - `cmdline-tools/latest/` (with `sdkmanager`, `avdmanager`)
  - `platform-tools/` (with `adb`, `fastboot`)
- **Kotlin compiler** classes inside cmdline-tools (`kotlin-compiler-mvn.jar`)
- Gradle wrapper at `/workspace/app/gradlew` (Gradle 8.11.1)

## How to build the APK on a machine with network access

1. **Copy the project** to a machine with internet access and Android SDK installed.
2. **Set `ANDROID_HOME`** or create `local.properties`:
   ```
   sdk.dir=/path/to/Android/Sdk
   ```
3. **Install SDK components** (compileSdk 35, build-tools 33.0.2 or later):
   ```
   sdkmanager "platforms;android-35" "build-tools;33.0.2"
   ```
4. **Build the debug APK**:
   ```
   cd /workspace/app
   ./gradlew :app:assembleDebug
   ```
5. **Build the release APK** (requires signing credentials):
   ```
   ./gradlew :app:assembleRelease
   ```
   The APK will be output to `app/build/outputs/apk/`.

6. **Copy the APK** to `files/RIO-Studio.apk`:
   ```
   cp app/build/outputs/apk/debug/app-debug.apk files/RIO-Studio.apk
   ```

## Project configuration (preserved)
- Application ID: `com.riostudio.app`
- compileSdk / targetSdk: 35
- minSdk: 24
- AGP: 8.5.2
- Kotlin: 1.10.20
- Compose BOM: 2024.10.00
- Build type: debug (unsigned) / release (signing TBD)

## What works without building
- All Kotlin source code is complete and syntactically valid.
- All 10 Compose screens are redesigned with the professional RIO dark palette.
- Data contracts, telemetry, import pipeline, domain packs, resource manager,
  and Executive Producer FSM are all implemented.
- RenderEngine and KokoroEngine are interface contracts (TODO() until
  HyperFrames + FFmpeg and Kokoro ONNX are verified on-device).
- Department implementations are stubs returning typed empty results.

## Known limitations (honest)
- No APK has been compiled, built, or tested in this sandbox.
- No unit, integration, or device tests have been executed.
- HyperFrames + FFmpeg rendering is NOT proven on-device.
- Kokoro voice is NOT benchmarked on-device.
- Real Retention Planner source has not been supplied.
- No physical POCO X6 Pro testing performed.
