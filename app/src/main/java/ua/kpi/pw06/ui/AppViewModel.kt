package ua.kpi.pw06.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.pw06.data.DeviceResourceMonitor
import ua.kpi.pw06.data.DeviceResources
import ua.kpi.pw06.data.LightingAnalytics
import ua.kpi.pw06.data.LightingMetric
import ua.kpi.pw06.data.MediaItem
import ua.kpi.pw06.data.MediaRepository
import ua.kpi.pw06.data.MetricsFileRepository
import ua.kpi.pw06.data.PdfReportGenerator

data class LiveSensorVectors(
    val accelX: Float = 0f,
    val accelY: Float = 0f,
    val accelZ: Float = 9.8f,
    val gyroX: Float = 0f,
    val gyroY: Float = 0f,
    val gyroZ: Float = 0f,
    val lux: Float = 220f,
    val powerKw: Float = 0.55f
)

data class AppUiState(
    val live: LiveSensorVectors = LiveSensorVectors(),
    val accent: Color = Color(0xFFE8B86D),
    val scale: Float = 1f,
    val metrics: List<LightingMetric> = emptyList(),
    val selectedZone: String = "All",
    val media: List<MediaItem> = emptyList(),
    val lastPdfPath: String? = null,
    val resources: DeviceResources = DeviceResources(0, 0, 0, 0f, 0, 0),
    val resourceHistory: List<Float> = emptyList(),
    val darkUi: Boolean = false,
    val statusMessage: String? = null,
    val jsonPath: String = "",
    val csvPath: String = ""
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val metricsRepo = MetricsFileRepository(application)
    private val mediaRepo = MediaRepository(application)
    private val pdfGenerator = PdfReportGenerator(application)
    private val resourceMonitor = DeviceResourceMonitor(application)

    private val _state = MutableStateFlow(
        AppUiState(
            metrics = metricsRepo.loadMetrics(),
            media = mediaRepo.list(),
            jsonPath = metricsRepo.jsonPath(),
            csvPath = metricsRepo.csvPath()
        )
    )
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    private var liveJob: Job? = null

    init {
        startLiveSimulation()
        viewModelScope.launch {
            resourceMonitor.observe().collect { res ->
                _state.update {
                    it.copy(
                        resources = res,
                        resourceHistory = (it.resourceHistory + res.cpuLoadPercent).takeLast(40)
                    )
                }
            }
        }
    }

    fun setAccent(color: Color) = _state.update { it.copy(accent = color) }
    fun setScale(scale: Float) = _state.update { it.copy(scale = scale.coerceIn(0.6f, 1.8f)) }
    fun setDarkUi(enabled: Boolean) = _state.update { it.copy(darkUi = enabled) }
    fun setZoneFilter(zone: String) = _state.update { it.copy(selectedZone = zone) }

    fun visibleMetrics(): List<LightingMetric> {
        val s = _state.value
        return LightingAnalytics.sortByPowerDesc(
            LightingAnalytics.filterByZone(s.metrics, s.selectedZone)
        )
    }

    fun addMetric(zone: String, lux: Float, power: Float) {
        val next = metricsRepo.addMetric(zone, lux, power)
        _state.update {
            it.copy(
                metrics = next,
                statusMessage = "Metric saved to JSON/CSV",
                jsonPath = metricsRepo.jsonPath(),
                csvPath = metricsRepo.csvPath()
            )
        }
    }

    fun reloadFiles() {
        _state.update {
            it.copy(
                metrics = metricsRepo.loadMetrics(),
                statusMessage = "Files reloaded",
                jsonPath = metricsRepo.jsonPath(),
                csvPath = metricsRepo.csvPath()
            )
        }
    }

    fun importMedia(uri: Uri, name: String?, mime: String?) {
        runCatching {
            mediaRepo.importUri(uri, name, mime)
            _state.update {
                it.copy(media = mediaRepo.list(), statusMessage = "Media imported: ${name ?: "file"}")
            }
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = err.message ?: "Import failed") }
        }
    }

    fun deleteMedia(id: String) {
        _state.update {
            it.copy(media = mediaRepo.delete(id), statusMessage = "Media removed")
        }
    }

    fun generatePdf() {
        viewModelScope.launch {
            val file = pdfGenerator.generate(_state.value.metrics)
            _state.update {
                it.copy(lastPdfPath = file.absolutePath, statusMessage = "PDF ready: ${file.name}")
            }
        }
    }

    fun averagePower(): Float = LightingAnalytics.averagePower(_state.value.metrics)

    private fun startLiveSimulation() {
        liveJob?.cancel()
        liveJob = viewModelScope.launch {
            var t = 0.0
            while (true) {
                val lux = (180f + 90f * sin(t / 6.0)).toFloat()
                val power = (0.4f + lux / 1200f)
                _state.update {
                    it.copy(
                        live = LiveSensorVectors(
                            accelX = sin(t).toFloat() * 2f,
                            accelY = sin(t / 1.4).toFloat() * 1.5f,
                            accelZ = 9.5f + sin(t / 2.2).toFloat(),
                            gyroX = sin(t / 3).toFloat() * 0.4f,
                            gyroY = sin(t / 2.5).toFloat() * 0.3f,
                            gyroZ = sin(t / 1.7).toFloat() * 0.2f,
                            lux = lux,
                            powerKw = power
                        )
                    )
                }
                t += 0.25
                delay(350)
            }
        }
    }
}
