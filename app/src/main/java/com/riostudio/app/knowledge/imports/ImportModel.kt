package com.riostudio.app.knowledge.imports

import kotlinx.serialization.Serializable

/**
 * Stages shown to the user during an import. Never claims "installed" until verification passes.
 */
enum class ImportStage {
    RECEIVING, IDENTIFYING, EXTRACTING, ANALYSING, COMPATIBILITY_CHECK, SECURITY_REVIEW,
    PREVIEW, USER_APPROVAL, INSTALLING, INDEXING, VERIFICATION, READY, FAILED
}

/** Classification outcome for imported material. */
@Serializable
sealed class Classification {
    data object Knowledge : Classification()
    data object Skill : Classification()
    data object ToolPlugin : Classification()
    data object ModelAsset : Classification()
    data object ProjectSource : Classification()
    data object UnknownMixed : Classification()
    data object Unsupported(val reason: String) : Classification()
}

/** Result of scanning executable/dangerous content. */
@Serializable
data class SecurityReview(
    val safe: Boolean,
    val quarantined: Boolean,
    val findings: List<String> = emptyList(),
    val requiresUserApproval: Boolean = false,
    val note: String? = null
)

/** A single item received for import (file or text/URL). */
@Serializable
data class ImportItem(
    val id: String,
    val sourceUri: String?, // content:// or file path
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long,
    val detectedType: String = "unknown", // from content inspection
    val classification: Classification = Classification.UnknownMixed,
    val stage: ImportStage = ImportStage.RECEIVING,
    val receivedAtMs: Long = System.currentTimeMillis()
)

/** The full import report shown to the user before approval. */
@Serializable
data class ImportReport(
    val itemId: String,
    val displayName: String,
    val classification: Classification,
    val securityReview: SecurityReview,
    val detectedType: String,
    val sizeBytes: Long,
    val contains: List<String> = emptyList(), // human-readable inventory
    val departments: List<String> = emptyList(), // RIO departments that could use it
    val capabilitiesAdded: List<String> = emptyList(),
    val dependencies: List<String> = emptyList(),
    val permissions: List<String> = emptyList(),
    val networkRequired: Boolean = false,
    val storageImpactBytes: Long = 0,
    val ramImpactBytes: Long = 0,
    val licence: String?,
    val risks: List<String> = emptyList(),
    val unsupportedElements: List<String> = emptyList(),
    val conflicts: List<String> = emptyList(),
    val confidence: Double = 0.0,
    val sourceExtracted: String?, // what RIO learned directly from source
    val rioInterpretation: String?, // what RIO inferred (clearly distinguished)
    val approved: Boolean = false,
    val installed: Boolean = false
)

/** Versioned skill manifest for approved, enableable skills. */
@Serializable
data class SkillManifest(
    val skillId: String,
    val name: String,
    val version: Int,
    val description: String,
    val useCases: List<String> = emptyList(),
    val category: String = "knowledge",
    val departments: List<String> = emptyList(),
    val inputTypes: List<String> = emptyList(),
    val outputTypes: List<String> = emptyList(),
    val workflowSteps: List<String> = emptyList(),
    val toolDependencies: List<String> = emptyList(),
    val runtimeRequirements: String?,
    val requiredPermissions: List<String> = emptyList(),
    val executable: Boolean = false,
    val securityClassification: String = "review",
    val reviewStatus: String = "proposed", // proposed | quarantined | approved | enabled | disabled | failed | revoked
    val tests: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
    val knownLimitations: List<String> = emptyList(),
    val rollbackInfo: String?,
    val licence: String?,
    val attribution: String?,
    val provenance: String,
    val importedAtMs: Long = System.currentTimeMillis()
)

/** Activation state of a registry entry. */
enum class ActivationState {
    PROPOSED, QUARANTINED, APPROVED, ENABLED, DISABLED, FAILED, REVOKED
}

/** A registry entry for imported knowledge/skill/plugin/model. */
@Serializable
data class RegistryEntry(
    val entryId: String,
    val type: Classification,
    val name: String,
    val version: Int,
    val state: ActivationState = ActivationState.PROPOSED,
    val manifest: SkillManifest?,
    val sourceUri: String?,
    val sourceChecksum: String?,
    val importedAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val storagePath: String?,
    val knowledgeOnly: Boolean = true // true = reference-only, not executable
)
