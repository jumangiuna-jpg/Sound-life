package com.mireproductor.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ArtLoader {
    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }
    private val missing = HashSet<Long>()

    suspend fun load(context: Context, track: Track, px: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${track.id}_$px"
        cache.get(key)?.let { return@withContext it }
        synchronized(missing) { if (missing.contains(track.id)) return@withContext null }
        var bmp: Bitmap? = null
        if (Build.VERSION.SDK_INT >= 29) {
            bmp = try {
                context.contentResolver.loadThumbnail(track.uri, Size(px, px), null)
            } catch (e: Exception) {
                null
            }
        }
        if (bmp == null) bmp = readEmbedded(context, track, px)
        if (bmp != null) {
            cache.put(key, bmp)
        } else {
            synchronized(missing) { missing.add(track.id) }
        }
        bmp
    }

    private fun readEmbedded(context: Context, track: Track, px: Int): Bitmap? {
        val r = MediaMetadataRetriever()
        try {
            r.setDataSource(context, track.uri)
            val data = r.embeddedPicture ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= px) sample *= 2
            val real = BitmapFactory.Options().apply { inSampleSize = sample }
            return BitmapFactory.decodeByteArray(data, 0, data.size, real)
        } catch (e: Exception) {
            return null
        } finally {
            try { r.release() } catch (e: Exception) { }
        }
    }

    fun dominant(bitmap: Bitmap): Color {
        val fallback = Color(0xFF2A2A2A)
        try {
            val soft = bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return fallback
            val one = Bitmap.createScaledBitmap(soft, 1, 1, true)
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(one.getPixel(0, 0), hsv)
            hsv[1] = (hsv[1] * 1.1f).coerceAtMost(1f)
            hsv[2] = (hsv[2] * 0.55f).coerceIn(0.2f, 0.45f)
            return Color(android.graphics.Color.HSVToColor(hsv))
        } catch (e: Exception) {
            return fallback
        }
    }
}

@Composable
fun TrackArt(track: Track?, modifier: Modifier = Modifier, px: Int = 256) {
    val context = LocalContext.current
    val bmp by produceState<Bitmap?>(null, track?.id, px) {
        value = if (track == null) null else ArtLoader.load(context, track, px)
    }
    Box(
        modifier.background(Brush.linearGradient(listOf(Color(0xFF3A3A3A), Color(0xFF1C1C1C)))),
        contentAlignment = Alignment.Center
    ) {
        val b = bmp
        if (b != null) {
            Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Rounded.MusicNote, null, tint = Color(0x66FFFFFF), modifier = Modifier.fillMaxSize(0.45f))
        }
    }
}
