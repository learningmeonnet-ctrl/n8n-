package com.riostudio.app.ui.screen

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.domain.DomainPack
import com.riostudio.app.domain.DomainPackRegistry
import com.riostudio.app.domain.DomainPacks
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
 * Library: domain packs, local assets, voice models, fonts, music,
 * reference lessons. Offline-first after model/assets are installed.
 */
@Composable
fun LibraryScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val registry: DomainPackRegistry = remember { DomainPacks.get() }

    RioScaffold(
        title = "Library",
        subtitle = "Domain packs, assets, voice models, fonts, music, reference lessons",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Domain packs section
            RioSectionHeader(title = "Domain Packs")
            Spacer(modifier = Modifier.height(12.dp))

            val domainPacks = listOf(
                DomainPackItem("core.general", "General", "core", "General knowledge and film grammar", "1.0", "loaded"),
                DomainPackItem("science.scientific_method", "Scientific Method", "science", "Research methodology and evidence", "1.0", "loaded"),
                DomainPackItem("technology.ai", "AI & Computing", "technology", "Artificial intelligence and software", "1.0", "available"),
                DomainPackItem("health_education.medicine", "Medicine", "health", "Medical knowledge and anatomy", "1.0", "available"),
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.lazy.PaddingValues(0.dp)
            ) {
                items(domainPacks) { pack ->
                    RioCard(
                        title = pack.title,
                        subtitle = "${pack.category} · v${pack.version}",
                        clickable = false,
                        modifier = Modifier.paddingBottom(12.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(text = pack.description, style = rioBodySmall())
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = pack.category.uppercase(), style = rioBodySmall().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium))
                                RioStatusChip(status = pack.status, modifier = Modifier)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Assets section
            RioSectionHeader(title = "Local Assets")
            Spacer(modifier = Modifier.height(12.dp))

            RioEmptyStateLibrary(
                icon = "📦",
                title = "No imported assets yet",
                description = "Use Knowledge & Skills to import documents, skills, and reference materials.",
                actionLabel = "Import Files",
                onAction = { onNavigateToScreen?.invoke(Screen.KnowledgeSkills) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Voice models
            RioSectionHeader(title = "Voice Models (Kokoro)")
            Spacer(modifier = Modifier.height(12.dp))

            RioEmptyStateLibrary(
                icon = "🎙️",
                title = "No voice models installed",
                description = "Kokoro offline voice engine — install models for narration generation.",
                actionLabel = "Manage Models",
                onAction = { /* open model manager */ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class DomainPackItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val version: String,
    val status: String
)

@Composable
private fun RioEmptyStateLibrary(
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
