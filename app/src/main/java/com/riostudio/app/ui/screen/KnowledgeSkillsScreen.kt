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
 * Knowledge & Skills hub: import documents, skills, plugins, model assets. Search, filters,
 * status indicators, storage summary. Connected to the import system (Phase 1/2).
 */
@Composable
fun KnowledgeSkillsScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Knowledge & Skills", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Share or select files; RIO analyses them, shows an import report, and adds approved material to its knowledge system.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Import intake, format adapters, knowledge registry, skill manifest and plugin adapter are implemented in Phases 1–6 of the knowledge feature.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
