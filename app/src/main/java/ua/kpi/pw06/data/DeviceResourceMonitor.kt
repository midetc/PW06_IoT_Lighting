package ua.kpi.pw06.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.TrafficStats
import android.os.BatteryManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DeviceResourceMonitor(private val context: Context) {
    fun observe(periodMs: Long = 1200L): Flow<DeviceResources> = flow {
        var previousCpu = readProcStat()
        var previousRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0)
        var previousTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0)
        while (true) {
            delay(periodMs)
            val battery = readBatteryPercent()
            val mem = readMemory()
            val cpuNow = readProcStat()
            val cpuLoad = estimateCpu(previousCpu, cpuNow)
            previousCpu = cpuNow
            val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0)
            val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0)
            val rxDelta = ((rx - previousRx).coerceAtLeast(0) / 1024L)
            val txDelta = ((tx - previousTx).coerceAtLeast(0) / 1024L)
            previousRx = rx
            previousTx = tx
            emit(
                DeviceResources(
                    batteryPercent = battery,
                    availableMemoryMb = mem.first,
                    totalMemoryMb = mem.second,
                    cpuLoadPercent = cpuLoad,
                    networkRxKb = rxDelta,
                    networkTxKb = txDelta
                )
            )
        }
    }

    private fun readBatteryPercent(): Int {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level < 0 || scale <= 0) return 0
        return ((level / scale.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    private fun readMemory(): Pair<Long, Long> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val avail = info.availMem / (1024 * 1024)
        val total = info.totalMem / (1024 * 1024)
        return avail to total
    }

    private data class ProcStat(val idle: Long, val total: Long)

    private fun readProcStat(): ProcStat {
        return try {
            val line = FileReaderSafe.readFirstLine("/proc/stat") ?: return ProcStat(0, 0)
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size < 5 || parts[0] != "cpu") return ProcStat(0, 0)
            val values = parts.drop(1).mapNotNull { it.toLongOrNull() }
            val idle = values.getOrElse(3) { 0L }
            val total = values.sum()
            ProcStat(idle, total)
        } catch (_: Exception) {
            ProcStat(0, 0)
        }
    }

    private fun estimateCpu(prev: ProcStat, now: ProcStat): Float {
        val idleDelta = now.idle - prev.idle
        val totalDelta = now.total - prev.total
        if (totalDelta <= 0L) return 0f
        val busy = 1f - (idleDelta.toFloat() / totalDelta.toFloat())
        return (busy * 100f).coerceIn(0f, 100f)
    }
}

private object FileReaderSafe {
    fun readFirstLine(path: String): String? = try {
        java.io.File(path).bufferedReader().use { it.readLine() }
    } catch (_: Exception) {
        null
    }
}
