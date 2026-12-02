package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Preview / edit workspace: inspect a shot, scene, audio segment, caption or transition;
 * allow a focused manual correction without forcing a whole-film re-render.
 */
@Composable
fun PreviewEditScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Preview / Edit", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Inspect a shot, scene, audio segment, caption or transition and apply a targeted correction.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Select a project from Project History to inspect and repair individual scenes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Targeted repair and scene-level replacement are wired to the render pipeline (Phases 5–6).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
