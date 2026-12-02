package com.riostudio.app.knowledge.retention

/**
 * Schema validation and migration for imported Retention Planner sources.
 *
 * The validator never rewrites the original document. It returns a normalized source plus a
 * validity flag and error message so the import flow can decide whether to proceed.
 */
object RetentionImportValidator {

    data class ValidationResult(
        val valid: Boolean,
        val error: String?,
        val normalizedSource: RetentionPlannerSource
    )

    fun validate(source: RetentionPlannerSource): ValidationResult {
        // Required identity fields must be present after normalization.
        if (source.importId.isBlank()) {
            return ValidationResult(false, "Missing import id", source)
        }
        if (source.sourceFileName.isBlank()) {
            return ValidationResult(false, "Missing source file name", source)
        }
        if (source.sourceChecksum.isBlank()) {
            return ValidationResult(false, "Missing source checksum", source)
        }

        // Migration hook: if a future schema version arrives, migrate here while preserving raw.
        val migrated = migrateIfNeeded(source)

        return ValidationResult(true, null, migrated)
    }

    private fun migrateIfNeeded(source: RetentionPlannerSource): RetentionPlannerSource {
        // Schema v1 is the current contract. Future versions add fields here with defaults.
        return source.copy(integrationState = source.integrationState.takeIf { it.isNotEmpty() } ?: "imported")
    }
}
