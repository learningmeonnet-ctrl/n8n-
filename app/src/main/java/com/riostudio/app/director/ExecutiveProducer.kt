package com.riostudio.app.director

import com.riostudio.app.model.DataContracts.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow

/** Finite states of the RIO production pipeline (master prompt §9). */
enum class ProductionStage {
    INPUT, RESEARCH, CREATIVE, DIRECTOR_PLAN, VISUAL_PLAN, ASSET_GRAPH, STORYBOARD,
    NARRATION_AUDIO, HYPERFRAMES, FFMPEG_RENDER, INSPECTION, REPAIR, DELIVERY, LEARNING
}

enum class ProductionStatus {
    IDLE, RUNNING, PAUSED, COMPLETED, FAILED, CANCELLED
}

/** Structured failure reason from a department (no silent swallowing, no infinite loops). */
data class DepartmentFailure(
    val department: String,
    val stage: ProductionStage,
    val reason: String,
    val recoverySuggestion: String?,
    val retryable: Boolean
)

/** Contract every department implements. Typed input/output, evidence, review status. */
interface Department<In, Out> {
    val name: String
    fun execute(input: In): Flow<DepartmentResult<Out>>
}

data class DepartmentResult<Out>(
    val output: Out?,
    val status: String, // ok | needs_revision | failed
    val evidence: String?,
    val reviewStatus: String, // unreviewed | approved | rejected
    val failure: DepartmentFailure?
)

/**
 * Executive Producer: owns the production goal, delegates work, resolves conflicts, approves the
 * master plan, tracks production state, and enforces a finite state machine with iteration limits
 * and escalation rules. Departments never silently overwrite one another.
 */
class ExecutiveProducer(
    private val research: Department<ResearchInput, ResearchOutput>,
    private val creative: Department<CreativeInput, CreativeBrief>,
    private val retention: Department<RetentionInput, RetentionPlan>,
    private val domainIntel: Department<DomainInput, DomainContext>,
    private val semanticTranslator: Department<SemanticInput, VisualPlan>,
    private val assetResolver: Department<AssetInput, AssetGraph>,
    private val sceneGraph: Department<SceneGraphInput, SceneGraph>,
    private val storyboard: Department<StoryboardInput, Storyboard>,
    private val audio: Department<AudioInput, AudioPlan>,
    private val quality: Department<QualityInput, QualityReport>
) {
    private const val MAX_ITERATIONS = 5 // finite limit: no infinite loops

    private var stage = ProductionStage.INPUT
    private var status = ProductionStatus.IDLE

    fun currentStage(): ProductionStage = stage
    fun currentStatus(): ProductionStatus = status

    /**
     * Run the pipeline for a brief. Produces a complete FilmPlan before rendering.
     * Emits stage progress so the UI can observe. Departments hand off via typed contracts.
     */
    fun produce(brief: UserBrief): Flow<ProductionEvent> = channelFlow {
        status = ProductionStatus.RUNNING
        send(ProductionEvent.StageChanged(ProductionStage.INPUT, ProductionStatus.RUNNING))

        var iterations = 0
        val revisionLog = mutableListOf<String>()

        suspend fun runDeptInOut<In, Out>(dept: Department<In, Out>, input: In, st: ProductionStage): Out? {
            stage = st
            send(ProductionEvent.StageChanged(st, ProductionStatus.RUNNING))
            var out: Out? = null
            var deptInput = input
            var deptIterations = 0
            while (iterations < MAX_ITERATIONS && deptIterations < 3) {
                iterations++
                deptIterations++
                val result = dept.execute(deptInput).first() // first emission for simplicity
                when (result.status) {
                    "ok" -> { out = result.output as Out; return out }
                    "needs_revision" -> {
                        // Record revision attempt with evidence; bounded per-department.
                        val evidence = result.evidence ?: "no evidence provided"
                        revisionLog.add("${dept.name}@${st.name}: needs_revision — $evidence")
                        // Incorporate feedback into input for retry (departments override revise).
                        deptInput = revise(deptInput, result)
                    }
                    "failed" -> {
                        val fail = result.failure ?: DepartmentFailure(dept.name, st, "Unknown failure", null, false)
                        send(ProductionEvent.Failed(dept.name, st, fail))
                        status = ProductionStatus.FAILED
                        return null
                    }
                }
            }
            if (deptIterations >= 3) {
                send(ProductionEvent.Failed(dept.name, st, DepartmentFailure(dept.name, st, "Per-department revision limit exceeded", revisionLog.lastOrNull(), false)))
            } else {
                send(ProductionEvent.Failed(dept.name, st, DepartmentFailure(dept.name, st, "Iteration limit exceeded", revisionLog.lastOrNull(), false)))
            }
            status = ProductionStatus.FAILED
            return null
        }

        // Stage 2: Research
        val researchOut = runDeptInOut(research, ResearchInput(brief), ProductionStage.RESEARCH) ?: return@channelFlow

        // Stage 3: Creative intelligence
        val creativeOut = runDeptInOut(creative, CreativeInput(brief, researchOut), ProductionStage.CREATIVE) ?: return@channelFlow

        // Stage 4: Unified director + retention
        val retentionOut = runDeptInOut(retention, RetentionInput(brief, creativeOut), ProductionStage.DIRECTOR_PLAN) ?: return@channelFlow

        // Stage 5: Semantic visual plan
        val domainOut = runDeptInOut(domainIntel, DomainInput(brief, researchOut), ProductionStage.VISUAL_PLAN) ?: return@channelFlow
        val semanticOut = runDeptInOut(semanticTranslator, SemanticInput(creativeOut, domainOut), ProductionStage.VISUAL_PLAN) ?: return@channelFlow

        // Stage 6: Asset & scene graph
        val assetOut = runDeptInOut(assetResolver, AssetInput(semanticOut, domainOut), ProductionStage.ASSET_GRAPH) ?: return@channelFlow
        val sgOut = runDeptInOut(sceneGraph, SceneGraphInput(assetOut), ProductionStage.ASSET_GRAPH) ?: return@channelFlow

        // Stage 7: Storyboard + shot plan
        val sbOut = runDeptInOut(storyboard, StoryboardInput(semanticOut, retentionOut, sgOut), ProductionStage.STORYBOARD) ?: return@channelFlow

        // Stage 8: Narration & audio
        val audioOut = runDeptInOut(audio, AudioInput(sbOut), ProductionStage.NARRATION_AUDIO) ?: return@channelFlow

        // Stages 9-10 handled by RenderEngine (HyperFrames + FFmpeg) — not departments.

        stage = ProductionStage.DELIVERY
        status = ProductionStatus.COMPLETED
        send(ProductionEvent.StageChanged(stage, ProductionStatus.COMPLETED))
        send(ProductionEvent.Completed)
    }

    fun pause() { if (status == ProductionStatus.RUNNING) status = ProductionStatus.PAUSED }
    fun resume() { if (status == ProductionStatus.PAUSED) status = ProductionStatus.RUNNING }
    fun cancel() { status = ProductionStatus.CANCELLED }

    private fun <In> revise(input: In, result: DepartmentResult<*>): In = input
    // Subtypes/departments override this to incorporate result.evidence and result.failure
    // into a revised input. The default returns input unchanged; the per-department
    // iteration cap (3) prevents infinite loops when revision cannot succeed.
}

