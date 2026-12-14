package ua.kpi.pw06.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.kpi.pw06.ui.AppViewModel
import ua.kpi.pw06.ui.components.AnimatedPowerDial
import ua.kpi.pw06.ui.components.VectorCompass

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimationScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val live = state.live

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Animation dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Accent color", fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Color(0xFFE8B86D),
                    Color(0xFF7BC8A4),
                    Color(0xFF4A90E2),
                    Color(0xFFE74C3C)
                ).forEach { color ->
                    FilterChip(
                        selected = state.accent == color,
                        onClick = { viewModel.setAccent(color) },
                        label = { Text("tone") }
                    )
                }
            }
            Text("Scale ${"%.1f".format(state.scale)}")
            Slider(
                value = state.scale,
                onValueChange = viewModel::setScale,
                valueRange = 0.6f..1.8f
            )
            AnimatedPowerDial(
                powerKw = live.powerKw,
                maxPower = 1.5f,
                accent = state.accent,
                scale = state.scale
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                VectorCompass(live.accelX, live.accelY, state.accent, state.scale, "Accelerometer")
                VectorCompass(live.gyroX, live.gyroY, state.accent, state.scale, "Gyroscope")
            }
            Text("Lux ${"%.0f".format(live.lux)} · power reacts with animated dial")
        }
    }
}
