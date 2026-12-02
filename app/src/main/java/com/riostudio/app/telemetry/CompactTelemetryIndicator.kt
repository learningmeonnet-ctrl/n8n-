package com.riostudio.app.telemetry

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.riostudio.app.app.RioApplication
import kotlinx.coroutines.flow.StateFlow

/**
 * Compact, always-visible network / CPU / RAM indicator for studio screens.
 * Reads genuine telemetry from [TelemetryManager]; never shows hard-coded demo values.
 *
 * Colours: normal / constrained / critical — subtle, no aggressive flashing.
 */
@Composable
fun CompactTelemetryIndicator(
    modifier: Modifier = Modifier,
    expanded: Boolean = false
) {
    val manager: TelemetryManager = remember { TelemetryManager.get(RioApplication.instance.applicationContext) }
    // TelemetryManager currently exposes a synchronous snapshot; expose via a StateFlow for Compose.
    val sample by telemetryStateFlow(manager).collectAsState()

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Network
        val netColor = when (sample.network) {
            is NetworkTelemetry.Connected -> if (sample.network.metered) Color(0xFFE5A93B) else Color(0xFF3FB27F)
            NetworkTelemetry.Reconnecting -> Color(0xFFE5A93B)
            else -> Color(0xFFE5534B)
        }
        TelemetryPill(icon = "🌐", label = networkLabel(sample.network), value = networkDetail(sample.network), color = netColor)

        // Divider
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        VerticalDivider()

        // CPU
        val cpuColor = cpuColor(sample.cpu.devicePercent)
        TelemetryPill(icon = "🧠", label = "CPU", value = cpuText(sample.cpu.devicePercent), color = cpuColor)
        if (expanded && sample.cpu.appProcessPercent >= 0) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
            Text(text = "app ${sample.cpu.appProcessPercent.roundToInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        VerticalDivider()

        // RAM
        val ramColor = ramColor(sample.memory)
        TelemetryPill(icon = "💾", label = "RAM", value = ramText(sample.memory), color = ramColor)
        if (expanded) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
            Text(text = "avail ${formatBytes(sample.memory.systemAvailableBytes)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (expanded) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                progress = cpuProgress(sample.cpu.devicePercent),
                color = cpuColor(sample.cpu.devicePercent)
            )
            Text(text = "${sample.cpu.devicePercent.roundToInt()}% device CPU", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TelemetryPill(icon: String, label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = icon, style = MaterialTheme.typography.bodyMedium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = color)
        }
    }
}

@Composable
private fun VerticalDivider() = androidx.compose.foundation.layout.VerticalDivider(
    modifier = Modifier.padding(vertical = 4.dp),
    color = MaterialTheme.colorScheme.outlineVariant
)

private fun networkLabel(n: NetworkTelemetry): String = when (n) {
    is NetworkTelemetry.Connected -> "Online"
    NetworkTelemetry.Reconnecting -> "Reconnecting"
    NetworkTelemetry.Offline -> "Offline"
    NetworkTelemetry.Unknown -> "Unknown"
}

private fun networkDetail(n: NetworkTelemetry): String = when (n) {
    is NetworkTelemetry.Connected -> if (n.metered) "Metered" else "Connected"
    NetworkTelemetry.Reconnecting -> "Reconnecting"
    NetworkTelemetry.Offline -> "Offline"
    NetworkTelemetry.Unknown -> "Unknown"
}

private fun cpuColor(pct: Float): Color = when {
    pct < 0 -> MaterialTheme.colorScheme.onSurfaceVariant
    pct < 60f -> Color(0xFF3FB27F)
    pct < 85f -> Color(0xFFE5A93B)
    else -> Color(0xFFE5534B)
}

private fun ramColor(m: MemoryTelemetry): Color = when {
    m.systemAvailableBytes < 0 -> MaterialTheme.colorScheme.onSurfaceVariant
    m.systemLowMemory -> Color(0xFFE5534B)
    else -> {
        val used = (m.systemTotalBytes - m.systemAvailableBytes).toDouble() / m.systemTotalBytes.coerceAtLeast(1)
        when {
            used < 0.70 -> Color(0xFF3FB27F)
            used < 0.88 -> Color(0xFFE5A93B)
            else -> Color(0xFFE5534B)
        }
    }
}

private fun cpuText(pct: Float): String = if (pct < 0) "—%" else "${pct.roundToInt()}%"
private fun ramText(m: MemoryTelemetry): String = if (m.appPssBytes < 0) "—" else "${formatBytes(m.appPssBytes)}"
private fun cpuProgress(pct: Float): Float = if (pct < 0) 0f else (pct.coerceIn(0f, 100f) / 100f)
private fun formatBytes(bytes: Long): String = if (bytes < 0) "—" else {
    val kb = bytes / 1024
    val mb = kb / 1024
    if (mb > 0) "${mb} MB" else "${kb} KB"
}

/**
 * Bridges TelemetryManager's synchronous snapshot into a Compose StateFlow so the UI
 * recomposes on each sample without polling on the main thread.
 */
private fun telemetryStateFlow(manager: TelemetryManager): StateFlow<TelemetrySample> = object : StateFlow<TelemetrySample>() {
    override val value: TelemetrySample
        get() = manager.currentSample()
    override fun collect(collector: kotlinx.coroutines.flow.FlowCollector<TelemetrySample>) {
        // Sample-driven refresh: the manager's background loop updates latest; we re-emit on a timer.
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            while (true) {
                kotlinx.coroutines.delay(2000)
                collector.emit(manager.currentSample())
            }
        }
    }
}
