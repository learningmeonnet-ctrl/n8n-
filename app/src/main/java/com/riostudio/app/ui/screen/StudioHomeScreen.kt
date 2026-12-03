package com.riostudio.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riostudio.app.telemetry.CompactTelemetryIndicator
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioColors
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.RioStatusChip
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Studio home: professional landing page with quick actions, recent projects,
 * render queue status, and live telemetry indicator.
 */
@Composable
fun StudioHomeScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    RioScaffold(
        title = "RIO Studio",
        subtitle = "Autonomous AI film-production studio",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Welcome / status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Welcome back", style = rioBodySmall())
                    Text(text = "POCO X6 Pro · 12 GB RAM", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                }
                RioStatusChip(status = "online", modifier = Modifier)
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Quick actions section
            RioSectionHeader(title = "Quick Start")
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(0.dp)
            ) {
                items(
                    listOf(
                        HomeAction(
                            id = "new_youtube",
                            title = "New YouTube Film",
                            subtitle = "10–15 min · 1920×1080 · 16:9",
                            icon = "🎬",
                            color = RioColors.accent
                        ) {
                            onNavigateToScreen?.invoke(Screen.NewProduction)
                        },
                        HomeAction(
                            id = "new_reel",
                            title = "New Instagram Reel",
                            subtitle = "60 s · 1080×1920 · 9:16",
                            icon = "📱",
                            color = RioColors.accent
                        ) {
                            onNavigateToScreen?.invoke(Screen.NewProduction)
                        },
                        HomeAction(
                            id = "director_workspace",
                            title = "Director Workspace",
                            subtitle = "Storyboard, beats, scene graph",
                            icon = "🎬",
                            color = RioColors.warning
                        ) {
                            onNavigateToScreen?.invoke(Screen.DirectorWorkspace)
                        },
                        HomeAction(
                            id = "render_centre",
                            title = "Render Centre",
                            subtitle = "Queue · progress · pause/resume/cancel",
                            icon = "⏯️",
                            color = RioColors.success
                        ) {
                            onNavigateToScreen?.invoke(Screen.RenderCentre)
                        },
                    )
                ) { action ->
                    RioCard(
                        title = action.title,
                        subtitle = action.subtitle,
                        clickable = true,
                        onClick = action.onClick,
                        modifier = Modifier.paddingBottom(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = action.icon, style = MaterialTheme.typography.displayLarge)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recent projects section
            RioSectionHeader(title = "Recent Projects")
            Spacer(modifier = Modifier.height(12.dp))

            RioEmptyState(
                icon = "📂",
                title = "No recent projects",
                description = "Create your first production to get started. RIO will research, plan, storyboard, narrate, render and export your film.",
                actionLabel = "Create New Production",
                onAction = { onNavigateToScreen?.invoke(Screen.NewProduction) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Render queue status
            RioSectionHeader(title = "Render Queue")
            Spacer(modifier = Modifier.height(12.dp))

            RioEmptyState(
                icon = "⏳",
                title = "No active renders",
                description = "Render jobs appear here once you approve a film plan and start encoding.",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class HomeAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val color: Color,
    val onClick: () -> Unit
)
