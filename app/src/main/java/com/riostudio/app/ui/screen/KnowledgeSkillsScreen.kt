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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.app.RioApplication
import com.riostudio.app.knowledge.imports.ImportManager
import com.riostudio.app.knowledge.imports.ImportStage
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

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

    var searchQuery by remember { mutableStateOf("") }

    val allItems = manager.getAllItems()
    val filteredItems = if (searchQuery.isBlank()) allItems else {
        allItems.filter { it.displayName.contains(searchQuery, ignoreCase = true) }
    }

    RioScaffold(
        title = "Knowledge & Skills",
        subtitle = "Import documents, skills, plugins, models — quarantined until approved",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text(text = "Search knowledge, skills, plugins") },
                modifier = Modifier.fillMaxWidth().paddingBottom(16.dp)
            )

            // Import button
            RioButton(
                onClick = { onImportFiles?.invoke() },
                label = "Choose files to import",
                icon = "📁"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "RIO also appears as a share target: use your app's Share → RIO Studio.",
                style = rioBodySmall(),
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Import history
            RioSectionHeader(title = "Import History")
            Spacer(modifier = Modifier.height(12.dp))

            if (filteredItems.isEmpty()) {
                RioEmptyStateKS(
                    icon = "📭",
                    title = "No imports yet",
                    description = "Shared or selected files appear here with their import stage.",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.lazy.PaddingValues(top = 8.dp)
                ) {
                    items(filteredItems) { item ->
                        RioCard(
                            title = item.displayName,
                            subtitle = "${item.detectedType} · ${item.stage}",
                            clickable = false,
                            modifier = Modifier.paddingBottom(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.displayName, style = rioBodyMedium())
                                    Text(
                                        text = "${item.detectedType} · ${item.stage} · received ${formatTime(item.receivedAtMs)}",
                                        style = rioBodySmall(),
                                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                when (item.stage) {
                                    ImportStage.USER_APPROVAL -> {
                                        Column(
                                            modifier = Modifier
                                                .padding(vertical = 4.dp)
                                                .width(120.dp)
                                        ) {
                                            RioButton(
                                                onClick = { manager.approve(item.id) },
                                                enabled = true,
                                                label = "Approve",
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            RioButton(
                                                onClick = { manager.reject(item.id, "user declined") },
                                                enabled = true,
                                                label = "Reject",
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    ImportStage.FAILED -> Text(text = "Failed", style = rioBodySmall().copy(color = androidx.compose.material3.MaterialTheme.colorScheme.error))
                                    ImportStage.READY -> Text(text = "Ready", style = rioBodySmall().copy(color = androidx.compose.material3.MaterialTheme.colorScheme.success))
                                    ImportStage.RECEIVING,
                                    ImportStage.IDENTIFYING,
                                    ImportStage.EXTRACTING,
                                    ImportStage.ANALYSING,
                                    ImportStage.COMPATIBILITY_CHECK,
                                    ImportStage.SECURITY_REVIEW,
                                    ImportStage.PREVIEW,
                                    ImportStage.INSTALLING,
                                    ImportStage.INDEXING,
                                    ImportStage.VERIFICATION -> {
                                        androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                    }
                                    else -> androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Security notice
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer),
                shape = com.riostudio.app.ui.theme.RoundedShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Security: Quarantine by Default", style = rioTitleMedium())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Executable code, plugins, and unknown binaries are quarantined by default. They require explicit user approval before RIO enables them. Nothing is auto-executed.",
                        style = rioBodySmall()
                    )
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - millis
    if (diff < 60000) return "just now"
    if (diff < 3600000) return "${(diff / 60000).toInt()}m ago"
    if (diff < 86400000) return "${(diff / 3600000).toInt()}h ago"
    return "${(diff / 86400000).toInt()}d ago"
}

@Composable
private fun RioEmptyStateKS(
    icon: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = icon, style = androidx.compose.material3.MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, style = rioTitleLarge())
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = description, style = rioBodySmall(), textAlign = androidx.compose.ui.text.TextAlign.Center)
    }
}
