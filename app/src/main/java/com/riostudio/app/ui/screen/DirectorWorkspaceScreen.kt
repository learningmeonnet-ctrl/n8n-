package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.director.ProductionStage
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.RioStatusChip
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Director Workspace: shows the production pipeline stages, current state,
 * and lets the user approve the film plan before rendering begins.
 */
@Composable
fun DirectorWorkspaceScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Pipeline stages with descriptions
    val stages = listOf(
        PipelineStageItem(
            id = "input",
            name = "Input Brief",
            description = "Topic, script, platform, duration",
            status = "completed"
        ),
        PipelineStageItem(
            id = "research",
            name = "Research",
            description = "Sources, facts, credibility check",
            status = "pending"
        ),
        PipelineStageItem(
            id = "creative",
            name = "Creative Intelligence",
            description = "Narrative arc, tone, style",
            status = "pending"
        ),
        PipelineStageItem(
            id = "director_plan",
            name = "Director Plan",
            description = "Beats, retention map, structure",
            status = "pending"
        ),
        PipelineStageItem(
            id = "visual_plan",
            name = "Visual Plan",
            description = "Scenes, shots, camera, composition",
            status = "pending"
        ),
        PipelineStageItem(
            id = "storyboard",
            name = "Storyboard",
            description = "Shot list, timing, transitions",
            status = "pending"
        ),
        PipelineStageItem(
            id = "narration_audio",
            name = "Narration & Audio",
            description = "Kokoro voice generation, captions",
            status = "pending"
        ),
        PipelineStageItem(
            id = "hyperframes_render",
            name = "HyperFrames Render",
            description = "Frame composition via HyperFrames",
            status = "pending"
        ),
        PipelineStageItem(
            id = "ffmpeg_encode",
            name = "FFmpeg Encode",
            description = "Video encoding + audio mix",
            status = "pending"
        ),
        PipelineStageItem(
            id = "inspection",
            name = "Inspection & Repair",
            description = "Quality checks, targeted fixes",
            status = "pending"
        ),
        PipelineStageItem(
            id = "delivery",
            name = "Delivery",
            description = "Final MP4 export, file management",
            status = "pending"
        )
    )

    RioScaffold(
        title = "Director Workspace",
        subtitle = "Production pipeline stages — approve the plan before rendering",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Pipeline stage timeline
            RioSectionHeader(title = "Production Pipeline")
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stages.forEachIndexed { index, stage ->
                    PipelineStageRow(
                        stage = stage,
                        isActive = index == 1, // Research is next
                        isCompleted = index == 0,
                        onClick = { /* navigate to stage detail */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Current status summary
            RioCard(
                title = "Current Status",
                subtitle = "Waiting for production to start",
                clickable = false
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Stage", style = rioBodySmall())
                            Text(text = "Input Brief", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                        }
                        RioStatusChip(status = "completed")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Next stage", style = rioBodySmall())
                            Text(text = "Research", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                        }
                        RioStatusChip(status = "pending")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Production controls
            RioSectionHeader(title = "Production Controls")
            Spacer(modifier = Modifier.height(12.dp))

            RioButton(
                onClick = {
                    // Start the Executive Producer pipeline
                    onNavigateToScreen?.invoke(Screen.RenderCentre)
                },
                enabled = true,
                label = "Start Production",
                icon = "▶️"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RioSecondaryButton(
                    onClick = { onNavigateToScreen?.invoke(Screen.StudioHome) },
                    label = "Back to Home"
                )
                RioSecondaryButton(
                    onClick = { onNavigateToScreen?.invoke(Screen.NewProduction) },
                    label = "New Production"
                )
            }
        }
    }
}

private data class PipelineStageItem(
    val id: String,
    val name: String,
    val description: String,
    val status: String
)

@Composable
private fun PipelineStageRow(
    stage: PipelineStageItem,
    isActive: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val chipStatus = if (isCompleted) "completed" else if (isActive) "active" else "pending"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Stage number / indicator
        Text(
            text = if (isCompleted) "✓" else if (isActive) "▶" else "○",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isCompleted) com.riostudio.app.ui.theme.RioColors.success
            else if (isActive) com.riostudio.app.ui.theme.RioColors.accent
            else com.riostudio.app.ui.theme.RioColors.secondaryText
        )
        Spacer(modifier = Modifier.width(12.dp))

        // Stage details
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stage.name, style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium))
            Text(text = stage.description, style = rioBodySmall())
        }

        Spacer(modifier = Modifier.width(12.dp))

        RioStatusChip(status = chipStatus, modifier = Modifier)
    }
}
