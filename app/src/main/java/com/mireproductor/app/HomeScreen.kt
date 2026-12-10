package com.mireproductor.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(onTrackSelected: () -> Unit) {
    val context = LocalContext.current
    var audioList by remember { mutableStateOf<List<Track>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { // CARGA EN 2DO PLANO PARA EVITAR CONGELAMIENTO
            audioList = LocalMediaLoader(context).loadAudio()
        }
        isLoading = false
    }

    val filteredList = audioList.filter { 
        it.title.contains(searchQuery, ignoreCase = true) || it.artist.contains(searchQuery, ignoreCase = true) 
    }

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BgDark, Color(0xFF16102B))))) {
        
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = AccentPink, modifier = Modifier.size(36.dp))
            Text(" Sound Life", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Buscar canción...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AccentPurple) },
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = SurfaceDark,
                focusedContainerColor = SurfaceDark,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = AccentPurple
            )
        )

        Spacer(Modifier.height(16.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AccentPurple) }
        } else if (filteredList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No hay música local", color = TextSecondary) }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), 
                contentPadding = PaddingValues(bottom = 100.dp, start = 16.dp, end = 16.dp), 
                horizontalArrangement = Arrangement.spacedBy(16.dp), 
                verticalArrangement = Arrangement.spacedBy(16.dp), 
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(filteredList) { index, track ->
                    Column(modifier = Modifier.clickable { PlayerEngine.playPlaylist(filteredList, index); onTrackSelected() }) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(SurfaceDark), contentAlignment = Alignment.Center) {
                            if (track.albumArtUri != null) {
                                AsyncImage(
                                    model = track.albumArtUri, 
                                    contentDescription = null, 
                                    contentScale = ContentScale.Crop, 
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(48.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(track.title, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(track.artist, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
