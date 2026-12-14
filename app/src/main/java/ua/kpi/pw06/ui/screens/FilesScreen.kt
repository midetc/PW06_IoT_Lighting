package ua.kpi.pw06.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.kpi.pw06.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilesScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var zone by remember { mutableStateOf("Lobby") }
    var lux by remember { mutableStateOf("240") }
    var power by remember { mutableStateOf("0.62") }
    val visible = viewModel.visibleMetrics()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CSV / JSON") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Add lighting metric", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(zone, { zone = it }, label = { Text("Zone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(lux, { lux = it }, label = { Text("Lux") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(power, { power = it }, label = { Text("Power kW") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        viewModel.addMetric(
                            zone,
                            lux.toFloatOrNull() ?: 100f,
                            power.toFloatOrNull() ?: 0.4f
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save to JSON + CSV") }
                Button(onClick = viewModel::reloadFiles, modifier = Modifier.fillMaxWidth()) {
                    Text("Reload files")
                }
            }
            item {
                Text("Filter zone", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Lobby", "Hallway", "Office", "Parking").forEach { z ->
                        FilterChip(
                            selected = state.selectedZone == z,
                            onClick = { viewModel.setZoneFilter(z) },
                            label = { Text(z) }
                        )
                    }
                }
                Text("Avg power: ${"%.3f".format(viewModel.averagePower())} kW")
                Text("JSON: ${state.jsonPath}", softWrap = true)
                Text("CSV: ${state.csvPath}", softWrap = true)
                state.statusMessage?.let { Text(it) }
            }
            items(visible, key = { it.id }) { m ->
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("${m.zone} · ${m.status}", fontWeight = FontWeight.Medium)
                    Text("lux=${"%.0f".format(m.lux)}  power=${"%.2f".format(m.powerKw)} kW")
                }
            }
        }
    }
}
