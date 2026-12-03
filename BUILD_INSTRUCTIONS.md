# RIO Studio — Build & Deploy Instructions

**Target:** Single-file source package → installable APK for POCO X6 Pro (Android)
**Application ID:** `com.riostudio.app`
**Package location after build:** `app/build/outputs/apk/debug/app-debug.apk`

---

## Prerequisites (must be met before building)

| Requirement | Version | Notes |
|-------------|---------|-------|
| OS | Linux / macOS / Windows | Any 64-bit |
| JDK | 17 or 21 | `java -version` must report 17+ |
| Android SDK | compileSdk 35, platform android-35 | Install via `sdkmanager` |
| Android build-tools | 33.0.2 or later | `build-tools;33.0.2` |
| Gradle | 8.11.1 | Wrapper included (`gradlew`, `gradlew.bat`) |
| Disk space | ~5 GB | For SDK + Gradle cache + build output |
| Network | Required first build | To download AGP + Kotlin + androidx dependencies |

---

## Step 0 — Extract the package

```bash
# Create a working directory
mkdir rio-studio-build
cd rio-studio-build

# Extract the source package
unzip /path/to/RIO-Studio-source-final.zip
# or: tar -xzf RIO-Studio-source-final.tar.gz

cd RIO-Studio-source  # or the extracted root
ls -la
# You should see: build.gradle.kts, settings.gradle.kts, app/, gradle/, docs/, imports/, domain_packs/
```

---

## Step 1 — Install Android SDK components

Set the SDK location:

```bash
export ANDROID_HOME=/path/to/Android/Sdk
# or create local.properties in the project root:
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
```

Install required SDK packages:

```bash
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platforms;android-35"
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "build-tools;33.0.2"
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platform-tools"
```

Verify installation:

```bash
ls $ANDROID_HOME/platforms/android-35/android.jar
ls $ANDROID_HOME/build-tools/33.0.2/aapt2
```

---

## Step 2 — Build the debug APK

```bash
# From the project root (where build.gradle.kts and settings.gradle.kts live)
chmod +x gradlew

# First build: downloads AGP, Kotlin plugin, androidx libraries (requires network)
./gradlew :app:assembleDebug

# Subsequent builds: uses cached dependencies (works offline)
./gradlew :app:assembleDebug
```

Expected output:

```
BUILD SUCCESSFUL in Xm Xs
```

The APK is created at:

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Step 3 — Build the release APK (optional, for distribution)

The `release` build type is configured with `isMinifyEnabled = false` and ProGuard rules. No signing credentials are included in this package.

```bash
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

**To sign:** Use `apksigner` (in `$ANDROID_HOME/build-tools/33.0.2/`) with your own keystore. Do not invent signing credentials.

---

## Step 4 — Install on device (POCO X6 Pro or any Android device)

```bash
# Enable USB debugging on the device, then:
$ANDROID_HOME/platform-tools/adb install app/build/outputs/apk/debug/app-debug.apk

# Launch the app:
$ANDROID_HOME/platform-tools/adb shell am start -n com.riostudio.app/.presentation.MainActivity
```

---

## Step 5 — Verify the APK

```bash
# Check package ID and version
$ANDROID_HOME/build-tools/33.0.2/aapt dump badging app/build/outputs/apk/debug/app-debug.apk | grep -E 'package:|versionCode|versionName'

