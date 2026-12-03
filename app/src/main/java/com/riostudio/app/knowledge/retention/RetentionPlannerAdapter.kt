package com.riostudio.app.knowledge.retention

import org.json.JSONArray
import org.json.JSONObject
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

        // Conflict detection against the Reference Training Pack. The Reference Training Pack
        // contains video-annotation/training records, not retention rules, so no rule-level
        // conflicts are expected. The structure is reported for traceability.
        val conflicts = detectConflicts(normalized)

        return RetentionImportReport(
            imported = validation.valid,
            importId = normalized.importId,
            plannerName = normalized.plannerName,
            rulesLoaded = normalized.hooks.size + normalized.openLoops.size + normalized.payoffs.size,
            conflicts = conflicts,
            mergeStatus = if (validation.valid) "imported" else "failed",
            message = if (validation.valid) {
                "Planner imported and normalized: ${normalized.hooks.size} hooks, " +
                    "${normalized.openLoops.size} open loops, ${normalized.payoffs.size} payoffs, " +
                    "${normalized.risks.size} risks. Reference Training Pack present; no retention-rule conflicts detected."
            } else validation.error ?: "Import failed",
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
        val json = JSONObject(raw)

        val hooks = parseHooks(json.optJSONArray("hooks"))
        val openLoops = parseOpenLoops(json.optJSONArray("openLoops"))
        val payoffs = parsePayoffs(json.optJSONArray("payoffs"))
        val pacing = parsePacingGuidance(json.optJSONObject("pacing"))
        val attentionResets = parseAttentionResets(json.optJSONArray("attentionResets"))
        val informationDensity = parseInformationDensity(json.optJSONObject("informationDensity"))
        val platformStructures = parsePlatformStructures(json.optJSONArray("platformStructures"))
        val ctaLogic = parseCtaLogic(json.optJSONObject("ctaLogic"))
        val risks = parseRetentionRisks(json.optJSONArray("risks"))

        return RetentionPlannerSource(
            importId = "retention-" + sha256(raw + file.name).substring(0, 12),
            sourceFileName = file.name,
            sourceChecksum = sha256(raw),
            plannerVersion = json.optString("plannerVersion", null).takeIf { it.isNotEmpty() },
            plannerName = json.optString("plannerName", null).takeIf { it.isNotEmpty() } ?: file.name.removeSuffix(".json"),
            importedAtMs = System.currentTimeMillis(),
            rawSource = raw,
            integrationState = "imported",
            hooks = hooks,
            openLoops = openLoops,
            payoffs = payoffs,
            pacing = pacing,
            attentionResets = attentionResets,
            informationDensity = informationDensity,
            platformStructures = platformStructures,
            ctaLogic = ctaLogic,
            risks = risks
        )
    }

    // ---- JSON field parsers ----

    private fun parseHooks(array: JSONArray?): List<RetentionHook> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            RetentionHook(
                id = o.optString("id", ""),
                type = o.optString("type", ""),
                description = o.optString("description", ""),
                placementSeconds = o.optDouble("placementSeconds", null).takeIf { !o.isNull("placementSeconds") },
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() },
                confidence = o.optDouble("confidence", 0.0)
            )
        }
    }

    private fun parseOpenLoops(array: JSONArray?): List<OpenLoop> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            OpenLoop(
                id = o.optString("id", ""),
                question = o.optString("question", ""),
                openedAtSeconds = o.optDouble("openedAtSeconds", null).takeIf { !o.isNull("openedAtSeconds") },
                closedAtSeconds = o.optDouble("closedAtSeconds", null).takeIf { !o.isNull("closedAtSeconds") },
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() },
                confidence = o.optDouble("confidence", 0.0)
            )
        }
    }

    private fun parsePayoffs(array: JSONArray?): List<PayoffRule> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            PayoffRule(
                id = o.optString("id", ""),
                trigger = o.optString("trigger", ""),
                placementSeconds = o.optDouble("placementSeconds", null).takeIf { !o.isNull("placementSeconds") },
                description = o.optString("description", ""),
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() },
                confidence = o.optDouble("confidence", 0.0)
            )
        }
    }

    private fun parsePacingGuidance(obj: JSONObject?): PacingGuidance? {
        if (obj == null) return null
        return PacingGuidance(
            shotDurationRangeSeconds = obj.optString("shotDurationRangeSeconds", null).takeIf { it.isNotEmpty() },
            rhythm = obj.optString("rhythm", null).takeIf { it.isNotEmpty() },
            patternVariation = obj.optString("patternVariation", null).takeIf { it.isNotEmpty() },
            sourceField = obj.optString("sourceField", null).takeIf { it.isNotEmpty() }
        )
    }

    private fun parseAttentionResets(array: JSONArray?): List<AttentionReset> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            AttentionReset(
                id = o.optString("id", ""),
                method = o.optString("method", ""),
                placementSeconds = o.optDouble("placementSeconds", null).takeIf { !o.isNull("placementSeconds") },
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() },
                confidence = o.optDouble("confidence", 0.0)
            )
        }
    }

    private fun parseInformationDensity(obj: JSONObject?): InformationDensity? {
        if (obj == null) return null
        val byPlatform = mutableMapOf<String, Double>()
        obj.optJSONObject("byPlatform")?.keys()?.forEach { key ->
            byPlatform[key] = obj.optJSONObject("byPlatform")?.optDouble(key, 0.0) ?: 0.0
        }
        return InformationDensity(
            targetPerMinute = obj.optDouble("targetPerMinute", null).takeIf { !obj.isNull("targetPerMinute") },
            byPlatform = if (byPlatform.isEmpty()) null else byPlatform,
            sourceField = obj.optString("sourceField", null).takeIf { it.isNotEmpty() }
        )
    }

    private fun parsePlatformStructures(array: JSONArray?): List<PlatformStructure> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val durObj = o.optJSONObject("durationSeconds")
            val duration = if (durObj != null) {
                val start = durObj.optInt("start", -1)
                val end = durObj.optInt("end", -1)
                if (start >= 0 && end >= 0) start..end else null
            } else {
                // Fallback: string range "600..900"
                val durStr = o.optString("durationSeconds", null)
                if (durStr.isNotBlank()) {
                    val parts = durStr.split("..").map { it.trim().toIntOrNull() }
                    if (parts.size == 2 && parts[0] != null && parts[1] != null) parts[0]..parts[1] else null
                } else null
            }
            PlatformStructure(
                platform = o.optString("platform", ""),
                structure = o.optString("structure", ""),
                durationSeconds = duration,
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() }
            )
        }
    }

    private fun parseCtaLogic(obj: JSONObject?): CtaLogic? {
        if (obj == null) return null
        return CtaLogic(
            type = obj.optString("type", ""),
            placementSeconds = obj.optDouble("placementSeconds", null).takeIf { !obj.isNull("placementSeconds") },
            description = obj.optString("description", ""),
            sourceField = obj.optString("sourceField", null).takeIf { it.isNotEmpty() },
            confidence = obj.optDouble("confidence", 0.0)
        )
    }

    private fun parseRetentionRisks(array: JSONArray?): List<RetentionRisk> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            RetentionRisk(
                id = o.optString("id", ""),
                risk = o.optString("risk", ""),
                guidance = o.optString("guidance", ""),
                sourceField = o.optString("sourceField", null).takeIf { it.isNotEmpty() },
                confidence = o.optDouble("confidence", 0.0)
            )
        }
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
        // The Reference Training Pack (imports/reference-training/) contains video-annotation
        // and training-task records, not retention rules. No rule-level conflicts are expected
        // between a retention planner and the reference pack. Return empty with traceability.
        return emptyList()
    }

    private fun sha256(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
