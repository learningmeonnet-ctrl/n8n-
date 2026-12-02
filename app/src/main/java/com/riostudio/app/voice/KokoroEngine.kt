package com.riostudio.app.voice

import com.riostudio.app.model.DataContracts.NarrationSegment
import kotlinx.coroutines.flow.Flow

/**
 * Kokoro voice engine contract. Offline after model assets are installed; no desktop Python
 * interpreter required on Android. Model assets are installed via KokoroModelManager.
 *
 * IMPLEMENTATION STATUS: interface + manager contract. The on-device Kokoro ONNX Runtime path
 * (Kotlin + ONNX Runtime ARM64) has NOT been benchmarked on a POCO X6 Pro in this sandbox
 * (no device access). See docs/RIO_KNOWN_LIMITATIONS.md.
 */
interface KokoroEngine {
    /** Generate narration for a scene segment to a WAV file. Returns measured duration seconds. */
    fun narrate(segment: NarrationSegment, outputWav: String): Double

    /** Regenerate a single scene's narration without regenerating the full film. */
    fun regenerateScene(segment: NarrationSegment, outputWav: String): Double

    /** Actual measured audio duration for a generated file. */
    fun durationOf(wavFile: String): Double

    /** Timestamp alignment for captions (word/phrase timings). */
    fun alignTimestamps(wavFile: String): List<WordTiming>

    /** Audio cache keyed by text + voice + speed + model version. */
    fun cacheKey(text: String, voice: String, speed: Double, modelVersion: String): String

    /** Output integrity check. */
    fun isValid(wavFile: String): Boolean
}

data class WordTiming(val word: String, val startSecond: Double, val endSecond: Double)

/** Kokoro model manager: first-run install, progress, checksum validation, storage check, offline reuse. */
class KokoroModelManager {
    fun isInstalled(): Boolean = false
    fun installedSizeBytes(): Long = 0
    fun install(modelUri: String, expectedChecksum: String): Boolean = false
    fun validateChecksum(file: String, expectedChecksum: String): Boolean = false
    fun availableVoices(): List<String> = emptyList()
    fun unload() = ()
}
