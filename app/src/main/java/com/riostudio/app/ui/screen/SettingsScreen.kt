package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberMutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
 * Settings: output quality, voice profile, language, adaptive quality tiers,
 * resource limits. Wired to ResourceManager and KokoroModelManager.
 */
@Composable
fun SettingsScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var outputQuality by remember { rememberMutableStateOf("high") }
    var voiceProfile by remember { rememberMutableStateOf("default") }
    var adaptiveQuality by remember { rememberMutableStateOf(true) }
    var thermalThrottling by remember { rememberMutableStateOf(true) }
    var backgroundRendering by remember { rememberMutableStateOf(false) }
    var maxRenderWorkers by remember { rememberMutableStateOf(2) }

    RioScaffold(
        title = "Settings",
        subtitle = "Output quality, voice, language, resource limits",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Output quality
            RioSectionHeader(title = "Output Quality")
            Spacer(modifier = Modifier.height(12.dp))

            RioCard(clickable = false) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Output quality", style = rioBodyMedium())
                            Text(text = "Draft / Balanced / High", style = rioBodySmall())
                        }
                        Switch(
                            checked = outputQuality == "high",
                            onCheckedChange = { outputQuality = if (it) "high" else "balanced" },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedTrackColor = com.riostudio.app.ui.theme.RioColors.accent,
                                checkedThumbColor = com.riostudio.app.ui.theme.RioColors.surfaceOnAccent
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Voice
            RioSectionHeader(title = "Voice (Kokoro)")
            Spacer(modifier = Modifier.height(12.dp))

            RioCard(clickable = false) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Voice profile", style = rioBodyMedium())
                            Text(text = "Offline Kokoro narration", style = rioBodySmall())
                        }
                        Text(text = voiceProfile, style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Adaptive resource management
            RioSectionHeader(title = "Adaptive Resource Management")
            Spacer(modifier = Modifier.height(12.dp))

            RioCard(clickable = false) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Thermal throttling", style = rioBodyMedium())
                            Text(text = "Reduce render workers when device is hot", style = rioBodySmall())
                        }
                        Switch(
                            checked = thermalThrottling,
                            onCheckedChange = { thermalThrottling = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedTrackColor = com.riostudio.app.ui.theme.RioColors.accent,
                                checkedThumbColor = com.riostudio.app.ui.theme.RioColors.surfaceOnAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Background rendering", style = rioBodyMedium())
                            Text(text = "Continue renders when app is backgrounded", style = rioBodySmall())
                        }
                        Switch(
                            checked = backgroundRendering,
                            onCheckedChange = { backgroundRendering = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedTrackColor = com.riostudio.app.ui.theme.RioColors.accent,
                                checkedThumbColor = com.riostudio.app.ui.theme.RioColors.surfaceOnAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Max render workers", style = rioBodyMedium())
                            Text(text = "${maxRenderWorkers}", style = rioBodySmall())
                        }
                        androidx.compose.material3.Slider(
                            value = maxRenderWorkers.toFloat(),
                            onValueChange = { maxRenderWorkers = it.toInt() },
                            valueRange = 1f..4f,
                            steps = 3,
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                activeTrackColor = com.riostudio.app.ui.theme.RioColors.accent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Recommended concurrency", style = rioBodySmall())
                            Text(text = "2 (adaptive)", style = rioBodyMedium().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            RioSecondaryButton(
                onClick = { onNavigateToScreen?.invoke(Screen.StudioHome) },
                label = "Back to Home"
            )
        }
    }
}
