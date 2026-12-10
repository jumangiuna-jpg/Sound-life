package com.mireproductor.app

import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

object PlayerHub {
    private var controller: MediaController? = null
    private var appContext: Context? = null
    private var connecting = false
    private var byId: Map<Long, Track> = emptyMap()

    var currentTrack by mutableStateOf<Track?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableStateOf(0L)
        private set
    var durationMs by mutableStateOf(0L)
        private set
    var shuffle by mutableStateOf(false)
        private set
    var repeatMode by mutableStateOf(Player.REPEAT_MODE_OFF)
        private set

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            sync()
        }

        override fun onPlayerError(error: PlaybackException) {
            val c = controller ?: return
            if (c.hasNextMediaItem()) {
                c.seekToNextMediaItem()
                c.prepare()
                c.play()
            }
        }
    }

    fun connect(context: Context) {
        val app = context.applicationContext
        appContext = app
        if (controller?.isConnected == true || connecting) return
        connecting = true
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        future.addListener({
            connecting = false
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                sync()
            } catch (e: Exception) {
                controller = null
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun ctl(): MediaController? {
        val c = controller
        if (c != null && c.isConnected) return c
        appContext?.let { connect(it) }
        return null
    }

    fun setLibrary(list: List<Track>) {
        byId = list.associateBy { it.id }
        sync()
    }

    private fun sync() {
        val c = controller ?: return
        if (!c.isConnected) return
        val id = c.currentMediaItem?.mediaId?.toLongOrNull()
        currentTrack = if (id == null) null else byId[id]
        isPlaying = c.isPlaying
        shuffle = c.shuffleModeEnabled
        repeatMode = c.repeatMode
        val d = c.duration
        durationMs = if (d > 0) d else (currentTrack?.durationMs ?: 0L)
        positionMs = c.currentPosition.coerceAtLeast(0L)
    }

    fun refreshPosition() {
        val c = controller ?: return
        if (!c.isConnected) return
        positionMs = c.currentPosition.coerceAtLeast(0L)
        val d = c.duration
        if (d > 0) durationMs = d
    }

    private fun toItem(t: Track): MediaItem =
        MediaItem.Builder()
            .setMediaId(t.id.toString())
            .setUri(t.uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(t.title)
                    .setArtist(t.artist)
                    .setAlbumTitle(t.album)
                    .build()
            )
            .build()

    fun play(list: List<Track>, index: Int) {
        val c = ctl() ?: return
        if (index !in list.indices) return
        c.setMediaItems(list.map { toItem(it) }, index, 0L)
        c.prepare()
        c.play()
        sync()
    }

    fun playShuffled(list: List<Track>) {
        if (list.isNotEmpty()) play(list.shuffled(), 0)
    }

    fun togglePlay() {
        val c = ctl() ?: return
        if (c.playWhenReady && c.playbackState != Player.STATE_ENDED) c.pause() else c.play()
    }

    fun next() {
        val c = ctl() ?: return
        if (c.hasNextMediaItem()) c.seekToNextMediaItem()
    }

    fun previous() {
        val c = ctl() ?: return
        if (c.currentPosition > 3000 || !c.hasPreviousMediaItem()) c.seekTo(0L) else c.seekToPreviousMediaItem()
    }

    fun seekTo(ms: Long) {
        ctl()?.seekTo(ms)
        positionMs = ms
    }

    fun toggleShuffle() {
        val c = ctl() ?: return
        c.shuffleModeEnabled = !c.shuffleModeEnabled
    }

    fun cycleRepeat() {
        val c = ctl() ?: return
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }
}
