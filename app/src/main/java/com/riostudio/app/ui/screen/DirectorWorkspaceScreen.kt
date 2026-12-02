package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Director workspace: RIO's creative brief, story structure, retention map, storyboard,
 * scene list, semantic object list, narration plan, and estimated render requirements.
 * The complete creative blueprint is produced before expensive rendering begins.
 */
@Composable
fun DirectorWorkspaceScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Director Workspace", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "RIO's Executive Producer and specialist departments build the film plan before rendering.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val cards = listOf(
                DirectorCard("Creative brief", "Viewer, purpose, central question, tone, format"),
                DirectorCard("Story structure", "Beginning → progression → escalation → payoff → ending"),
                DirectorCard("Retention map", "Hooks, open loops, payoff timing, pattern changes"),
                DirectorCard("Storyboard", "Beats, scenes, shots, timed plan"),
                DirectorCard("Semantic object list", "Every important noun → visual representation"),
                DirectorCard("Narration plan", "Scene-sized chunks aligned to visuals"),
                DirectorCard("Estimated render", "Workers, effects, storage, time preflight")
            )

            Column(modifier = Modifier.paddingTop(16.dp)) {
                cards.forEach { card ->
                    Card(
                        modifier = Modifier.fillMaxWidth().paddingBottom(8.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
                        ) {
                            Text(text = card.title, style = MaterialTheme.typography.titleMedium)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                            Text(text = card.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Text(
                text = "No shot is rendered until the blueprint is approved. This screen is populated by the director pipeline (Phase 3).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class DirectorCard(val title: String, val subtitle: String)
