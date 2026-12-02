package com.riostudio.app.model

import kotlinx.serialization.Serializable

/**
 * Versioned, typed contracts between RIO departments. Every generated ID is stable within a
 * project and every source record carries provenance. Schemas are versioned with migrations.
 */

const val SCHEMA_VERSION = 1

// =======================================================================
// Platform & brief
// =======================================================================

@Serializable
data class PlatformProfile(
    val id: String, // "youtube" | "reel"
    val name: String,
    val canvasWidth: Int,
    val canvasHeight: Int,
    val aspectRatio: String, // "16:9" | "9:16"
    val defaultFps: Int,
    val targetDurationSeconds: IntRange,
    val preferredCodec: String = "avc1", // H.264
    val preferredAudioCodec: String = "mp4a.40.2", // AAC
    val defaultBitrateKbps: Int = 8000
) {
    companion object {
        val YouTube = PlatformProfile(
            id = "youtube",
            name = "YouTube Film",
            canvasWidth = 1920,
            canvasHeight = 1080,
            aspectRatio = "16:9",
            defaultFps = 30,
            targetDurationSeconds = 600..900 // 10-15 min
        )
        val Reel = PlatformProfile(
            id = "reel",
            name = "Instagram Reel",
            canvasWidth = 1080,
            canvasHeight = 1920,
            aspectRatio = "9:16",
            defaultFps = 30,
            targetDurationSeconds = 55..65 // ~60s
        )
    }
}

@Serializable
data class UserBrief(
    val id: String,
    val topic: String,
    val script: String? = null,
    val referenceUrls: List<String> = emptyList(),
    val referenceFiles: List<String> = emptyList(), // local file URIs
    val platform: PlatformProfile,
    val language: String = "en",
    val targetDurationSeconds: Int,
    val visualStylePreference: String? = null, // user hint, not a mandate
    val outputQuality: String = "high", // draft | balanced | high
    val voiceProfile: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val assumptions: List<String> = emptyList() // missing details inferred cautiously
)

// =======================================================================
// Research & fact model
// =======================================================================

@Serializable
data class ResearchSource(
    val id: String,
    val title: String,
    val url: String?,
    val type: String, // web | document | domain_pack | reference_pack
    val retrievedAtMs: Long,
    val credibility: String, // high | medium | low | unverified
    val provenance: String
)

@Serializable
data class VerifiedFact(
    val id: String,
    val claim: String,
    val confidence: Double, // 0..1
    val sources: List<String>, // source ids
    val status: String, // verified | uncertain | disputed | interpretation | metaphor
    val domain: String?
)

// =======================================================================
// Director knowledge & retention
// =======================================================================

@Serializable
data class RetentionRule(
    val id: String,
    val condition: String,
    val recommendedAction: String,
    val reason: String,
    val sourceReference: String, // reference-training-pack | retention-planner | learned
    val evidence: String?,
    val confidence: Double,
    val exceptions: String?,
    val validationStatus: String // proposed | validated | rejected
)

@Serializable
data class DirectorKnowledgeRecord(
    val id: String,
    val title: String,
    val category: String, // film_grammar | retention | domain | visual_metaphor | motion | editing
    val source: String, // reference-training-pack | retention-planner | domain-pack | learned
    val content: String,
    val confidence: Double,
    val provenance: String,
    val version: Int = 1
)

// =======================================================================
// Domain pack
// =======================================================================

@Serializable
data class DomainPack(
    val id: String,
    val name: String,
    val version: Int,
    val category: String,
    val provenance: String,
    val license: String?,
    val confidence: Double,
    val lastReviewedAtMs: Long,
    val entities: List<DomainEntity> = emptyList(),
    val relations: List<DomainRelation> = emptyList(),
    val visualOntology: String? = null
)

@Serializable
data class DomainEntity(
    val id: String,
    val canonicalName: String,
    val aliases: List<String> = emptyList(),
    val semanticCategory: String,
    val visualAttributes: List<String> = emptyList(),
    val scaleOrProportion: String?,
    val function: String?,
    val allowedTransformations: List<String> = emptyList(),
    val forbiddenSubstitutions: List<String> = emptyList(),
    val evidence: String?,
    val confidence: Double
)

@Serializable
data class DomainRelation(
    val id: String,
    val subjectEntityId: String,
    val predicate: String,
    val objectEntityId: String,
    val confidence: Double
)

// =======================================================================
// Film plan
// =======================================================================

