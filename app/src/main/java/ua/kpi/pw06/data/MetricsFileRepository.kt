package ua.kpi.pw06.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

class MetricsFileRepository(context: Context) {
    private val gson = Gson()
    private val root = File(context.filesDir, "lighting_data").also { it.mkdirs() }
    private val jsonFile = File(root, "metrics.json")
    private val csvFile = File(root, "metrics.csv")

    fun loadMetrics(): List<LightingMetric> {
        if (!jsonFile.exists()) {
            val seed = seedData()
            saveMetrics(seed)
            return seed
        }
        val type = object : TypeToken<List<LightingMetric>>() {}.type
        return gson.fromJson(jsonFile.readText(), type) ?: emptyList()
    }

    fun saveMetrics(metrics: List<LightingMetric>) {
        jsonFile.writeText(gson.toJson(metrics))
        writeCsv(metrics)
    }

    fun addMetric(zone: String, lux: Float, powerKw: Float): List<LightingMetric> {
        val next = loadMetrics() + LightingMetric(
            id = UUID.randomUUID().toString(),
            zone = zone.trim().ifBlank { "Lobby" },
            timestamp = System.currentTimeMillis(),
            lux = lux,
            powerKw = powerKw,
            status = LightingAnalytics.statusFromLux(lux)
        )
        saveMetrics(next)
        return next
    }

    fun exportJsonText(metrics: List<LightingMetric>): String = gson.toJson(metrics)

    fun exportCsvText(metrics: List<LightingMetric>): String {
        val header = "id,zone,timestamp,lux,powerKw,status"
        val rows = metrics.joinToString("\n") {
            listOf(it.id, it.zone, it.timestamp, it.lux, it.powerKw, it.status)
                .joinToString(",")
        }
        return "$header\n$rows"
    }

    fun importJson(text: String): List<LightingMetric> {
        val type = object : TypeToken<List<LightingMetric>>() {}.type
        val parsed = gson.fromJson<List<LightingMetric>>(text, type) ?: emptyList()
        saveMetrics(parsed)
        return parsed
    }

    fun jsonPath(): String = jsonFile.absolutePath
    fun csvPath(): String = csvFile.absolutePath

    private fun writeCsv(metrics: List<LightingMetric>) {
        csvFile.writeText(exportCsvText(metrics))
    }

    private fun seedData(): List<LightingMetric> {
        val now = System.currentTimeMillis()
        val zones = listOf("Lobby", "Hallway", "Office", "Parking")
        return zones.mapIndexed { index, zone ->
            val lux = 80f + index * 90f
            LightingMetric(
                id = UUID.randomUUID().toString(),
                zone = zone,
                timestamp = now - index * 3_600_000L,
                lux = lux,
                powerKw = 0.35f + index * 0.18f,
                status = LightingAnalytics.statusFromLux(lux)
            )
        }
    }
}
