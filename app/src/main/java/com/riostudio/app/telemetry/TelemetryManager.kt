package com.riostudio.app.telemetry

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Process
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt
import kotlin.concurrent.thread

/**
 * Genuine device telemetry for RIO Studio. No hard-coded demo values.
 *
 * - Network: ConnectivityManager (connected / offline / reconnecting, metered flag)
 * - CPU: /proc/stat delta over elapsed time (device % and app-process %)
 * - RAM: ActivityManager.MemoryInfo (system available) + ProcessMemoryInfo (app PSS/RSS)
 *
 * Sampling runs on a background dispatcher at a modest interval and pauses when the
 * app process is not visible, to avoid pressuring the POCO X6 Pro.
 */
object TelemetryManager {
    private const val TAG = "TelemetryManager"

    private var context: Context? = null
    private var scope: CoroutineScope? = null
    private var job: Job? = null

    private val listener = TelemetryListener()

    /// Live state flow that the UI collects via [collectAsState].
    private val _stateFlow = MutableStateFlow(TelemetrySample.unknown())
    val stateFlow: StateFlow<TelemetrySample> = _stateFlow

    // CPU delta state for computing usage % over elapsed wall-clock time.
    // Separate trackers for device-wide and app-process readings so they don't corrupt each other.
    private var lastDeviceCpuTotal: Long = -1
    private var lastDeviceCpuTimeNs: Long = -1
    private var lastAppCpuTotal: Long = -1
    private var lastAppCpuTimeNs: Long = -1