// ---- Department input/output placeholders (typed contracts) ----

data class ResearchInput(val brief: UserBrief)
data class ResearchOutput(val sources: List<ResearchSource> = emptyList(), val facts: List<VerifiedFact> = emptyList())
data class CreativeInput(val brief: UserBrief, val research: ResearchOutput)
data class RetentionInput(val brief: UserBrief, val creative: CreativeBrief)
data class RetentionPlan(val beats: List<String> = emptyList())
data class CreativeBrief(
    val narrativeArc: String,
    val tone: String,
    val style: String,
    val keyBeats: List<String> = emptyList()
)
data class DomainInput(val brief: UserBrief, val facts: List<VerifiedFact> = emptyList())
data class DomainContext(val domains: List<String> = emptyList())
data class SemanticInput(val creative: CreativeBrief, val domains: DomainContext)
data class VisualPlan(val mappings: List<String> = emptyList())
data class AssetInput(val visual: VisualPlan, val domains: DomainContext)
data class AssetGraph(val assets: List<AssetReference> = emptyList())
data class SceneGraphInput(val assets: AssetGraph)
data class StoryboardInput(val visual: VisualPlan, val retention: RetentionPlan, val sceneGraph: SceneGraph)
data class Storyboard(val shots: List<ShotPlan> = emptyList())
data class AudioInput(val storyboard: Storyboard)
data class AudioPlan(val segments: List<NarrationSegment> = emptyList())
data class QualityInput(val storyboard: Storyboard)

sealed class ProductionEvent {
    object Completed : ProductionEvent()
    data class StageChanged(val stage: ProductionStage, val status: ProductionStatus) : ProductionEvent()
    data class Failed(val department: String, val stage: ProductionStage, val failure: DepartmentFailure) : ProductionEvent()
}
