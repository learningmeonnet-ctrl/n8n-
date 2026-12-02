# RIO Studio — Licenses & Third-Party Notices

**Date:** 2026-12-02

## RIO Studio application code
Original RIO Studio source: written for this project. No license applied yet; determine before release.

## Android / Jetpack libraries (via Gradle)
- Android Gradle Plugin 8.5.2 — Google
- Kotlin Gradle Plugin 1.10.20 — JetBrains (Apache 2.0)
- Jetpack Compose BOM 2024.10.00 — Google (Apache 2.0)
- androidx.navigation, lifecycle, room, work, core-ktx — Google (Apache 2.0)
- kotlinx-coroutines — JetBrains (Apache 2.0)

**Note:** Exact dependency licenses must be re-audited at build time via `./gradlew dependencies` and a license plugin, because this sandbox could not resolve Android artifacts.

## HyperFrames
- Repository: https://github.com/heygen-com/hyperframes
- Documented license: Apache-2.0 (must be verified at the exact commit/tag integrated).
- Dependencies: Node.js, FFmpeg, Chrome/Chromium, Puppeteer — each carries its own license; audit before bundling.
- Not yet integrated into a build.

## Kokoro ONNX
- Repository: https://github.com/thewh1teagle/kokoro-onnx
- Model weights and voice packs carry separate licenses; a repository license does not automatically cover model files. Audit model provenance, quantization, ABI, and license before bundling.
- Android reference: https://github.com/ffmpegkit-maintained/kokoro-android (candidate, not auto-trusted).

## FFmpeg
- FFmpeg is licensed under the GNU LGPL/GPL depending on configuration. Codecs (H.264, AAC) may involve patent royalties in some jurisdictions. Confirm the build configuration and obligations before shipping.

## Reference Training Pack
- Supplied by the user. Treated as reference material; not re-licensed. Stored in `imports/reference-training/`.

## Attribution practice
Third-party notices and license files must be kept in the app distribution (master prompt §18). No API keys or secrets in source or logs.
