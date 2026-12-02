package com.riostudio.app.knowledge.imports

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

/**
 * Identifies the actual file type by content inspection (magic bytes + structure), not filename
 * extension alone. Used by the import pipeline so a renamed .txt is not misclassified.
 */
object FileId {

    private fun firstBytes(file: File, n: Int): ByteArray {
        val buf = ByteArray(n)
        file.inputStream().use { is ->
            var read = 0
            while (read < n) {
                val r = is.read(buf, read, n - read)
                if (r < 0) break
                read += r
            }
        }
        return buf
    }

    private fun firstBytesStream(is: InputStream, n: Int): ByteArray {
        val buf = ByteArray(n)
        var read = 0
        while (read < n) {
            val r = is.read(buf, read, n - read)
            if (r < 0) break
            read += r
        }
        return buf
    }

    fun identify(file: File): IdentifiedFile {
        val bytes = firstBytes(file, 64)
        return identifyBytes(bytes, file.name, file.length())
    }

    fun identifyStream(is: InputStream, fileName: String, size: Long): IdentifiedFile {
        val bytes = firstBytesStream(is, 64)
        return identifyBytes(bytes, fileName, size)
    }

    private fun identifyBytes(bytes: ByteArray, fileName: String, size: Long): IdentifiedFile {
        val hex = bytes.joinToString("") { "%02x".format(it) }
        val mime = when {
            isPng(bytes) -> "image/png"
            isJpeg(bytes) -> "image/jpeg"
            isWebp(bytes) -> "image/webp"
            isGif(bytes) -> "image/gif"
            isZip(bytes) -> "application/zip"
            isPdf(bytes) -> "application/pdf"
            isJsonText(bytes) -> "application/json"
            isXmlText(bytes) -> "application/xml"
            isText(bytes) -> "text/plain"
            else -> "application/octet-stream"
        }
        return IdentifiedFile(
            fileName = fileName,
            sizeBytes = size,
            detectedMime = mime,
            detectedType = typeLabel(mime),
            magicHex = hex.take(32),
            confidence = confidence(mime, bytes)
        )
    }

    private fun isPng(b: ByteArray) = b.size >= 8 && b[0] == 0x8f.toByte() && b[1] == 0x50.toByte()
        && b[2] == 0x4e.toByte() && b[3] == 0x47.toByte()
    private fun isJpeg(b: ByteArray) = b.size >= 3 && b[0] == 0xff.toByte() && b[1] == 0xd8.toByte() && b[2] == 0xff.toByte()
    private fun isWebp(b: ByteArray) = b.size >= 12 && b[0] == 0x52.toByte() && b[1] == 0x49.toByte()
        && b[2] == 0xff.toByte() && b[3] == 0x50.toByte() && b[8] == 0x57.toByte() && b[9] == 0x45.toByte()
        && b[10] == 0x42.toByte() && b[11] == 0x58.toByte()
    private fun isGif(b: ByteArray) = b.size >= 6 && b[0] == 0x47.toByte() && b[1] == 0x49.toByte()
        && b[2] == 0x46.toByte()
    private fun isZip(b: ByteArray) = b.size >= 4 && b[0] == 0x50.toByte() && b[1] == 0x4b.toByte()
    private fun isPdf(b: ByteArray) = b.size >= 5 && b[0] == 0x25.toByte() && b[1] == 0x50.toByte()
        && b[2] == 0x44.toByte() && b[3] == 0x46.toByte() && b[4] == 0x2d.toByte()

    private fun isJsonText(b: ByteArray): Boolean {
        val trimmed = trimLeadingWhitespace(b)
        return trimmed.size > 0 && (trimmed[0] == '{'.code.toByte() || trimmed[0] == '['.code.toByte())
    }
    private fun isXmlText(b: ByteArray): Boolean {
        val trimmed = trimLeadingWhitespace(b)
        return trimmed.size >= 5 && trimmed[0] == '<'.code.toByte()
    }
    private fun isText(b: ByteArray): Boolean {
        // Heuristic: mostly printable/control bytes in the first 64 bytes.
        var printable = 0
        for (i in b.indices) {
            val c = b[i].toInt() and 0xFF
            if (c == 9 || c == 10 || c == 13 || c in 32..126) printable++
        }
        return printable >= b.size * 0.8
    }

    private fun trimLeadingWhitespace(b: ByteArray): ByteArray {
        var start = 0
        while (start < b.size) {
            val c = b[start].toInt() and 0xFF
            if (c == 9 || c == 10 || c == 13 || c == 32) start++ else break
        }
        return b.copyOfRange(start, b.size)
    }

    private fun typeLabel(mime: String): String = when (mime) {
        "image/png", "image/jpeg", "image/webp", "image/gif" -> "image"
        "application/zip" -> "archive"
        "application/pdf" -> "document"
        "application/json" -> "structured_data"
        "application/xml" -> "structured_data"
        "text/plain" -> "text"
        else -> "unknown_binary"
    }

    private fun confidence(mime: String, b: ByteArray): Double = when {
        mime == "application/octet-stream" -> 0.3
        isPng(b) || isJpeg(b) || isPdf(b) || isZip(b) -> 0.98
        else -> 0.7
    }

    fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { is ->
            val buf = ByteArray(8192)
            var read: Int
            while (read != -1) {
                read = is.read(buf)
                if (read > 0) md.update(buf, 0, read)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}

data class IdentifiedFile(
    val fileName: String,
    val sizeBytes: Long,
    val detectedMime: String,
    val detectedType: String,
    val magicHex: String,
    val confidence: Double
)