    fun init(context: Context, lifecycleOwner: LifecycleOwner = ProcessLifecycleOwner.get()) {
        this.context = context.applicationContext
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        listener.connectivityManager = cm
        cm.registerDefaultNetworkCallback(listener.networkCallback)

        scope = CoroutineScope(Dispatchers.Default + Job())
        job = scope!!.launch { sampleLoop() }

        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                // Slow sampling when the app is not visible; keep reporting last known values.
                pauseSampling()
            }
            override fun onStart(owner: LifecycleOwner) {
                resumeSampling()
            }
            override fun onDestroy(owner: LifecycleOwner) {
                shutdown()
                cm.unregisterNetworkCallback(listener.networkCallback)
            }
        })
    }

    fun shutdown() {
        job?.cancel()
        job = null
        scope = null
    }

    private fun pauseSampling() {
        // Keep the existing job but lengthen the interval inside the loop via a flag.
        _visible.value = false
    }

    private fun resumeSampling() {
        _visible.value = true
    }

    private val _visible = java.util.concurrent.atomic.AtomicBoolean(true)

    private suspend fun sampleLoop() {
        while (isActive) {
            try {
                _stateFlow.value = takeSample()
            } catch (e: Exception) {
                _stateFlow.value = TelemetrySample.unknown().copy(error = e.message)
            }
            val delayMs = if (_visible.get()) 2000L else 10000L
            kotlinx.coroutines.delay(delayMs)
        }
    }

    /** Current snapshot. Callers observe via [stateFlow] in UI; this synchronous getter is for diagnostics. */
    fun currentSample(): TelemetrySample = _stateFlow.value

    private suspend fun takeSample(): TelemetrySample {
        val now = System.currentTimeMillis()
        val network = readNetwork()
        val cpu = readCpuDelta()
        val memory = readMemory()
        val thermal = readThermal()
        return TelemetrySample(
            timestampMs = now,
            network = network,
            cpu = cpu,
            memory = memory,
            thermal = thermal
        )
    }

    private fun readNetwork(): NetworkTelemetry {
        val cm = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return NetworkTelemetry.unknown
        val active = cm.activeNetwork ?: return NetworkTelemetry.offline
        val caps = cm.getNetworkCapabilities(active) ?: return NetworkTelemetry.reconnecting
        return when {
            !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALID) -> NetworkTelemetry.offline
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkTelemetry.connected(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED).let { !it })
            else -> NetworkTelemetry.reconnecting
        }
    }

    private fun readCpuDelta(): CpuTelemetry {
        // Device-wide CPU usage from /proc/stat.
        val device = readDeviceCpuDelta()
        // App-process CPU usage from /proc/[pid]/stat.
        val app = readAppCpuDelta()
        return CpuTelemetry(devicePercent = device, appProcessPercent = app)
    }

    private fun readDeviceCpuDelta(): Float {
        val stats = readProcStat() ?: return -1f
        val (total, _, timeNs) = stats
        if (lastDeviceCpuTotal < 0 || lastDeviceCpuTimeNs < 0) {
            lastDeviceCpuTotal = total
            lastDeviceCpuTimeNs = timeNs
            return -1f // first read, no delta yet
        }
        val elapsedNs = timeNs - lastDeviceCpuTimeNs
        if (elapsedNs <= 0) return -1f
        val used = (total - lastDeviceCpuTotal).coerceAtLeast(0)
        val pct = (used.toDouble() / elapsedNs * 100.0).coerceIn(0.0, 100.0)
        lastDeviceCpuTotal = total
        lastDeviceCpuTimeNs = timeNs
        return pct.toFloat()
    }

    private fun readAppCpuDelta(): Float {
        val pid = Process.myPid()
        val statFile = java.io.File("/proc/$pid/stat")
        val text = statFile.readText().trim()
        // /proc/pid/stat: fields are space-separated; commas in comm field break naive split, so parse from the end.
        val parts = text.split(' ')
        val utime = parts[parts.size - 14].toLong() // user time (clock ticks)
        val stime = parts[parts.size - 13].toLong() // system time
        val cutime = parts[parts.size - 12].toLong()
        val cstime = parts[parts.size - 11].toLong()
        val appTotal = utime + stime + cutime + cstime
        val timeNs = System.nanoTime()
        if (lastAppCpuTotal < 0 || lastAppCpuTimeNs < 0) {
            lastAppCpuTotal = appTotal
            lastAppCpuTimeNs = timeNs
            return -1f
        }
        val elapsedNs = timeNs - lastAppCpuTimeNs
        if (elapsedNs <= 0) return -1f
        val ticksPerSec = 100L // Linux USER_HZ default; could be read via sysconf.
        val usedSeconds = (appTotal - lastAppCpuTotal).coerceAtLeast(0).toDouble() / ticksPerSec
        val elapsedSeconds = elapsedNs.toDouble() / 1_000_000_000.0
        val pct = (usedSeconds / elapsedSeconds * 100.0).coerceIn(0.0, 100.0)
        lastAppCpuTotal = appTotal
        lastAppCpuTimeNs = timeNs
        return pct.toFloat()
    }

    private data class ProcStat(val total: Long, val appTotal: Long, val timeNs: Long)
    private fun readProcStat(): ProcStat? {
        try {
            val text = java.io.File("/proc/stat").readLines().firstOrNull { it.startsWith("cpu ") } ?: return null
            // "cpu  user nice system idle iowait irq softirq steal guest guest_nice"
            val nums = text.substringAfter(' ').split(' ').map { it.toLongOrNull() ?: 0L }
            val user = nums[0]; val nice = nums[1]; val system = nums[2]; val idle = nums[3]
            val iowait = if (nums.size > 4) nums[4] else 0L
            val irq = if (nums.size > 5) nums[5] else 0L
            val softirq = if (nums.size > 6) nums[6] else 0L
            val steal = if (nums.size > 7) nums[7] else 0L
            val total = user + nice + system + idle + iowait + irq + softirq + steal
            return ProcStat(total, total, System.nanoTime())
        } catch (e: Exception) {
            return null
        }
    }

    private fun readMemory(): MemoryTelemetry {
        val am = context?.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return MemoryTelemetry.unknown
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val systemTotal = memInfo.totalMem
        val systemAvailable = memInfo.availMem
        val lowMemory = memInfo.lowMemory

        // App PSS/RSS via process memory info.
        val pid = intArrayOf(Process.myPid())
        val pmi = Array(1) { android.os.Debug.MemoryInfo() }
        am.getProcessMemoryInfo(pid)
        val appPss = pmi[0].getTotalPss() * 1024 // PSS is in KB -> bytes
        val appRss = pmi[0].getTotalPrivateDirty() * 1024 + pmi[0].getTotalSharedDirty() * 1024

        return MemoryTelemetry(
            systemTotalBytes = systemTotal,
            systemAvailableBytes = systemAvailable,
            systemLowMemory = lowMemory,
            appPssBytes = appPss.coerceAtLeast(0),
            appRssBytes = appRss.coerceAtLeast(0)
        )
    }

    private fun readThermal(): ThermalTelemetry {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val tm = context?.getSystemService(Context.THERMAL_SERVICE) as? android.os.ThermalManager
                tm?.currentTemperature?.let { temp ->
                    val status = tm?.currentStatus ?: android.os.ThermalManager.THERMAL_STATUS_NONE
                    ThermalTelemetry(temperatureCelsius = temp, status = thermalStatusToString(status))
                } ?: ThermalTelemetry.unknown
            } catch (e: Exception) {
                ThermalTelemetry.unknown
            }
        } else {
            ThermalTelemetry.unknown
        }
    }

    private fun thermalStatusToString(status: Int): String = when (status) {
        android.os.ThermalManager.THERMAL_STATUS_LIGHT -> "light"
        android.os.ThermalManager.THERMAL_STATUS_MODERATE -> "moderate"
        android.os.ThermalManager.THERMAL_STATUS_SEVERE -> "severe"
        android.os.ThermalManager.THERMAL_STATUS_CRITICAL -> "critical"
        android.os.ThermalManager.THERMAL_STATUS_EMERGENCY -> "emergency"
        else -> "none"
    }

    companion object {
        @JvmVolatile var instance: TelemetryManager? = null
        fun get(context: Context): TelemetryManager {
            return instance ?: TelemetryManager().also { instance = it; it.init(context) }
        }
    }
}

