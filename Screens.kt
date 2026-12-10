package com.mireproductor.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun AppTopBar(onSearch: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(Ytm.Red),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "Sound Life",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSearch) {
            Icon(Icons.Rounded.Search, "Buscar", tint = Color.White)
        }
    }
}

@Composable
private fun Hint(text: String) {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Ytm.TextLo, textAlign = TextAlign.Center)
    }
}

@Composable
fun HomeScreen(tracks: List<Track>, loading: Boolean, onSearch: () -> Unit) {
    val currentId = PlayerHub.currentTrack?.id
    val recent = remember(tracks) { tracks.sortedByDescending { it.addedAt }.take(20) }
    LazyColumn(
        Modifier.fillMaxSize().background(Ytm.Black),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item { AppTopBar(onSearch) }
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                YtmChip("Reproducir todo") { PlayerHub.play(tracks, 0) }
                YtmChip("Aleatorio") { PlayerHub.playShuffled(tracks) }
            }
        }
        if (tracks.isEmpty()) {
            item {
                Hint(if (loading) "Cargando tu música…" else "No encontramos canciones en tu teléfono.")
            }
        } else {
            item { SectionTitle("Añadido recientemente") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recent, key = { it.id }) { t ->
                        CoverCard(t) { PlayerHub.play(recent, recent.indexOf(t)) }
                    }
                }
            }
            item { SectionTitle("Tus canciones") }
            itemsIndexed(tracks, key = { _, t -> t.id }) { i, t ->
                SongRow(t, t.id == currentId) { PlayerHub.play(tracks, i) }
            }
        }
    }
}

@Composable
fun SearchScreen(tracks: List<Track>) {
    var query by remember { mutableStateOf("") }
    val currentId = PlayerHub.currentTrack?.id
    val results = remember(query, tracks) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            emptyList()
        } else {
            tracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
    }
    Column(Modifier.fillMaxSize().background(Ytm.Black)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Canciones, artistas o álbumes", color = Ytm.TextLo) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Ytm.TextLo) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, "Borrar", tint = Ytm.TextLo)
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Ytm.Surface,
                unfocusedContainerColor = Ytm.Surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        when {
            query.isBlank() -> Hint("Busca por canción, artista o álbum.")
            results.isEmpty() -> Hint("Sin resultados para $query.")
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                itemsIndexed(results, key = { _, t -> t.id }) { i, t ->
                    SongRow(t, t.id == currentId) { PlayerHub.play(results, i) }
                }
            }
        }
    }
}

@Composable
private fun GroupRow(name: String, songs: List<Track>, round: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackArt(
            songs.firstOrNull(),
            Modifier.size(56.dp).clip(if (round) CircleShape else RoundedCornerShape(6.dp)),
            px = 160
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text("${songs.size} canciones", color = Ytm.TextLo, fontSize = 13.sp)
        }
    }
}

@Composable
fun LibraryScreen(tracks: List<Track>) {
    var mode by remember { mutableStateOf(0) }
    var group by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = group != null) { group = null }

    val artists = remember(tracks) { tracks.groupBy { it.artist }.toList().sortedBy { it.first.lowercase() } }
    val albums = remember(tracks) { tracks.groupBy { it.album }.toList().sortedBy { it.first.lowercase() } }
    val groups = if (mode == 1) artists else albums
    val selected = group
    val shown: List<Track>? = when {
        selected != null -> groups.firstOrNull { it.first == selected }?.second ?: emptyList()
        mode == 0 -> tracks
        else -> null
    }
    val currentId = PlayerHub.currentTrack?.id

    LazyColumn(
        Modifier.fillMaxSize().background(Ytm.Black),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text(
                "Biblioteca",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                YtmChip("Canciones", mode == 0) { mode = 0; group = null }
                YtmChip("Artistas", mode == 1) { mode = 1; group = null }
                YtmChip("Álbumes", mode == 2) { mode = 2; group = null }
            }
        }
        if (selected != null) {
            item {
                Text(
                    "←  $selected",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { group = null }.padding(16.dp)
                )
            }
        }
        if (shown != null) {
            itemsIndexed(shown, key = { _, t -> t.id }) { i, t ->
                SongRow(t, t.id == currentId) { PlayerHub.play(shown, i) }
            }
        } else {
            items(groups, key = { it.first }) { g ->
                GroupRow(g.first, g.second, mode == 1) { group = g.first }
            }
        }
    }
}
