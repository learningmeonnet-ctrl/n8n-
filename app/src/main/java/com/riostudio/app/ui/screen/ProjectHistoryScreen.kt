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

@Composable
fun ProjectHistoryScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Project History", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Version snapshots, checkpoints, restore, duplicate project, export history, cleanup.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Autosave + version snapshots + crash recovery are wired to storage (Phases 1 and 6).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