# Verify it's a valid APK
$ANDROID_HOME/build-tools/33.0.2/zipalign -c -v 4 app/build/outputs/apk/debug/app-debug.apk
```

Expected: `package: name='com.riostudio.app' versionCode='1' versionName='1.0.0'`

---

## What is in this package

```
├── build.gradle.kts              # Root build script (AGP 8.5.2, Kotlin 1.10.20)
├── settings.gradle.kts           # Repositories + project include
├── gradle/libs.versions.toml     # Dependency + plugin versions
├── gradle/wrapper/               # Gradle 8.11.1 wrapper
├── app/build.gradle.kts          # App module (Compose, minSdk 24, targetSdk 35)
├── app/proguard-rules.pro        # ProGuard rules
├── app/src/main/AndroidManifest.xml  # Permissions, share/SAF intent filters, FileProvider
├── app/src/main/java/com/riostudio/app/  # All Kotlin source (~30 files)
│   ├── app/RioApplication.kt
│   ├── director/ExecutiveProducer.kt   # FSM + department contracts
│   ├── domain/DomainPackRegistry.kt    # Domain packs + classifier
│   ├── domain/DomainClassifier.kt
│   ├── knowledge/imports/              # Import pipeline (ImportManager, FileId, SafeExtractor, etc.)
│   ├── knowledge/retention/            # Retention Planner adapter + validator + source
│   ├── model/DataContracts.kt          # Typed versioned data contracts
│   ├── render/RenderEngine.kt          # HyperFrames + FFmpeg interface
│   ├── resource/ResourceManager.kt     # Adaptive resource management
│   ├── telemetry/TelemetryManager.kt   # Genuine CPU/RAM/network/thermal
│   ├── telemetry/CompactTelemetryIndicator.kt
│   ├── voice/KokoroEngine.kt           # Kokoro voice interface
│   ├── presentation/MainActivity.kt    # Share/SAF intake
│   ├── presentation/navigation/RioNavGraph.kt
│   ├── ui/screen/*.kt                  # 10 Compose screens (redesigned dark theme)
│   ├── ui/theme/Theme.kt               # RIO dark palette
│   ├── ui/theme/RioComponents.kt       # Reusable design system components
│   └── ...
├── app/src/main/res/           # Resources, themes, mipmaps, colors, strings
├── domain_packs/               # Registry + schema + starter packs (general, science, AI, medicine)
├── imports/                    # Reference Training Pack + Retention Planner source
│   ├── reference-training/     # Validated reference pack
│   └── retention-planner/      # rio_retention_planner.json (imported)
├── docs/                       # Architecture, risks, limitations, test report, performance
├── files/BUILD_STATUS.md       # APK build status + blocker notes
├── DELIVERY_REPORT.md          # Full delivery summary
└── README.md                   # Project overview
```

---

## What is NOT yet implemented (interface contracts only)

These components exist as contracts but return `TODO()` / defaults / stubs until verified on-device:

| Component | File | Status |
|-----------|------|--------|
| HyperFrames rendering | `app/.../render/HyperFramesAdapter.kt` | `TODO()` — needs Node + headless Chromium + FFmpeg on ARM64 |
| FFmpeg encoding | `app/.../render/FFmpegBridge.kt` | Returns `false`/null — needs FFmpeg binary packaged |
| Kokoro voice | `app/.../voice/KokoroEngine.kt` | Returns defaults — needs ONNX Runtime + model |
| Department implementations | `app/.../director/ExecutiveProducer.kt` | Stubs return typed empty results |
| Concrete departments (Research, Creative, Storyboard, etc.) | — | Not implemented behind department contracts |

---

## Bugs fixed in this package

| # | File | Fix |
|---|------|-----|
| 1 | `app/.../resource/ResourceManager.kt` | Import statements moved from bottom to top of file |
| 2 | `app/.../director/ExecutiveProducer.kt` | `private` local function `runDept` → `runDeptInOut` (invalid Kotlin fixed) |
| 3 | `app/.../director/ExecutiveProducer.kt` | Per-department revision cap (3) prevents infinite `needs_revision` loop |
| 4 | `app/.../ui/screen/NewProductionScreen.kt` | `selectedPlatform.height` → `selectedPlatform.canvasHeight` |
| 5 | `app/.../ui/theme/Theme.kt` | Forced dark theme; removed unused `dynamicLightColorScheme` import |

---

## Troubleshooting

**Error: "Plugin [id: 'com.android.application'] was not found"**
- Cause: Gradle cannot download AGP from Maven Central/Google Maven.
- Fix: Ensure network access to `repo.maven.apache.org` and `dl.google.com/android/maven2/`. Or use a Gradle mirror / offline cache.

**Error: "SDK location not found"**
- Cause: `local.properties` missing or `ANDROID_HOME` not set.
- Fix: Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`.

**Error: "compileSdk version 35 not installed"**
- Fix: Run `sdkmanager "platforms;android-35"`.

**Build works but APK not found**
- Fix: Check `app/build/outputs/apk/debug/`. Run `./gradlew :app:assembleDebug` again if the output directory is missing.

---

## After building

1. Copy the APK to `files/RIO-Studio.apk` (create `files/` directory if needed).
2. Install on POCO X6 Pro via `adb install`.
3. Test all buttons: Produce Film, Start Render, Pause, Resume, Cancel, Approve/Reject imports, etc.
4. Verify exported videos exist, have correct dimensions (1920×1080 YouTube / 1080×1920 Reel), contain audio, and play successfully.
