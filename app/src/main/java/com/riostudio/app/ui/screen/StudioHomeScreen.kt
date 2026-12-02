package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.telemetry.CompactTelemetryIndicator
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Studio home: create a new YouTube film or Reel, resume a project, view recent projects,
 * render queue, and current engine status. The compact network/CPU/RAM indicator is always
 * visible on studio screens.
 */
@Composable
fun StudioHomeScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "RIO Studio", style = androidx.compose.material3.MaterialTheme.typography.displaySmall)
            Text(
                text = "Autonomous AI film-production studio for POCO X6 Pro",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            CompactTelemetryIndicator()

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(16.dp)
            ) {
                items(listOf(
                    StudioHomeAction("New YouTube film", "10–15 min · 1920×1080 · 16:9") {
                        onNavigateToScreen?.invoke(Screen.NewProduction)
                    },
                    StudioHomeAction("New Instagram Reel", "60 s · 1080×1920 · 9:16") {
                        onNavigateToScreen?.invoke(Screen.NewProduction)
                    },
                    StudioHomeAction("Director workspace", "Storyboard, beats, scene graph") {},
                    StudioHomeAction("Render centre", "Queue · progress · pause/resume/cancel") {},
                    StudioHomeAction("Projects", "Recent · autosave · snapshots · history") {},
                    StudioHomeAction("Library", "Domain packs · assets · voices · reference lessons") {},
                    StudioHomeAction("Performance", "CPU · RAM · thermal · storage diagnostics") {},
                    StudioHomeAction("Knowledge & Skills", "Import documents, skills, plugins, models") {}
                )) { action ->
                    Card(
                        modifier = Modifier.fillMaxWidth().paddingBottom(8.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = action.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Text(text = action.subtitle, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { action.onClick() }) {
                                Text(text = "Open")
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class StudioHomeAction(
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)
