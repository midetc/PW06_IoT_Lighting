package ua.kpi.pw06.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onAnimation: () -> Unit,
    onFiles: () -> Unit,
    onMedia: () -> Unit,
    onPdf: () -> Unit,
    onResources: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("IoT Lighting", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(
            "PW06 · variant 13 · advanced\nLessons 21–27",
            color = MaterialTheme.colorScheme.onBackground.copy(0.7f)
        )
        Spacer(Modifier.height(4.dp))
        MenuCard("21 · Animation dashboard", "Dynamic sensors, compass and power dial") { onAnimation() }
        MenuCard("22 · CSV / JSON", "Store, filter and analyze lighting metrics") { onFiles() }
        MenuCard("23 · Photos & documents", "Gallery for lighting object media") { onMedia() }
        MenuCard("24 · PDF reports", "Multi-page analytics PDF export") { onPdf() }
        MenuCard("26 · Device resources", "Battery, memory, CPU, network live") { onResources() }
    }
}

@Composable
private fun MenuCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = MaterialTheme.colorScheme.onSurface.copy(0.65f))
        }
    }
}
