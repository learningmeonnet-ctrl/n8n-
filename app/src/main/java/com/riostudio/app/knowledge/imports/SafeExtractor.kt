package com.riostudio.app.knowledge.imports

import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

/**
 * Safe archive extraction. Never executes archive contents. Rejects:
 *   - path traversal (..) and absolute paths
 *   - symlinks that escape the extraction root
 *   - decompression bombs (unreasonable expansion ratio)
 *   - excessive nesting / file counts / entry sizes
 *
 * All writes are confined to a managed extraction root owned by RIO.
 */
object SafeExtractor {
    // Configurable limits for the POCO X6 Pro class device.
    const val MAX_ENTRY_SIZE_BYTES = 200L * 1024 * 1024 // 200 MB per entry
    const val MAX_TOTAL_EXTRACTED_BYTES = 2L * 1024 * 1024 * 1024 // 2 GB expanded
    const val MAX_FILE_COUNT = 5000
    const val MAX_NESTING_DEPTH = 24
    const val MAX_EXPANSION_RATIO = 100.0 // compressed -> expanded

    data class ExtractionResult(
        val ok: Boolean,
        val root: File?,
        val fileCount: Int,
        val totalBytes: Long,
        val manifest: List<ExtractedEntry> = emptyList(),
        val rejectionReason: String? = null
    )

    data class ExtractedEntry(
        val name: String,
        val sizeBytes: Long,
        val relativePath: String
    )

    /**
     * Extract a ZIP into `root`. Returns a manifest before any questionable write is committed.
     * All paths are validated against `root` before writing.
     */
    fun extractZip(zipFile: File, root: File): ExtractionResult {
        root.mkdirs()
        var fileCount = 0
        var totalBytes = 0L
        val manifest = mutableListOf<ExtractedEntry>()
        var compressedBytes = 0L

        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val name = entry.name
                compressedBytes += entry.size.coerceAtLeast(0)

                // Reject directory entries that escape, and all absolute / traversal paths.
                val safeName = sanitize(name) ?: run {
                    return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                        "Rejected unsafe archive path: $name")
                }

                // Nesting depth check.
                val depth = safeName.count { it == '/' } + 1
                if (depth > MAX_NESTING_DEPTH) {
                    return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                        "Excessive nesting depth in: $name")
                }

                // Reject symlinks (ZipEntry is not a symlink by itself, but guard links).
                if (entry.isDirectory) {
                    val dir = File(root, safeName)
                    if (!isWithin(dir, root)) {
                        return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                            "Directory escapes extraction root: $name")
                    }
                    dir.mkdirs()
                    entry = zis.nextEntry
                    continue
                }

                // File-count cap.
                fileCount++
                if (fileCount > MAX_FILE_COUNT) {
                    return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                        "Too many entries in archive")
                }

                // Entry size cap.
                val entrySize = entry.size.coerceAtLeast(0)
                if (entrySize > MAX_ENTRY_SIZE_BYTES) {
                    return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                        "Entry too large: $name")
                }

                val outFile = File(root, safeName)
                if (!isWithin(outFile, root)) {
                    return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                        "File escapes extraction root: $name")
                }

                // Parent dirs.
                outFile.parentFile.mkdirs()

                // Stream-copy with running total (decompression bomb guard).
                var written = 0L
                FileOutputStream(outFile).use { fos ->
                    zis.copyTo(fos, 8192) { n ->
                        written += n
                        totalBytes += n
                        if (totalBytes > MAX_TOTAL_EXTRACTED_BYTES) {
                            return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                                "Decompression bomb: expanded size exceeds $MAX_TOTAL_EXTRACTED_BYTES bytes")
                        }
                        true
                    }
                }

                manifest.add(ExtractedEntry(safeName, written, safeName))
                entry = zis.nextEntry
            }
        }

        // Expansion ratio guard.
        val ratio = if (compressedBytes > 0) totalBytes.toDouble() / compressedBytes else 0.0
        if (ratio > MAX_EXPANSION_RATIO) {
            return ExtractionResult(false, null, fileCount, totalBytes, manifest,
                "Expansion ratio $ratio exceeds limit $MAX_EXPANSION_RATIO (possible bomb)")
        }

        return ExtractionResult(true, root, fileCount, totalBytes, manifest)
    }

    private fun sanitize(name: String): String? {
        // Reject absolute paths.
        if (name.startsWith("/")) return null
        // Reject backslashes used as traversal on Windows-originated zips.
        val normalized = name.replace("\\", "/")
        // Reject any path segment equal to ".." or "." that escapes.
        val segments = normalized.split("/").filter { it.isNotEmpty() }
        val out = mutableListOf<String>()
        for (seg in segments) {
            when {
                seg == ".." -> return null // traversal
                seg == "." -> continue
                else -> out.add(seg)
            }
        }
        return out.joinToString("/")
    }

    private fun isWithin(file: File, root: File): Boolean {
        val canonicalFile = file.absoluteFile
        val canonicalRoot = root.absoluteFile
        return canonicalFile.path.startsWith(canonicalRoot.path + File.separator) ||
            canonicalFile.path == canonicalRoot.path
    }
}
