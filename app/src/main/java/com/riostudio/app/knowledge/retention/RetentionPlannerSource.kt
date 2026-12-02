package com.riostudio.app.knowledge.retention

import kotlinx.serialization.Serializable

/**
 * Typed contract for the user's RIO Retention Planner source.
 *
 * This is an import-ready interface. The real planner source (supplied later by the user) is
 * read by [RetentionPlannerAdapter], validated by [RetentionImportValidator], and normalized
 * into this versioned, provenance-preserving representation. The original file is never
 * overwritten.
 *
 * Fields marked with `sourceField` map back to the original planner so every rule remains
 * traceable. Test fixtures must be clearly labelled synthetic.
 */
@Serializable
data class RetentionPlannerSource(
    /** Stable id assigned by the adapter on import (not present in the raw source). */
    val importId: String,
    /** Original file name as supplied by the user. */
    val sourceFileName: String,
    /** Original content hash (SHA-256) for change detection. */
    val sourceChecksum: String,
    /** Version stated by the planner author, if any. */
    val plannerVersion: String?,
    /** Human-readable name of the planner. */
    val plannerName: String?,
    /** Import timestamp (epoch ms). */
    val importedAtMs: Long,
    /** Integration state: pending | imported | merged | conflict. */
    val integrationState: String = "pending",
    /** Hooks: opening devices that promise value to the viewer. */
    val hooks: List<RetentionHook> = emptyList(),
    /** Open (curiosity) loops and their planned closure points. */
    val openLoops: List<OpenLoop> = emptyList(),
    /** Payoff timing rules (when payoffs should land relative to beats). */
    val payoffs: List<PayoffRule> = emptyList(),
    /** Pacing / pattern variation guidance by platform. */
    val pacing: PacingGuidance?,
    /** Attention reset / pattern-interrupt guidance. */
    val attentionResets: List<AttentionReset> = emptyList(),
    /** Information density targets per platform/duration. */
    val informationDensity: InformationDensity?,
    /** Platform-specific structures (short-form vs long-form). */
    val platformStructures: List<PlatformStructure> = emptyList(),
    /** CTA / ending logic. */
    val ctaLogic: CtaLogic?,
    /** Retention risks and audience-fatigue warnings. */
    val risks: List<RetentionRisk> = emptyList(),
    /** Raw source text preserved verbatim (for provenance / re-import diff). */
    val rawSource: String?,
    /** Merge conflicts detected against Reference Training Pack / core rules. */
    val conflicts: List<RetentionConflict> = emptyList()
)

@Serializable
data class RetentionHook(
    val id: String,
    val type: String, // promise | question | curiosity | visual | statement
    val description: String,
    val placementSeconds: Double?,
    val sourceField: String?,
    val confidence: Double
)

@Serializable
data class OpenLoop(
    val id: String,
    val question: String,
    val openedAtSeconds: Double?,
    val closedAtSeconds: Double?,
    val sourceField: String?,
    val confidence: Double
)

@Serializable
data class PayoffRule(
    val id: String,
    val trigger: String,
    val placementSeconds: Double?,
    val description: String,
    val sourceField: String?,
    val confidence: Double
)

@Serializable
data class PacingGuidance(
    val shotDurationRangeSeconds: String?,
    val rhythm: String?,
    val patternVariation: String?,
    val sourceField: String?
)

@Serializable
data class AttentionReset(
    val id: String,
    val method: String,
    val placementSeconds: Double?,
    val sourceField: String?,
    val confidence: Double
)

@Serializable
data class InformationDensity(
    val targetPerMinute: Double?,
    val byPlatform: Map<String, Double>?,
    val sourceField: String?
)

@Serializable
data class PlatformStructure(
    val platform: String, // youtube | reel | ...
    val structure: String,
    val durationSeconds: IntRange?,
    val sourceField: String?
)

@Serializable
data class CtaLogic(
    val type: String,
    val placementSeconds: Double?,
    val description: String,
    val sourceField: String?,
    val confidence: Double
)

@Serializable
data class RetentionRisk(
    val id: String,
    val risk: String,
    val guidance: String,
    val sourceField: String?,
    val confidence: Double
)

/** A detected conflict between planner content and another knowledge source. */
@Serializable
data class RetentionConflict(
    val id: String,
    val plannerRuleId: String?,
    val otherSourceId: String?,
    val description: String,
    val resolution: String, // factual_integrity | platform | comprehension | retention | aesthetic | unresolved
    val retainedSource: String,
    val resolvedAtMs: Long?
)

/** Result of an import/merge attempt. */
@Serializable
data class RetentionImportReport(
    val imported: Boolean,
    val importId: String?,
    val plannerName: String?,
    val rulesLoaded: Int,
    val conflicts: List<RetentionConflict>,
    val mergeStatus: String, // success | partial | failed | pending
    val message: String,
    val requiresUserAction: Boolean = false
)
