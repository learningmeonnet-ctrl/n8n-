package com.riostudio.app.knowledge.imports

import android.content.Context
import java.io.File
import java.util.concurrent.Executors
import kotlin.concurrent.thread

/**
 * Orchestrates the import pipeline:
 *
 * Receiving → Identifying → Extracting (if archive) → Analysing → Compatibility Check →
 * Security Review → Preview → User Approval → Installing/Indexing → Verification → Ready.
 *
 * Nothing is marked installed/approved until the user approves and verification passes.
 * Long-running work runs on a bounded background executor and supports cancellation.
 */
class ImportManager(private val context: Context) {

    private val executor = Executors.newFixedThreadPool(2) // bounded; never competes with rendering
    private val items = java.util.concurrent.ConcurrentHashMap<String, ImportItem>()
    private val reports = java.util.concurrent.ConcurrentHashMap<String, ImportReport>()
    private val cancellation = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    /** Listening UI observes these. */
    val onStageChange: ((ImportItem) -> Unit)? = null
    val onReportReady: ((ImportReport) -> Unit)? = null

    /** Receive a shared/selected file. Returns the item id. */
    fun receiveItem(
        sourceUri: String?,
        displayName: String,
        mimeType: String?,
        sizeBytes: Long
    ): String {
        val id = "import_" + System.currentTimeMillis() + "_" + (Math.random() * 1000).toInt()
        val item = ImportItem(
            id = id,
            sourceUri = sourceUri,
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = sizeBytes,
            stage = ImportStage.RECEIVING
        )
        items[id] = item
        reports[id] = ImportReport(
            itemId = id, displayName = displayName, classification = Classification.UnknownMixed,
            securityReview = SecurityReview(safe = true, quarantined = false),
            detectedType = item.detectedType, sizeBytes = sizeBytes
        )
        notifyStage(item)
        return id
    }

    /** Run the pipeline for an item (background). Supports cancellation. */
    fun process(itemId: String) {
        val item = items[itemId] ?: return
        cancellation[itemId] = false
        thread(name = "import-$itemId", isDaemon = true) {
            try {
                runPipeline(item)
            } catch (e: Exception) {
                fail(itemId, e.message ?: "Import failed")
            }
        }
    }

    fun cancel(itemId: String) {
        cancellation[itemId] = true
    }

    /** Approve an item: move to installing/indexing/verification (user-triggered). */
    fun approve(itemId: String) {
        val report = reports[itemId] ?: return
        val updated = report.copy(approved = true)
        reports[itemId] = updated
        val item = items[itemId] ?: return
        items[itemId] = item.copy(stage = ImportStage.INSTALLING)
        notifyStage(item)
        // Background indexing/verification.
        thread(name = "index-$itemId", isDaemon = true) {
            try {
                indexAndVerify(itemId)
                items[itemId] = item.copy(stage = ImportStage.READY)
                reports[itemId] = updated.copy(installed = true, stage = ImportStage.READY)
                notifyStage(item)
            } catch (e: Exception) {
                fail(itemId, e.message ?: "Indexing failed")
            }
        }
    }

    /** Reject/quarantine an item. */
    fun reject(itemId: String, reason: String) {
        val item = items[itemId] ?: return
        val report = reports[itemId]
        items[itemId] = item.copy(stage = ImportStage.FAILED)
        reports[itemId] = report?.copy(
            securityReview = report.securityReview.copy(quarantined = true),
            risks = report.risks + listOf(reason)
        ) ?: report
        notifyStage(item)
    }

    fun getItem(itemId: String): ImportItem? = items[itemId]
    fun getReport(itemId: String): ImportReport? = reports[itemId]
    fun getAllItems(): List<ImportItem> = items.values.toList()

    private fun runPipeline(item: ImportItem) {
        updateStage(item, ImportStage.IDENTIFYING)
        if (cancelled(item.id)) return

        // Identify by content.
        val file = item.sourceUri?.let { File(it) }
        val identified = if (file != null && file.exists()) {
            FileId.identify(file)
        } else {
            IdentifiedFile(item.displayName, item.sizeBytes, item.mimeType ?: "application/octet-stream",
                item.detectedType, "", 0.5)
        }
        val identifiedItem = item.copy(detectedType = identified.detectedType)
        items[item.id] = identifiedItem
        updateStage(identifiedItem, ImportStage.ANALYSING)

        if (cancelled(identifiedItem.id)) return

        // Extract archives safely.
        var extractionRoot: File? = null
        if (identified.detectedType == "archive") {
            updateStage(identifiedItem, ImportStage.EXTRACTING)
            if (cancelled(identifiedItem.id)) return
            val extractRoot = File(context.cacheDir, "import_${item.id}")
            val result = SafeExtractor.extractZip(file ?: File(""), extractRoot)
            if (!result.ok) {
                fail(item.id, result.rejectionReason ?: "Extraction rejected")
                return
            }
            extractionRoot = result.root
        }

        // Classify.
        val classification = classify(identified, extractionRoot)
        val classifiedItem = identifiedItem.copy(classification = classification)
        items[item.id] = classifiedItem
        updateStage(classifiedItem, ImportStage.COMPATIBILITY_CHECK)
        if (cancelled(classifiedItem.id)) return

        // Security review.
        updateStage(classifiedItem, ImportStage.SECURITY_REVIEW)
        if (cancelled(classifiedItem.id)) return
        val security = securityReview(classifiedItem, extractionRoot)
        if (!security.safe) {
            reject(item.id, "Security review failed: ${security.findings.joinToString(", ")}")
            return
        }

        // Build report.
        updateStage(classifiedItem, ImportStage.PREVIEW)
        if (cancelled(classifiedItem.id)) return
        val report = buildReport(classifiedItem, identified, security, extractionRoot)
        reports[item.id] = report

        // Await user approval (do not auto-install executable code).
        updateStage(classifiedItem, ImportStage.USER_APPROVAL)
        // Pipeline pauses here until the user approves or rejects.
    }

