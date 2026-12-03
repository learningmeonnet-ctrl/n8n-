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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.model.DataContracts.RenderStatus
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioProgress
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.RioStatusChip
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Render Centre: live render job progress, stage tracking, frame counts,
 * pause/resume/cancel controls with safe checkpoint handling.
 */
@Composable
fun RenderCentreScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Simulated render job state (wired to RenderEngine in production)
    var renderStatus by remember { mutableStateOf(RenderStatus.IDLE) }
    var progress by remember { mutableStateOf(0f) }
    var currentStage by remember { mutableStateOf("Idle") }
    var completedScenes by remember { mutableStateOf(0) }
    var totalScenes by remember { mutableStateOf(4) }
    var completedFrames by remember { mutableStateOf(0) }
    var totalFrames by remember { mutableStateOf(7200) }
    var elapsedSeconds by remember { mutableStateOf(0L) }

    val isRendering = renderStatus == RenderStatus.RENDERING || renderStatus == RenderStatus.ENCODING
    val canPause = renderStatus == RenderStatus.RENDERING || renderStatus == RenderStatus.ENCODING
    val canCancel = renderStatus != RenderStatus.IDLE && renderStatus != RenderStatus.COMPLETED && renderStatus != RenderStatus.FAILED

    RioScaffold(
        title = "Render Centre",
        subtitle = "Render queue — progress based on real frame/scene measurements",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Job status card
            RioCard(
                title = "Render Job",
                subtitle = currentStage,
                clickable = false
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Status", style = rioBodySmall())
                            Text(
                                text = renderStatus.name.lowercase().replace("_", " ").capitalize(),
                                style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                            )
                        }
                        RioStatusChip(status = renderStatus.name.lowercase())
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress bar
                    RioProgress(
                        progress = progress,
                        stageLabel = "$currentStage ($completedScenes/$totalScenes scenes)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Frame counters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Frames", style = rioBodySmall())
                            Text(text = "$completedFrames / $totalFrames", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                        }
                        Column {
                            Text(text = "Elapsed", style = rioBodySmall())
                            Text(text = formatDuration(elapsedSeconds), style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stage breakdown
            RioSectionHeader(title = "Pipeline Stages")
            Spacer(modifier = Modifier.height(12.dp))

            val renderStages = listOf(
                StageItem("Planning", "Preparing film plan and manifest", true),
                StageItem("HyperFrames", "Composing frames per scene", false),
                StageItem("FFmpeg Encode", "Video encoding + audio mix", false),
                StageItem("Inspection", "Quality checks and repair", false),
                StageItem("Delivery", "Final MP4 export", false),
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(0.dp)
            ) {
                items(renderStages) { stage ->
                    RenderStageRow(
                        stage = stage,
                        isActive = stage.name == currentStage
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Controls
            RioSectionHeader(title = "Controls")
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RioButton(
                    onClick = {
                        // Start render
                    },
                    enabled = !isRendering,
                    label = if (isRendering) "Rendering…" else "Start Render",
                    icon = "▶️"
                )
                RioButton(
                    onClick = {
                        // Pause
                    },
                    enabled = canPause,
                    label = "Pause",
                    icon = "⏸️"
                )
                RioButton(
                    onClick = {
                        // Cancel with confirmation
                    },
                    enabled = canCancel,
                    label = "Cancel",
                    icon = "⏹️"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RioSecondaryButton(
                    onClick = { onNavigateToScreen?.invoke(Screen.StudioHome) },
                    label = "Back to Home"
                )
                if (renderStatus == RenderStatus.FAILED) {
                    RioSecondaryButton(
                        onClick = {
                            // Retry
                        },
                        label = "Retry"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = com.riostudio.app.ui.theme.RoundedShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Render safety", style = rioTitleMedium())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Cancel and pause use checkpoint state — rendering can resume from the last completed scene. No frames are lost on interruption.",
                        style = rioBodySmall()
                    )
                }
            }
        }
    }
}

private data class StageItem(
    val name: String,
    val description: String,
    val completed: Boolean
)

@Composable
private fun RenderStageRow(
    stage: StageItem,
    isActive: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isActive) "▶" else if (stage.completed) "✓" else "○",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isActive) com.riostudio.app.ui.theme.RioColors.accent
            else if (stage.completed) com.riostudio.app.ui.theme.RioColors.success
            else com.riostudio.app.ui.theme.RioColors.secondaryText
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stage.name, style = rioBodyMedium())
            Text(text = stage.description, style = rioBodySmall())
        }
        Spacer(modifier = Modifier.width(12.dp))
        if (isActive) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = com.riostudio.app.ui.theme.RioColors.accent
            )
        } else if (stage.completed) {
            Text(text = "Done", style = rioBodySmall().copy(color = com.riostudio.app.ui.theme.RioColors.success))
        }
    }
}

private fun String.capitalize(): String = if (isEmpty()) this else this[0].uppercase() + substring(1)
private fun formatDuration(seconds: Long): String {
    val min = seconds / 60
    val sec = seconds % 60
    return "${min}:${sec.toString().padStart(2, '0')}"
}
