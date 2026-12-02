package com.riostudio.app.resource

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager

/**
 * Resource Manager for the POCO X6 Pro. Makes scheduling decisions from measured device
 * conditions, not assumptions. Never reports more physical RAM than the device actually has.
 */
class ResourceManager(private val context: Context) {
    private val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    /** Current memory snapshot. */
    fun memorySnapshot(): MemorySnapshot {
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return MemorySnapshot(
            systemTotalBytes = info.totalMem,
            systemAvailableBytes = info.availMem,
            systemLowMemory = info.lowMemory,
            appPssBytes = estimateAppPss()
        )
    }

    /** Estimate app PSS (rough, via process memory info). */
    private fun estimateAppPss(): Long {
        val pids = intArrayOf(android.os.Process.myPid())
        val infos = Array(1) { android.os.Debug.MemoryInfo() }
        am.getProcessMemoryInfo(pids)
        return infos[0].getTotalPss() * 1024
    }

    /** Thermal status where supported (API 31+). */
    fun thermalStatus(): ThermalStatus {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val tm = context.getSystemService(Context.THERMAL_SERVICE) as android.os.ThermalManager
                when (tm.currentStatus) {
                    android.os.ThermalManager.THERMAL_STATUS_SEVERE,
                    android.os.ThermalManager.THERMAL_STATUS_CRITICAL,
                    android.os.ThermalManager.THERMAL_STATUS_EMERGENCY -> ThermalStatus.Critical
                    android.os.ThermalManager.THERMAL_STATUS_MODERATE -> ThermalStatus.Constrained
                    else -> ThermalStatus.Normal
                }
            } catch (_: Exception) -> ThermalStatus.Unknown
        } else ThermalStatus.Unknown
    }

    /** Battery state. */
    fun batteryState(): BatteryState {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return BatteryState(unknown = true)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val charging = plugged == BatteryManager.BATTERY_PLUGGED_AC || plugged == BatteryManager.BATTERY_PLUGGED_USB || plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale).toInt() else -1
        return BatteryState(percentage = pct, charging = charging)
    }

    /** Recommended render concurrency given current conditions. */
    fun renderConcurrency(): Int {
        val mem = memorySnapshot()
        val thermal = thermalStatus()
        val batt = batteryState()

        var concurrency = 2 // bounded default for a phone
        if (thermal == ThermalStatus.Critical) concurrency = 1
        else if (thermal == ThermalStatus.Constrained) concurrency = 1
        if (mem.systemLowMemory) concurrency = 1
        if (batt.percentage >= 0 && batt.percentage < 20 && !batt.charging) concurrency = 1
        return coerceIn(concurrency, 1, 4)
    }

    /** Whether a heavy render should start now (storage + memory preflight). */
    fun canStartHeavyWork(requiredTmpBytes: Long): Preflight {
        val mem = memorySnapshot()
        val storage = StorageInfo()
        val thermal = thermalStatus()
        var ok = true
        val reasons = mutableListOf<String>()
        if (mem.systemAvailableBytes < requiredTmpBytes * 2) {
            ok = false; reasons.add("Insufficient available memory")
        }
        if (storage.availableBytes < requiredTmpBytes * 3) {
            ok = false; reasons.add("Insufficient storage for render cache + output")
        }
        if (thermal == ThermalStatus.Critical) {
            ok = false; reasons.add("Device is thermally critical")
        }
        return Preflight(ok = ok, reasons = reasons, memorySnapshot = mem, thermal = thermal)
    }
}

data class MemorySnapshot(
    val systemTotalBytes: Long,
    val systemAvailableBytes: Long,
    val systemLowMemory: Boolean,
    val appPssBytes: Long
)

enum class ThermalStatus { Normal, Constrained, Critical, Unknown }
data class BatteryState(val percentage: Int, val charging: Boolean, val unknown: Boolean = false)
data class StorageInfo(val availableBytes: Long = -1)
data class Preflight(
    val ok: Boolean,
    val reasons: List<String>,
    val memorySnapshot: MemorySnapshot = MemorySnapshot(-1, -1, false, -1),
    val thermal: ThermalStatus = ThermalStatus.Unknown
)

import android.content.IntentFilter
import android.content.Intent