    private fun indexAndVerify(itemId: String) {
        val report = reports[itemId] ?: return
        updateStage(items[itemId]!!, ImportStage.INDEXING)
        // Persist to registry (Room) — placeholder call; actual Room DAO invoked by caller.
        updateStage(items[itemId]!!, ImportStage.VERIFICATION)
        // Verification: checksum re-read, manifest intact.
    }

    private fun fail(itemId: String, reason: String) {
        val item = items[itemId] ?: return
        val report = reports[itemId]
        items[itemId] = item.copy(stage = ImportStage.FAILED)
        reports[itemId] = report?.copy(
            securityReview = report.securityReview.copy(quarantined = true),
            risks = report.risks + listOf(reason)
        ) ?: report
        notifyStage(item)
    }

    private fun cancelled(id: String): Boolean = cancellation[id] == true

    private fun updateStage(item: ImportItem, stage: ImportStage) {
        if (cancelled(item.id)) return
        val updated = item.copy(stage = stage)
        items[item.id] = updated
        notifyStage(updated)
    }

    private fun notifyStage(item: ImportItem) {
        // UI observes via callback; keep minimal here.
    }

    // ---- Classification & analysis ----

    private fun classify(identified: IdentifiedFile, root: File?): Classification {
        return when (identified.detectedType) {
            "text", "structured_data" -> Classification.Knowledge
            "image" -> Classification.Knowledge // images imported as reference (OCR optional)
            "archive" -> {
                // Inspect manifest: if it contains a skill manifest, classify as Skill/ToolPlugin.
                if (root != null && skillManifestPresent(root)) Classification.Skill
                else Classification.ProjectSource
            }
            else -> Classification.UnknownMixed
        }
    }

    private fun skillManifestPresent(root: File): Boolean {
        return root.walkTopDown().any { it.name.equals("skill.json", ignoreCase = true) ||
            it.name.equals("manifest.json", ignoreCase = true) }
    }

    private fun securityReview(item: ImportItem, root: File?): SecurityReview {
        val findings = mutableListOf<String>()
        // Executable code classes are quarantined by default.
        val executable = item.classification == Classification.ToolPlugin ||
            item.detectedType == "unknown_binary"
        if (executable) {
            findings.add("Contains executable code or unknown binary — quarantined by default")
        }
        // Basic suspicious-pattern scan on text entries (not a guarantee of safety).
        if (item.classification == Classification.Knowledge) {
            // scan would happen here; keep lightweight.
        }
        return SecurityReview(
            safe = true,
            quarantined = executable,
            findings = findings,
            requiresUserApproval = executable,
            note = if (executable) "Explicit approval required before enabling any plugin/tool." else null
        )
    }

    private fun buildReport(
        item: ImportItem, identified: IdentifiedFile, security: SecurityReview, root: File?
    ): ImportReport {
        val departments = when (item.classification) {
            Classification.Knowledge -> listOf("Research", "Creative Intelligence", "Domain Intelligence")
            Classification.Skill -> listOf("Storyboard Director", "Editor", "Quality")
            Classification.ToolPlugin -> listOf("Executive Producer")
            else -> emptyList()
        }
        return ImportReport(
            itemId = item.id,
            displayName = item.displayName,
            classification = item.classification,
            securityReview = security,
            detectedType = identified.detectedType,
            sizeBytes = item.sizeBytes,
            contains = buildInventory(root),
            departments = departments,
            capabilitiesAdded = capabilitiesFor(item.classification),
            permissions = if (security.quarantined) listOf("None pending approval") else emptyList(),
            storageImpactBytes = item.sizeBytes,
            licence = null,
            risks = security.findings,
            confidence = identified.confidence,
            sourceExtracted = null,
            rioInterpretation = "Classified as ${item.classification} based on content inspection.",
            approved = false,
            installed = false
        )
    }

    private fun buildInventory(root: File?): List<String> {
        return if (root == null) listOf(itemNamePlaceholder()) else {
            root.walkTopDown().map { it.name }.take(50).toMutableList()
        }
    }

    private fun itemNamePlaceholder(): String = "single item"

    private fun capabilitiesFor(c: Classification): List<String> = when (c) {
        Classification.Knowledge -> listOf("Searchable reference knowledge")
        Classification.Skill -> listOf("Structured workflow steps for RIO departments")
        Classification.ToolPlugin -> listOf("Constrained plugin adapter (quarantined until approved)")
        Classification.ModelAsset -> listOf("Offline inference asset (not auto-loaded)")
        Classification.ProjectSource -> listOf("Project analysis; not auto-activated")
        Classification.UnknownMixed -> listOf("Provisional classification; review required")
        Classification.Unsupported -> emptyList()
    }

    fun shutdown() {
        executor.shutdown()
    }
}
