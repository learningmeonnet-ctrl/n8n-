package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberMutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.model.DataContracts.PlatformProfile
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * New production: topic/brief input, optional script, optional reference video/document/URL,
 * platform selection, language, target duration, visual style preference, output quality.
 * Advanced controls are optional; the user is never forced to design every shot.
 */
@Composable
fun NewProductionScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var topic by remember { mutableStateOf("") }
    var script by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf<PlatformProfile>(PlatformProfile.Reel) }
    var language by remember { mutableStateOf("en") }

    val platforms = listOf(PlatformProfile.YouTube, PlatformProfile.Reel)

    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "New Production", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Give RIO the subject and broad intent. RIO decides the film-making details.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text(text = "Topic / brief") },
                placeholder = { Text(text = "e.g. how a car engine works") },
                modifier = Modifier.fillMaxWidth().paddingBottom(12.dp)
            )

            OutlinedTextField(
                value = script,
                onValueChange = { script = it },
                label = { Text(text = "Script (optional)") },
                placeholder = { Text(text = "Paste a draft script if you have one") },
                modifier = Modifier.fillMaxWidth().paddingBottom(12.dp)
            )

            OutlinedTextField(
                value = reference,
                onValueChange = { reference = it },
                label = { Text(text = "Reference URL / document (optional)") },
                placeholder = { Text(text = "https://... or a local file") },
                modifier = Modifier.fillMaxWidth().paddingBottom(12.dp)
            )

            var menuOpen by remember { mutableStateOf(false) }
            Text(
                text = "Platform: ${selectedPlatform.name} (${selectedPlatform.canvasWidth}×${selectedPlatform.height}, ${selectedPlatform.defaultFps} fps)",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = { menuOpen = true }) { Text(text = "Choose platform") }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                platforms.forEach { p ->
                    DropdownMenuItem(
                        onClick = { selectedPlatform = p; menuOpen = false },
                        text = { Text(text = "${p.name} · ${p.canvasWidth}×${p.canvasHeight}") }
                    )
                }
            }

            OutlinedTextField(
                value = language,
                onValueChange = { language = it },
                label = { Text(text = "Language") },
                modifier = Modifier.fillMaxWidth().paddingTop(12.dp).paddingBottom(16.dp)
            )

            Button(
                onClick = {
                    // Placeholder: wire to the Executive Producer once the director pipeline is implemented.
                    // Do not fabricate a render here.
                },
                enabled = topic.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Produce Film")
            }

            Text(
                text = "Planning, research, directing, production, inspection and correction happen inside this workflow. No terminal, no manual shot design.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
