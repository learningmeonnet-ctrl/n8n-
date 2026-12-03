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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioListItem
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Preview / Edit workspace: inspect a shot, scene, audio segment, caption or transition;
 * apply targeted corrections without forcing a whole-film re-render.
 */
@Composable
fun PreviewEditScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedItem by remember { mutableStateOf<String?>(null) }

    val editableItems = listOf(
        EditItem(
            id = "scene_1",
            title = "Scene 1: Introduction",
            subtitle = "00:00 – 00:12 · 3 shots",
            type = "scene",
            status = "approved"
        ),
        EditItem(
            id = "shot_3",
            title = "Shot 3: Close-up",
            subtitle = "00:05 – 00:08 · camera movement",
            type = "shot",
            status = "needs_review"
        ),
        EditItem(
            id = "narration_2",
            title = "Narration Segment 2",
            subtitle = "00:08 – 00:14 · 6.2s audio",
            type = "narration",
            status = "generated"
        ),
        EditItem(
            id = "caption_1",
            title = "Caption Segment 1",
            subtitle = "00:00 – 00:03 · lower third",
            type = "caption",
            status = "synced"
        ),
        EditItem(
            id = "transition_1",
            title = "Transition: Cut to Scene 2",
            subtitle = "00:12 · match cut",
            type = "transition",
            status = "approved"
        ),
    )

    RioScaffold(
        title = "Preview / Edit",
        subtitle = "Inspect and apply targeted corrections without full re-render",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Item list
            RioSectionHeader(title = "Editable Elements")
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(0.dp)
            ) {
                items(editableItems) { item ->
                    RioListItem(
                        leading = when (item.type) {
                            "scene" -> "🎬"
                            "shot" -> "🎥"
                            "narration" -> "🎙️"
                            "caption" -> "📝"
                            "transition" -> "🔄"
                            else -> "📄"
                        },
                        title = item.title,
                        subtitle = "${item.subtitle} · ${item.status}",
                        trailing = {
                            RioStatusChip(status = item.status, modifier = Modifier)
                        },
                        onClick = { selectedItem = item.id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Detail panel for selected item
            if (selectedItem != null) {
                val item = editableItems.first { it.id == selectedItem }
                RioCard(
                    title = "Edit: ${item.title}",
                    subtitle = item.subtitle,
                    clickable = false
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        RioSectionHeader(title = "Properties")
                        Spacer(modifier = Modifier.height(12.dp))

                        RioListItem(
                            title = "Type",
                            subtitle = item.type,
                            trailing = { Text(text = item.type.uppercase(), style = rioBodySmall()) }
                        )
                        RioListItem(
                            title = "Status",
                            subtitle = "Current review state",
                            trailing = { RioStatusChip(status = item.status, modifier = Modifier) }
                        )
                        RioListItem(
                            title = "Duration",
                            subtitle = "Editable segment timing",
                            trailing = { Text(text = "Adjustable", style = rioBodySmall()) }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        RioSectionHeader(title = "Actions")
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RioButton(
                                onClick = {
                                    // Apply correction
                                },
                                label = "Apply Correction",
                                icon = "✓"
                            )
                            RioButton(
                                onClick = {
                                },
                                enabled = false,
                                label = "Regenerate",
                                icon = "🔄"
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        RioSecondaryButton(
                            onClick = { selectedItem = null },
                            label = "Clear Selection"
                        )
                    }
                }
            } else {
                RioEmptyStatePreview(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            RioSecondaryButton(
                onClick = { onNavigateToScreen?.invoke(Screen.RenderCentre) },
                label = "Send to Render Centre"
            )
        }
    }
}

private data class EditItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val status: String
)

@Composable
private fun RioEmptyStatePreview(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = "🎬", style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Select an element to edit", style = rioTitleLarge())
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap any item in the list above to inspect its properties and apply a targeted correction.",
            style = rioBodySmall(),
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
    }
}