/** Callback kept as a property so we can unregister. */
private class TelemetryListener {
    lateinit var connectivityManager: ConnectivityManager
    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: android.net.Network) = listener.onNetworkChanged()
        override fun onLost(network: android.net.Network) = listener.onNetworkChanged()
        override fun onUnavailable() = listener.onNetworkChanged()
    }
    private fun onNetworkChanged() { /* latest sample refreshed on next tick */ }
}

/** ---------- Data contracts ---------- */

data class TelemetrySample(
    val timestampMs: Long,
    val network: NetworkTelemetry,
    val cpu: CpuTelemetry,
    val memory: MemoryTelemetry,
    val thermal: ThermalTelemetry,
    val error: String? = null
) {
    companion object {
        fun unknown() = TelemetrySample(
            timestampMs = System.currentTimeMillis(),
            network = NetworkTelemetry.unknown,
            cpu = CpuTelemetry(-1f, -1f),
            memory = MemoryTelemetry.unknown,
            thermal = ThermalTelemetry.unknown
        )
    }
}

sealed class NetworkTelemetry {
    object Unknown : NetworkTelemetry()
    object Offline : NetworkTelemetry()
    object Reconnecting : NetworkTelemetry()
    data class Connected(val metered: Boolean) : NetworkTelemetry()

    companion object {
        val unknown: NetworkTelemetry = Unknown
        val offline: NetworkTelemetry = Offline
        val reconnecting: NetworkTelemetry = Reconnecting
        fun connected(metered: Boolean): NetworkTelemetry = Connected(metered)
    }
}

data class CpuTelemetry(
    val devicePercent: Float,   // -1 when not yet measurable
    val appProcessPercent: Float // -1 when not yet measurable
)

data class MemoryTelemetry(
    val systemTotalBytes: Long = -1,
    val systemAvailableBytes: Long = -1,
    val systemLowMemory: Boolean = false,
    val appPssBytes: Long = -1,
    val appRssBytes: Long = -1
) {
    companion object {
        val unknown: MemoryTelemetry = MemoryTelemetry()
    }
}

data class ThermalTelemetry(
    val temperatureCelsius: Float = -1f,
    val status: String = "none"
) {
    companion object {
        val unknown: ThermalTelemetry = ThermalTelemetry()
    }
}
