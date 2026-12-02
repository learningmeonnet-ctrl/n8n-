package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.app.RioApplication
import com.riostudio.app.knowledge.imports.ImportManager
import com.riostudio.app.knowledge.imports.ImportStage
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Knowledge & Skills hub: import button, search bar, import history with per-item stage,
 * approve/reject at the user-approval gate. Executable code/plugins are quarantined by default.
 */
@Composable
fun KnowledgeSkillsScreen(
    onImportFiles: (() -> Unit)? = null,
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val manager: ImportManager = remember {
        ImportManager(RioApplication.instance.applicationContext)
    }

    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Knowledge & Skills", style = androidx.compose.material3.MaterialTheme.typography.displaySmall)
            Text(
                text = "Share or select files. RIO analyses them, shows an import report, and adds approved material to its knowledge system.",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text(text = "Search knowledge, skills, plugins") },
                modifier = Modifier.fillMaxWidth().paddingBottom(12.dp)
            )

            Button(
                onClick = { onImportFiles?.invoke() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Choose files to import")
            }

            Text(
                text = "RIO also appears as a share target: use your app's Share → RIO Studio.",
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Import history",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(top = 8.dp)
            ) {
                items(manager.getAllItems()) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().paddingBottom(8.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.displayName, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Text(text = "${item.detectedType} · ${item.stage}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            when (item.stage) {
                                ImportStage.USER_APPROVAL -> {
                                    TextButton(onClick = { manager.approve(item.id) }) { Text(text = "Approve") }
                                    TextButton(onClick = { manager.reject(item.id, "user declined") }) { Text(text = "Reject") }
                                }
                                ImportStage.FAILED -> Text(text = "Failed", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                ImportStage.READY -> Text(text = "Ready", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.success)
                                else -> androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Text(
                text = "Executable code/plugins enter quarantine by default and require explicit user approval before enabling.",
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
