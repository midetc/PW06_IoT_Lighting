package ua.kpi.pw06.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.kpi.pw06.ui.AppViewModel
import ua.kpi.pw06.ui.components.AnimatedHistoryChart
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcesScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val res = state.resources
    val memUsed = if (res.totalMemoryMb == 0L) 0f
    else 1f - (res.availableMemoryMb.toFloat() / res.totalMemoryMb.toFloat())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device resources") },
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
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Prefer dark UI flag", fontWeight = FontWeight.Medium)
                Switch(checked = state.darkUi, onCheckedChange = viewModel::setDarkUi)
            }
            Text("Battery ${res.batteryPercent}%", fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(progress = { res.batteryPercent / 100f }, modifier = Modifier.fillMaxWidth())
            Text("Memory used ${"%.0f".format(memUsed * 100)}%")
            LinearProgressIndicator(progress = { memUsed }, modifier = Modifier.fillMaxWidth())
            Text("CPU ${"%.1f".format(res.cpuLoadPercent)}%")
            LinearProgressIndicator(progress = { res.cpuLoadPercent / 100f }, modifier = Modifier.fillMaxWidth())
            Text("Network Δ RX ${res.networkRxKb} KB · TX ${res.networkTxKb} KB")
            Text("CPU history", fontWeight = FontWeight.SemiBold)
            AnimatedHistoryChart(values = state.resourceHistory.ifEmpty { listOf(5f, 8f, 12f) }, accent = state.accent)
        }
    }
}
