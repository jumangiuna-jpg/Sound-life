package com.mireproductor.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PlayerScreen(onClose: () -> Unit) {
    BackHandler { onClose() }
    val track = PlayerHub.currentTrack
    val context = LocalContext.current
    val fallback = Color(0xFF2A2A2A)
    val tint by produceState(fallback, track?.id) {
        value = if (track == null) {
            fallback
        } else {
            withContext(Dispatchers.Default) {
                val bmp = ArtLoader.load(context, track, 400)
                if (bmp != null) ArtLoader.dominant(bmp) else fallback
            }
        }
    }
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableStateOf(0f) }
    val duration = PlayerHub.durationMs.coerceAtLeast(1L)
    val shown = if (dragging) dragValue else PlayerHub.positionMs.toFloat()

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(tint, Color.Black)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .padding(horizontal = 24.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.KeyboardArrowDown, "Cerrar", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Text("Reproduciendo", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { }) {
                Icon(Icons.Rounded.MoreVert, "Más", tint = Color.White)
            }
        }
        Spacer(Modifier.height(24.dp))
        TrackArt(track, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)), px = 800)
        Spacer(Modifier.height(32.dp))
        Text(
            track?.title ?: "",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            track?.artist ?: "",
            color = Ytm.TextLo,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(16.dp))
        Slider(
            value = shown.coerceIn(0f, duration.toFloat()),
            onValueChange = { dragging = true; dragValue = it },
            onValueChangeFinished = {
                PlayerHub.seekTo(dragValue.toLong())
                dragging = false
            },
            valueRange = 0f..duration.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color(0x44FFFFFF)
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(shown.toLong()), color = Ytm.TextLo, fontSize = 12.sp)
            Text(formatTime(PlayerHub.durationMs), color = Ytm.TextLo, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { PlayerHub.toggleShuffle() }) {
                Icon(
                    Icons.Rounded.Shuffle,
                    "Aleatorio",
                    tint = if (PlayerHub.shuffle) Color.White else Ytm.TextLo
                )
            }
            IconButton(onClick = { PlayerHub.previous() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Rounded.SkipPrevious, "Anterior", tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { PlayerHub.togglePlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (PlayerHub.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    "Reproducir o pausar",
                    tint = Color.Black,
                    modifier = Modifier.size(40.dp)
                )
            }
            IconButton(onClick = { PlayerHub.next() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Rounded.SkipNext, "Siguiente", tint = Color.White, modifier = Modifier.size(40.dp))
            }
            IconButton(onClick = { PlayerHub.cycleRepeat() }) {
                Icon(
                    if (PlayerHub.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    "Repetir",
                    tint = if (PlayerHub.repeatMode == Player.REPEAT_MODE_OFF) Ytm.TextLo else Color.White
                )
            }
        }
    }
}
