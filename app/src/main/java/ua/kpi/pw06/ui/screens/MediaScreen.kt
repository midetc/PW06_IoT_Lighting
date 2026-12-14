package ua.kpi.pw06.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.graphics.BitmapFactory
import ua.kpi.pw06.ui.AppViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importMedia(uri, uri.lastPathSegment, null)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photos & documents") },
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
                Text(
                    "Attach inspection photos or PDF docs for lighting zones",
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = { picker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pick image or PDF") }
                state.statusMessage?.let { Text(it) }
            }
            items(state.media, key = { it.id }) { item ->
                Column(Modifier.fillMaxWidth()) {
                    Text(item.name, fontWeight = FontWeight.SemiBold)
                    Text(item.mimeType)
                    if (item.mimeType.startsWith("image/")) {
                        val bitmap = remember(item.path) {
                            BitmapFactory.decodeFile(item.path)
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = item.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("Image file: ${item.path}")
                        }
                    } else {
                        Text("Document stored at ${item.path}")
                    }
                    OutlinedButton(onClick = { viewModel.deleteMedia(item.id) }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
