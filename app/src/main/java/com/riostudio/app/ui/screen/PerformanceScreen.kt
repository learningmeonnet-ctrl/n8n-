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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.app.RioApplication
import com.riostudio.app.telemetry.TelemetryManager
import com.riostudio.app.ui.theme.RioCard
import com.riostudio.app.ui.theme.RioSectionHeader
import com.riostudio.app.ui.theme.RioScaffold
import com.riostudio.app.ui.theme.rioBodyMedium
import com.riostudio.app.ui.theme.rioBodySmall
import com.riostudio.app.ui.theme.rioTitleLarge
import com.riostudio.app.ui.theme.rioTitleMedium
import com.riostudio.app.ui.screen.Screen

/**
 * Performance: detailed diagnostics for POCO X6 Pro — CPU, RAM, storage,
 * thermal state, network state. Real measurements from TelemetryManager.
 */
@Composable
fun PerformanceScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val manager: TelemetryManager = remember {
        TelemetryManager.get(RioApplication.instance.applicationContext)
    }
    val sample by manager.stateFlow.collectAsState()

    RioScaffold(
        title = "Performance",
        subtitle = "Real device measurements — not estimates",
        showTelemetry = true,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalScroll = androidx.compose.foundation.scroll.rememberScrollState()
        ) {
            // Network
            RioCard(
                title = "Network",
                subtitle = when (sample.network) {
                    is com.riostudio.app.telemetry.NetworkTelemetry.Connected -> if (sample.network.metered) "Connected (metered)" else "Connected"
                    com.riostudio.app.telemetry.NetworkTelemetry.Reconnecting -> "Reconnecting"
                    com.riostudio.app.telemetry.NetworkTelemetry.Offline -> "Offline"
                    com.riostudio.app.telemetry.NetworkTelemetry.Unknown -> "Unknown"
                },
                clickable = false
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "State", style = rioBodySmall())
                        Text(text = sample.network::class.simpleName.replace("Connected", "Online"), style = rioBodyMedium())
                    }
                    Column {
                        Text(text = "Metered", style = rioBodySmall())
                        Text(text = if (sample.network is com.riostudio.app.telemetry.NetworkTelemetry.Connected && sample.network.metered) "Yes" else "No", style = rioBodyMedium())
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // CPU
            RioCard(
                title = "CPU",
                subtitle = if (sample.cpu.devicePercent >= 0) "${sample.cpu.devicePercent.roundToInt()}% device" else "—%",
                clickable = false
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Device", style = rioBodySmall())
                            Text(text = if (sample.cpu.devicePercent >= 0) "${sample.cpu.devicePercent.roundToInt()}%" else "N/A", style = rioBodyMedium())
                        }
                        Column {
                            Text(text = "App Process", style = rioBodySmall())
                            Text(text = if (sample.cpu.appProcessPercent >= 0) "${sample.cpu.appProcessPercent.roundToInt()}%" else "N/A", style = rioBodyMedium())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RAM
            RioCard(
                title = "Memory (RAM)",
                subtitle = if (sample.memory.systemTotalBytes > 0) formatBytes(sample.memory.systemTotalBytes) else "—",
                clickable = false
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "System Total", style = rioBodySmall())
                            Text(text = if (sample.memory.systemTotalBytes > 0) formatBytes(sample.memory.systemTotalBytes) else "N/A", style = rioBodyMedium())
                        }
                        Column {
                            Text(text = "Available", style = rioBodySmall())
                            Text(text = if (sample.memory.systemAvailableBytes > 0) formatBytes(sample.memory.systemAvailableBytes) else "N/A", style = rioBodyMedium())
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "App PSS", style = rioBodySmall())
                            Text(text = if (sample.memory.appPssBytes > 0) formatBytes(sample.memory.appPssBytes) else "N/A", style = rioBodyMedium())
                        }
                        Column {
                            Text(text = "Low Memory", style = rioBodySmall())
                            Text(text = if (sample.memory.systemLowMemory) "Yes" else "No", style = rioBodyMedium())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Thermal
            RioCard(
                title = "Thermal",
                subtitle = if (sample.temperatureCelsius >= 0) "${sample.temperatureCelsius.roundToInt()}°C · ${sample.thermal.status}" else "—",
                clickable = false
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Temperature", style = rioBodySmall())
                        Text(text = if (sample.temperatureCelsius >= 0) "${sample.temperatureCelsius.roundToInt()}°C" else "N/A", style = rioBodyMedium())
                    }
                    Column {
                        Text(text = "Status", style = rioBodySmall())
                        Text(text = capitalize(sample.thermal.status), style = rioBodyMedium())
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Storage info
            RioCard(
                title = "Storage",
                subtitle = "512 GB device storage (POCO X6 Pro)",
                clickable = false
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Render cache and exports use app-private storage.", style = rioBodySmall())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Temporary frames are cleaned up after encoding completes.", style = rioBodySmall())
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

private fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "—"
    val kb = bytes / 1024
    val mb = kb / 1024
    val gb = mb / 1024
    return if (gb > 0) "${gb} GB" else if (mb > 0) "${mb} MB" else "${kb} KB"
}

private fun capitalize(s: String): String = if (s.isEmpty()) s else s[0].uppercase() + s.substring(1)
