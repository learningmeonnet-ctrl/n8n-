package com.riostudio.app.knowledge.imports

import android.content.Context
import java.io.File

/**
 * Format adapters extract text/structure from supported input types. Each adapter returns an
 * ExtractionResult; unsupported or unreadable files report a clear limitation rather than
 * pretending to be supported.
 */
sealed class ExtractionResult {
    data class Success(val text: String, val structure: Map<String, Any>? = null,
                       val entryCount: Int = 0) : ExtractionResult()
    data class Unsupported(val reason: String) : ExtractionResult()
    data class Corrupted(val reason: String) : ExtractionResult()
    data object TooLarge : ExtractionResult()
}

object FormatAdapters {
    const val MAX_TEXT_BYTES = 5L * 1024 * 1024 // 5 MB text cap for streaming safety

    fun extract(context: Context, identified: IdentifiedFile, file: File): ExtractionResult {
        return when (identified.detectedType) {
            "text" -> extractText(file)
            "structured_data" -> extractStructured(file, identified.detectedMime)
            "image" -> ExtractionResult.Unsupported("Image OCR not bundled; stored as reference-only.")
            "archive" -> ExtractionResult.Success(
                text = "Archive extracted to ${file.parent}; see manifest for inventory.",
                structure = mapOf("archive" to identified.fileName)
            )
            else -> ExtractionResult.Unsupported("Type ${identified.detectedType} not supported for text extraction.")
        }
    }

    private fun extractText(file: File): ExtractionResult {
        if (file.length() > MAX_TEXT_BYTES) return ExtractionResult.TooLarge
        return try {
            ExtractionResult.Success(text = file.readText(), entryCount = 1)
        } catch (e: Exception) {
            ExtractionResult.Corrupted(e.message ?: "Unreadable text file")
        }
    }

    private fun extractStructured(file: File, mime: String): ExtractionResult {
        return try {
            val text = file.readText()
            when (mime) {
                "application/json" -> {
                    // Validate JSON parses (structure preserved).
                    org.json.JSONObject(text) // throws if invalid
                    ExtractionResult.Success(text = text, structure = mapOf("format" to "json"))
                }
                "application/xml" -> ExtractionResult.Success(text = text, structure = mapOf("format" to "xml"))
                else -> ExtractionResult.Success(text = text)
            }
        } catch (e: Exception) {
            ExtractionResult.Corrupted("Invalid structured data: ${e.message ?: e.javaClass.simpleName}")
        }
    }
}
