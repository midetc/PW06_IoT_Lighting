package ua.kpi.pw06.data

data class LightingMetric(
    val id: String,
    val zone: String,
    val timestamp: Long,
    val lux: Float,
    val powerKw: Float,
    val status: String
)

data class MediaItem(
    val id: String,
    val name: String,
    val path: String,
    val mimeType: String,
    val addedAt: Long
)

data class DeviceResources(
    val batteryPercent: Int,
    val availableMemoryMb: Long,
    val totalMemoryMb: Long,
    val cpuLoadPercent: Float,
    val networkRxKb: Long,
    val networkTxKb: Long
)

object LightingAnalytics {
    fun averagePower(metrics: List<LightingMetric>): Float {
        if (metrics.isEmpty()) return 0f
        return metrics.map { it.powerKw }.average().toFloat()
    }

    fun filterByZone(metrics: List<LightingMetric>, zone: String): List<LightingMetric> {
        if (zone.isBlank() || zone.equals("All", true)) return metrics
        return metrics.filter { it.zone.equals(zone, ignoreCase = true) }
    }

    fun filterByPeriod(
        metrics: List<LightingMetric>,
        fromMs: Long,
        toMs: Long
    ): List<LightingMetric> {
        return metrics.filter { it.timestamp in fromMs..toMs }
    }

    fun sortByPowerDesc(metrics: List<LightingMetric>): List<LightingMetric> {
        return metrics.sortedByDescending { it.powerKw }
    }

    fun statusFromLux(lux: Float): String = when {
        lux < 50f -> "dim"
        lux < 300f -> "normal"
        else -> "bright"
    }

    fun estimatedDailyKwh(averagePowerKw: Float, hours: Float = 12f): Float {
        return (averagePowerKw * hours).coerceAtLeast(0f)
    }
}
