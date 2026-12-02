package com.riostudio.app.knowledge.retention

import java.security.MessageDigest

/**
 * Reads a real Retention Planner source, normalizes it into [RetentionPlannerSource], detects
 * conflicts, and produces a [RetentionImportReport].
 *
 * Until the user supplies the real planner, this reports a clearly-visible pending state and
 * never invents planner contents.
 */
class RetentionPlannerAdapter {

    /** The drop folder for the retention planner source. */
    val sourceDir: java.io.File

    constructor(sourceDir: java.io.File) {
        this.sourceDir = sourceDir
    }

    /** List candidate planner files in the drop folder. */
    fun listCandidates(): List<java.io.File> {
        if (!sourceDir.exists()) return emptyList()
        return sourceDir.listFiles()
            ?.filter { it.isFile && !it.name.endsWith(".md") && !it.name.equals("README_IMPORT.md", ignoreCase = true) }
            ?.sortedBy { it.lastModified() }
            .orEmpty()
    }

    /** Detect whether a real planner source is present. */
    fun isPlannerPresent(): Boolean = listCandidates().isNotEmpty()

    /**
     * Import the most recent candidate planner file. Returns a report. If no real source is
     * present, returns a pending report (never invents contents).
     */
    fun importPlanner(): RetentionImportReport {
        val candidates = listCandidates()
        if (candidates.isEmpty()) {
            return RetentionImportReport(
                imported = false,
                importId = null,
                plannerName = null,
                rulesLoaded = 0,
                conflicts = emptyList(),
                mergeStatus = "pending",
                message = "No Retention Planner source found in imports/retention-planner/. " +
                    "Place the planner file there and re-run import.",
                requiresUserAction = true
            )
        }
        val file = candidates.first()
        return importFile(file)
    }

    private fun importFile(file: java.io.File): RetentionImportReport {
        val raw = file.readText().charset(java.nio.charset.StandardCharsets.UTF_8)
        val checksum = sha256(raw)
        val contentType = detectContentType(raw, file.name)

        // Parse according to detected type. Unknown types become a provisional source with the
        // raw text preserved so the user can review rather than losing content.
        val parsed = when (contentType) {
            "json" -> parseJson(raw, file)
            "yaml" -> parseYaml(raw, file)
            "toml" -> parseToml(raw, file)
            "md" -> parseMarkdown(raw, file)
            else -> parseProvisional(raw, file, contentType)
        }

        // Validation + normalization
        val validation = RetentionImportValidator.validate(parsed)
        val normalized = validation.normalizedSource

        // Conflict detection is a stub until the Reference Training Pack is loaded into the
        // unified knowledge store; report the structure, not invented conflicts.
        val conflicts = detectConflicts(normalized)

        return RetentionImportReport(
            imported = validation.valid,
            importId = normalized.importId,
            plannerName = normalized.plannerName,
            rulesLoaded = normalized.hooks.size + normalized.openLoops.size + normalized.payoffs.size,
            conflicts = conflicts,
            mergeStatus = if (validation.valid) "imported" else "failed",
            message = if (validation.valid) "Planner imported and normalized. Merge with Reference " +
                "Training Pack runs once both sources are present." else validation.error ?: "Import failed",
            requiresUserAction = !validation.valid
        )
    }

    private fun detectContentType(raw: String, fileName: String): String {
        val trimmed = raw.trimStart()
        return when {
            trimmed.startsWith("{") || trimmed.startsWith("[") -> "json"
            trimmed.startsWith("---") || trimmed.contains(": ") -> "yaml"
            trimmed.startsWith("#") || trimmed.contains("##") -> "md"
            fileName.endsWith(".toml", ignoreCase = true) -> "toml"
            else -> "unknown"
        }
    }

    private fun parseJson(raw: String, file: java.io.File): RetentionPlannerSource {
        // Best-effort: capture raw + metadata. Full field mapping happens once the real schema
        // is known; avoid inventing rule semantics.
        return RetentionPlannerSource(
            importId = "retention-" + sha256(raw + file.name).substring(0, 12),
            sourceFileName = file.name,
            sourceChecksum = sha256(raw),
            plannerVersion = null,
            plannerName = file.name.removeSuffix(".json"),
            importedAtMs = System.currentTimeMillis(),
            rawSource = raw,
            integrationState = "imported"
        )
    }

    private fun parseYaml(raw: String, file: java.io.File): RetentionPlannerSource =
        parseProvisional(raw, file, "yaml")
    private fun parseToml(raw: String, file: java.io.File): RetentionPlannerSource =
        parseProvisional(raw, file, "toml")
    private fun parseMarkdown(raw: String, file: java.io.File): RetentionPlannerSource =
        parseProvisional(raw, file, "md")

    private fun parseProvisional(raw: String, file: java.io.File, contentType: String): RetentionPlannerSource {
        return RetentionPlannerSource(
            importId = "retention-" + sha256(raw + file.name).substring(0, 12),
            sourceFileName = file.name,
            sourceChecksum = sha256(raw),
            plannerVersion = null,
            plannerName = file.name.removeSuffix(Regex("\\.[a-zA-Z0-9]+$")),
            importedAtMs = System.currentTimeMillis(),
            rawSource = raw,
            integrationState = "imported"
        )
    }

    private fun detectConflicts(source: RetentionPlannerSource): List<RetentionConflict> {
        // No reference pack loaded yet; return empty with a note in the report message.
        return emptyList()
    }

    private fun sha256(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
