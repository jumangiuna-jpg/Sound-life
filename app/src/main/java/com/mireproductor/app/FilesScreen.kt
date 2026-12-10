package com.mireproductor.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FilesScreen(onGoToPlayer: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var audioList by remember { mutableStateOf<List<Track>>(emptyList()) }
    var videoList by remember { mutableStateOf<List<Track>>(emptyList()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val loader = LocalMediaLoader(context)
        audioList = loader.loadAudio()
        videoList = loader.loadVideo()
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF090716)).padding(16.dp)) {
        Text("Archivos", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFF1E193D), RoundedCornerShape(12.dp)).padding(4.dp)) {
            Button(onClick = { tab = 0 }, colors = ButtonDefaults.buttonColors(containerColor = if (tab == 0) Color(0xFF7B3FE4) else Color.Transparent, contentColor = if (tab == 0) Color.White else Color.Gray), modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) { Text("Música") }
            Button(onClick = { tab = 1 }, colors = ButtonDefaults.buttonColors(containerColor = if (tab == 1) Color(0xFF7B3FE4) else Color.Transparent, contentColor = if (tab == 1) Color.White else Color.Gray), modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) { Text("Videos") }
        }
        Spacer(Modifier.height(16.dp))
        
        val currentList = if (tab == 0) audioList else videoList
        if (currentList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No se encontraron archivos.", color = Color.Gray) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(currentList) { index, track ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { PlayerEngine.playPlaylist(currentList, index); onGoToPlayer() }, colors = CardDefaults.cardColors(containerColor = Color(0xFF1E193D))) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (tab == 0) Icons.Default.MusicNote else Icons.Default.PlayCircle, contentDescription = null, tint = Color(0xFF7B3FE4), modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(track.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