@Serializable
data class FilmPlan(
    val id: String,
    val projectId: String,
    val platform: PlatformProfile,
    val creativeBrief: String,
    val narrativeArc: String,
    val beats: List<StoryBeat> = emptyList(),
    val totalEstimatedSeconds: Int = 0,
    val styleProfile: String? = null,
    val reasoning: String? = null, // creative decision report: why this style/structure/pacing
    val domainsUsed: List<String> = emptyList(),
    val retentionRulesApplied: List<String> = emptyList(),
    val knowledgeUsed: List<String> = emptyList(), // imported skill/knowledge ids that influenced this plan
    val version: Int = 1,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class StoryBeat(
    val id: String,
    val name: String,
    val function: String, // hook | setup | reveal | explanation | proof | payoff | cta | ...
    val startSecond: Double,
    val endSecond: Double,
    val viewerTakeaway: String,
    val narrationPurpose: String?,
    val retentionPurpose: String?,
    val visualPurpose: String?,
    val scenes: List<ScenePlan> = emptyList(),
    val visualMetaphorLevel: String = "literal" // literal | diagrammatic | symbolic
)

// =======================================================================
// Scene & shot
// =======================================================================

@Serializable
data class ScenePlan(
    val id: String,
    val beatId: String,
    val environment: String?,
    val lighting: String?,
    val materials: List<String> = emptyList(),
    val palette: List<String> = emptyList(),
    val shots: List<ShotPlan> = emptyList(),
    val sceneGraph: SceneGraph? = null
)

@Serializable
data class ShotPlan(
    val id: String,
    val sceneId: String,
    val beatId: String,
    val startFrame: Int,
    val endFrameExclusive: Int,
    val durationSeconds: Double,
    val purpose: String?,
    val viewerTakeaway: String?,
    val shotSize: String?,
    val cameraAngle: String?,
    val cameraMovement: String?,
    val composition: String?,
    val subjectObjectIds: List<String> = emptyList(),
    val foreground: String? = null,
    val midground: String? = null,
    val background: String? = null,
    val lighting: String? = null,
    val narrationSegmentId: String?,
    val captionSegmentId: String?,
    val soundPlan: String?,
    val transitionIn: String?,
    val transitionOut: String?,
    val continuityRequirements: List<String> = emptyList(),
    val qualityChecks: List<String> = emptyList()
)

@Serializable
data class SceneGraph(
    val sceneId: String,
    val objects: List<SceneObject> = emptyList(),
    val relationships: List<SceneRelationship> = emptyList()
)

@Serializable
data class SceneObject(
    val id: String,
    val canonicalName: String,
    val semanticRole: String, // literal_object | diagram | metaphor | ui | icon | environment | character
    val appearance: String?,
    val material: String?,
    val scale: String?,
    val position: String?,
    val parentId: String?,
    val allowedTransformations: List<String> = emptyList(),
    val continuityConstraints: List<String> = emptyList()
)

@Serializable
data class SceneRelationship(
    val subjectId: String,
    val predicate: String,
    val objectId: String
)

// =======================================================================
// Narration & audio
// =======================================================================

@Serializable
data class NarrationSegment(
    val id: String,
    val sceneId: String,
    val beatId: String,
    val text: String,
    val estimatedSeconds: Double,
    val actualSeconds: Double? = null, // measured after Kokoro generation
    val voice: String,
    val speed: Double = 1.0,
    val pronunciationNotes: List<String> = emptyList(),
    val audioFileUri: String?,
    val captionSegmentId: String?
)

@Serializable
data class CaptionSegment(
    val id: String,
    val narrationSegmentId: String,
    val text: String,
    val startSecond: Double,
    val endSecond: Double,
    val position: String = "lower", // lower | center | ...
    val scale: Double = 1.0,
    val safeZone: Boolean = true
)

@Serializable
data class AudioEvent(
    val id: String,
    val type: String, // narration | music | sfx | ambience | silence
    val startSecond: Double,
    val endSecond: Double,
    val fileUri: String?,
    val volumeDb: Double = 0.0,
    val duckUnderNarration: Boolean = false
)

// =======================================================================
// Rendering
// =======================================================================

enum class RenderStatus {
    QUEUED, PLANNING, RENDERING, ENCODING, INSPECTING, REPAIRING,
    COMPLETED, FAILED, CANCELLED, PAUSED
}

@Serializable
data class RenderJob(
    val id: String,
    val projectId: String,
    val filmPlanId: String,
    val status: RenderStatus = RenderStatus.QUEUED,
    val currentStage: String = "",
    val completedScenes: Int = 0,
    val totalScenes: Int = 0,
    val completedFrames: Int = 0,
    val totalFrames: Int = 0,
    val elapsedSeconds: Long = 0,
    val estimatedRemainingSeconds: Long? = null, // only when based on real measurements
    val outputUri: String?,
    val checkpointUri: String?,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class RenderCheckpoint(
    val jobId: String,
    val stage: String,
    val sceneId: String?,
    val frame: Int,
    val timestampMs: Long,
    val stateJson: String // serialized render state for safe resume
)

// =======================================================================
// Quality
// =======================================================================

@Serializable
data class QualityCheck(
    val id: String,
    val gate: String, // truth | script_coverage | semantic_accuracy | continuity | camera | motion | editing | typography | audio | render
    val passed: Boolean,
    val severity: String, // info | warning | error
    val detail: String,
    val timestampSeconds: Double?,
    val evidence: String?
)

@Serializable
data class QualityReport(
    val projectId: String,
    val renderJobId: String,
    val overallPassed: Boolean,
    val checks: List<QualityCheck> = emptyList(),
    val scorecard: QualityScorecard,
    val repairs: List<RepairTask> = emptyList(),
    val generatedAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class QualityScorecard(
    val factualAccuracy: Double?,
    val semanticVisualAccuracy: Double?,
    val storyCoverage: Double?,
    val continuity: Double?,
    val motion: Double?,
    val readability: Double?,
    val audio: Double?,
    val exportIntegrity: Double?
)

@Serializable
data class RepairTask(
    val id: String,
    val target: String, // scene | asset | camera_path | caption | audio_segment | transition
    val targetId: String,
    val reason: String,
    val status: String, // pending | in_progress | done | failed
    val rerenderRequired: Boolean = true
)

// =======================================================================
// Project
// =======================================================================

@Serializable
data class ProductionProject(
    val id: String,
    val name: String,
    val brief: UserBrief,
    val filmPlan: FilmPlan?,
    val renderJob: RenderJob?,
    val qualityReport: QualityReport?,
    val domainsLoaded: List<String> = emptyList(),
    val referencePackVersion: String?,
    val retentionPlannerVersion: String?,
    val retentionImportState: String = "pending", // pending | imported | merged | conflict
    val sourceLedger: List<ResearchSource> = emptyList(),
    val verifiedFacts: List<VerifiedFact> = emptyList(),
    val narrationSegments: List<NarrationSegment> = emptyList(),
    val captionSegments: List<CaptionSegment> = emptyList(),
    val assets: List<AssetReference> = emptyList(),
    val version: Int = 1,
    val updatedAtMs: Long = System.currentTimeMillis(),
    val snapshotId: String? = null
)

@Serializable
data class AssetReference(
    val id: String,
    val canonicalName: String,
    val type: String, // image | video | audio | font | model | 3d
    val uri: String,
    val provenance: String?,
    val license: String?,
    val domain: String?,
    val semanticRole: String?,
    val confidence: Double = 1.0
)

// =======================================================================
// HyperFrames composition manifest
// =======================================================================

@Serializable
data class HyperFramesCompositionManifest(
    val id: String,
    val projectId: String,
    val canvasWidth: Int,
    val canvasHeight: Int,
    val fps: Int,
    val durationSeconds: Double,
    val scenes: List<CompositionScene> = emptyList(),
    val assets: List<CompositionAsset> = emptyList(),
    val captions: List<CompositionCaption> = emptyList(),
    val audio: List<CompositionAudio> = emptyList(),
    val transitions: List<CompositionTransition> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class CompositionScene(
    val id: String,
    val startSecond: Double,
    val endSecond: Double,
    val shots: List<CompositionShot> = emptyList()
)

@Serializable
data class CompositionShot(
    val id: String,
    val startFrame: Int,
    val endFrameExclusive: Int,
    val htmlTemplate: String?,
    val css: String?,
    val javascript: String?,
    val deterministic: Boolean = true
)

@Serializable
data class CompositionAsset(
    val id: String,
    val uri: String,
    val type: String
)

@Serializable
data class CompositionCaption(
    val id: String,
    val text: String,
    val startSecond: Double,
    val endSecond: Double,
    val position: String = "lower"
)

@Serializable
data class CompositionAudio(
    val id: String,
    val uri: String,
    val type: String, // narration | music | sfx
    val startSecond: Double,
    val volumeDb: Double = 0.0
)

@Serializable
data class CompositionTransition(
    val id: String,
    val fromShotId: String,
    val toShotId: String,
    val type: String, // cut | fade | dissolve | match_cut | graphic_transition
    val atSecond: Double
)
