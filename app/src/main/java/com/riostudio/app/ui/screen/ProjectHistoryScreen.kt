package com.riostudio.app.ui.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.model.DataContracts.ProductionProject
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioListItem
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.RioStatusChip
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Project History: version snapshots, checkpoints, restore, duplicate project,
 * export history, cleanup.
 */
@Composable
fun ProjectHistoryScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Sample projects - in production these come from Room/database
    val projects = remember {
        listOf(
            ProjectItem(
                id = "proj_1",
                name = "Car Engine Explainer",
                topic = "How a four-stroke engine works",
                platform = "YouTube · 16:9",
                updatedAt = "2 hours ago",
                status = "completed",
                duration = "11:30"
            ),
            ProjectItem(
                id = "proj_2",
                name = "Quantum Computing Intro",
                topic = "Qubits and superposition explained",
                platform = "Reel · 9:16",
                updatedAt = "1 day ago",
                status = "rendering",
                duration = "58 s"
            ),
            ProjectItem(
                id = "proj_3",
                name = "Photosynthesis Overview",
                topic = "How plants convert light to energy",
                platform = "YouTube · 16:9",
                updatedAt = "3 days ago",
                status = "draft",
                duration = "—"
            )
        )
    }

    RioScaffold(
        title = "Project History",
        subtitle = "Version snapshots, checkpoints, restore, export history",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            RioSectionHeader(title = "Projects")
            Spacer(modifier = Modifier.height(12.dp))

            if (projects.isEmpty()) {
                RioEmptyStateHistory(
                    icon = "📂",
                    title = "No projects yet",
                    description = "Create your first production from Studio Home.",
                    actionLabel = "Create New Production",
                    onAction = { onNavigateToScreen?.invoke(Screen.NewProduction) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.lazy.PaddingValues(0.dp)
                ) {
                    items(projects) { project ->
                        RioCard(
                            title = project.name,
                            subtitle = project.topic,
                            clickable = true,
                            onClick = { /* open project detail */ },
                            modifier = Modifier.paddingBottom(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = project.platform, style = rioBodySmall())
                                        Text(text = "Updated ${project.updatedAt}", style = rioBodySmall())
                                    }
                                    RioStatusChip(status = project.status, modifier = Modifier)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Duration: ${project.duration}", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                                    Row(
                                        modifier = Modifier,
                                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                                    ) {
                                        RioSecondaryAction(
                                            label = "Open",
                                            onClick = { /* open project */ }
                                        )
                                        RioSecondaryAction(
                                            label = "Duplicate",
                                            onClick = { /* duplicate project */ }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            RioSectionHeader(title = "Maintenance")
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                RioButton(
                    onClick = { /* cleanup old checkpoints */ },
                    label = "Clean Up Old Checkpoints",
                    icon = "🗑️"
                )
                RioButton(
                    onClick = { /* export history */ },
                    label = "Export History",
                    icon = "📤"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            RioSecondaryButton(
                onClick = { onNavigateToScreen?.invoke(Screen.StudioHome) },
                label = "Back to Home"
            )
        }
    }
}

private data class ProjectItem(
    val id: String,
    val name: String,
    val topic: String,
    val platform: String,
    val updatedAt: String,
    val status: String,
    val duration: String
)

@Composable
private fun RioSecondaryAction(
    label: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
            contentColor = com.riostudio.app.ui.theme.RioColors.accent
        )
    ) {
        Text(text = label, style = rioBodySmall().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium))
    }
}

@Composable
private fun RioEmptyStateHistory(
    icon: String,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = icon, style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, style = rioTitleLarge())
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = description, style = rioBodySmall(), textAlign = androidx.compose.ui.text.TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        RioButton(onClick = onAction, label = actionLabel, modifier = Modifier.width(200.dp))
    }
}
