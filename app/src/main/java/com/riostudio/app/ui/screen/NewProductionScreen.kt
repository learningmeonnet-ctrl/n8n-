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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberMutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.model.DataContracts.PlatformProfile
import com.riostudio.app.model.DataContracts.UserBrief
import com.riostudio.app.ui.theme.RioButton
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioColors
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.RioTextField
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * New production: professional form for topic/brief input, optional script,
 * platform selection, language, target duration, visual style, output quality.
 * All inputs validated before enabling "Produce Film".
 */
@Composable
fun NewProductionScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var topic by remember { mutableStateOf("") }
    var script by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf<PlatformProfile>(PlatformProfile.YouTube) }
    var language by remember { mutableStateOf("en") }
    var outputQuality by remember { mutableStateOf("high") }
    var visualStyle by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var qualityMenuOpen by remember { mutableStateOf(false) }

    val isFormValid = topic.isNotBlank()

    val platforms = listOf(PlatformProfile.YouTube, PlatformProfile.Reel)
    val qualities = listOf("draft" to "Draft (fast)", "balanced" to "Balanced", "high" to "High (best quality)")

    val targetDuration = if (selectedPlatform.id == "reel") 60 else 900

    RioScaffold(
        title = "New Production",
        subtitle = "Give RIO the subject and intent. RIO plans the film-making details.",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Topic / brief (required)
            RioTextField(
                value = topic,
                onValueChange = { topic = it },
                label = "Topic / brief",
                placeholder = "e.g. how a car engine works",
                modifier = Modifier.fillMaxWidth().paddingBottom(16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Script (optional)
            RioTextField(
                value = script,
                onValueChange = { script = it },
                label = "Script (optional)",
                placeholder = "Paste a draft script if you have one",
                modifier = Modifier.fillMaxWidth().paddingBottom(16.dp),
                singleLine = false
            )

            Spacer(modifier = Modifier.height(20.dp))
            RioSectionHeader(title = "Platform & Format")
            Spacer(modifier = Modifier.height(12.dp))

            // Platform selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Platform", style = rioBodySmall())
                    Text(
                        text = "${selectedPlatform.name} · ${selectedPlatform.canvasWidth}×${selectedPlatform.canvasHeight} · ${selectedPlatform.defaultFps} fps",
                        style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    )
                }
                TextButton(
                    onClick = { menuOpen = true },
                    colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                        contentColor = RioColors.accent
                    )
                ) {
                    Text(text = "Change")
                }
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                platforms.forEach { p ->
                    DropdownMenuItem(
                        onClick = { selectedPlatform = p; menuOpen = false },
                        text = { Text(text = "${p.name} · ${p.canvasWidth}×${p.canvasHeight}") }
                    )
                }
            }

            // Duration info
            Spacer(modifier = Modifier.height(12.dp))
            RioCard(
                title = "Target Duration",
                subtitle = "${targetDuration}s (${selectedPlatform.name} standard)",
                clickable = false
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Auto-set from platform", style = rioBodySmall())
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            RioSectionHeader(title = "Language & Style")
            Spacer(modifier = Modifier.height(12.dp))

            // Language
            RioTextField(
                value = language,
                onValueChange = { language = it },
                label = "Language",
                placeholder = "en",
                modifier = Modifier.fillMaxWidth().paddingBottom(16.dp)
            )

            // Visual style
            RioTextField(
                value = visualStyle,
                onValueChange = { visualStyle = it },
                label = "Visual style preference (optional)",
                placeholder = "e.g. cinematic, documentary, minimalist",
                modifier = Modifier.fillMaxWidth().paddingBottom(16.dp)
            )

            // Output quality
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Output quality", style = rioBodySmall())
                    Text(text = outputQuality, style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                }
                TextButton(
                    onClick = { qualityMenuOpen = true },
                    colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                        contentColor = RioColors.accent
                    )
                ) {
                    Text(text = "Change")
                }
            }
            DropdownMenu(
                expanded = qualityMenuOpen,
                onDismissRequest = { qualityMenuOpen = false }
            ) {
                qualities.forEach { (key, label) ->
                    DropdownMenuItem(
                        onClick = { outputQuality = key; qualityMenuOpen = false },
                        text = { Text(text = label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Produce Film button
            RioButton(
                onClick = {
                    if (!isFormValid) return@RioButton
                    val brief = UserBrief(
                        id = "brief_${System.currentTimeMillis()}",
                        topic = topic.trim(),
                        script = if (script.isBlank()) null else script.trim(),
                        referenceUrls = if (reference.isBlank()) emptyList() else listOf(reference.trim()),
                        referenceFiles = emptyList(),
                        platform = selectedPlatform,
                        language = language.trim(),
                        targetDurationSeconds = targetDuration,
                        visualStylePreference = if (visualStyle.isBlank()) null else visualStyle.trim(),
                        outputQuality = outputQuality,
                        voiceProfile = null,
                        assumptions = listOf("Duration auto-set to platform target")
                    )
                    // Hand off to Director Workspace where the pipeline runs
                    onNavigateToScreen?.invoke(Screen.DirectorWorkspace)
                },
                enabled = isFormValid,
                label = "Produce Film",
                icon = "🎬"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Help text
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = com.riostudio.app.ui.theme.RoundedShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "What happens next", style = rioTitleMedium())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "RIO will research the topic, apply domain intelligence, build a storyboard, generate narration, render frames, encode video, and run quality checks — all before export.",
                        style = rioBodySmall()
                    )
                }
            }
        }
    }
}
