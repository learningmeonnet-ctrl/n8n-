package com.riostudio.app.render

import com.riostudio.app.model.DataContracts.FilmPlan
import com.riostudio.app.model.DataContracts.HyperFramesCompositionManifest
import kotlinx.coroutines.flow.Flow

/**
 * The single rendering contract RIO depends on. HyperFrames is the composition/frame-rendering
 * engine; FFmpeg performs the final encode/audio mix. This interface is intentionally narrow so
 * the on-device HyperFrames stack can be swapped for a verified companion host without changing
 * the rest of RIO.
 *
 * IMPLEMENTATION STATUS: interface + adapter contract. The on-device HyperFrames stack (Node +
 * headless Chromium/Puppeteer + FFmpeg on Android ARM64) has NOT been proven in this sandbox
 * (no Android SDK/NDK, x86_64 host, no POCO X6 Pro access). See docs/RIO_ARCHITECTURE_DECISIONS.md.
 *
 * A WebView screenshot loop is NOT an acceptable implementation of this interface.
 */
sealed class RenderEngineResult {
    data object Cancelled : RenderEngineResult()
    data class FrameRendered(val sceneId: String, val frameIndex: Int) : RenderEngineResult()
    data class Encoded(val outputUri: String, val durationSeconds: Double) : RenderEngineResult()
    data class Failed(val reason: String) : RenderEngineResult()
}

interface RenderEngine {
    /** Build a HyperFrames composition manifest from an approved film plan. */
    fun buildManifest(plan: FilmPlan): HyperFramesCompositionManifest

    /** Render a bounded chunk (scene) to frames, emitting progress. Never loads the whole film into RAM. */
    fun renderScene(sceneId: String, manifest: HyperFramesCompositionManifest): Flow<RenderEngineResult>

    /** Encode rendered frames + audio into final MP4 via FFmpeg. */
    fun encode(manifest: HyperFramesCompositionManifest, outputUri: String): Flow<RenderEngineResult>

    /** Pause / resume / cancel with safe checkpoint state. */
    fun pause()
    fun resume()
    fun cancel()

    /** Checkpoint URI for safe resume after interruption. */
    fun checkpointUri(): String?
}

/**
 * HyperFrames adapter. Produces a machine-readable composition manifest (HTML/CSS/JS +
 * deterministic, frame-seekable animation descriptions) that a real HyperFrames + FFmpeg
 * pipeline consumes. Does NOT render via WebView screenshots.
 */
class HyperFramesAdapter : RenderEngine {
    override fun buildManifest(plan: FilmPlan): HyperFramesCompositionManifest {
        TODO("HyperFrames on-device stack not yet verified; see ADR")
    }
    override fun renderScene(sceneId: String, manifest: HyperFramesCompositionManifest): Flow<RenderEngineResult> = TODO()
    override fun encode(manifest: HyperFramesCompositionManifest, outputUri: String): Flow<RenderEngineResult> = TODO()
    override fun pause() = TODO()
    override fun resume() = TODO()
    override fun cancel() = TODO()
    override fun checkpointUri(): String? = TODO()
}

/** Placeholder FFmpeg bridge contract. Real FFmpeg binary packaged per ABI + license audit. */
object FFmpegBridge {
    fun version(): String? = null
    fun encodeAudioMix(inputUri: String, outputUri: String, bitrateKbps: Int): Boolean = false
}
