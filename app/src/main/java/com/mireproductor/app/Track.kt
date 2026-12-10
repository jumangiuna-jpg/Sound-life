package com.mireproductor.app

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

data class Track(val title: String, val artist: String, val uri: Uri, val albumArtUri: Uri?, val isVideo: Boolean) {
    fun toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(uri.toString()).setUri(uri)
        .setMediaMetadata(MediaMetadata.Builder().setTitle(title).setArtist(artist).setArtworkUri(albumArtUri).build())
        .build()
}

class LocalMediaLoader(private val context: Context) {
    fun loadAudio(): List<Track> {
        val tracks = mutableListOf<Track>()
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM_ID, MediaStore.Audio.Media.DATA)
        val cursor = try {
            context.contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, null, null, null)
        } catch (e: Exception) { null }

        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val dataCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            while (it.moveToNext()) {
                val path = (it.getString(dataCol) ?: "").lowercase()
                // FILTRO ESTRICTO: Solo formatos de audio válidos y fuera de apps de mensajería
                val validExt = listOf(".mp3", ".wav", ".m4a", ".flac", ".ogg", ".aac")
                if (path.contains("whatsapp") || path.contains("telegram") || path.contains("voice") || path.contains("grabaci") || validExt.none { ext -> path.endsWith(ext) }) continue
                
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, it.getLong(idCol))
                val albumArtUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), it.getLong(albumIdCol))
                tracks.add(Track(it.getString(titleCol) ?: "Desconocido", it.getString(artistCol) ?: "Desconocido", uri, albumArtUri, false))
            }
        }
        return tracks
    }

    fun loadVideo(): List<Track> {
        val tracks = mutableListOf<Track>()
        val projection = arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.TITLE, MediaStore.Video.Media.DATA)
        val cursor = try {
            context.contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, projection, null, null, null)
        } catch (e: Exception) { null }

        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
            val dataCol = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            while (it.moveToNext()) {
                val path = (it.getString(dataCol) ?: "").lowercase()
                // FILTRO ESTRICTO para videos
                val validExt = listOf(".mp4", ".mkv", ".avi", ".webm", ".3gp")
                if (path.contains("whatsapp") || path.contains("telegram") || validExt.none { ext -> path.endsWith(ext) }) continue
                
                val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, it.getLong(idCol))
                tracks.add(Track(it.getString(titleCol) ?: "Video", "Video local", uri, null, true))
            }
        }
        return tracks
    }
}
