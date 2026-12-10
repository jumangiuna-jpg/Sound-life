package com.mireproductor.app

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val addedAt: Long,
    val uri: Uri
)

object MediaRepository {
    private const val MIN_DURATION_MS = 15000L

    fun loadTracks(context: Context): List<Track> {
        val collection: Uri = if (Build.VERSION.SDK_INT >= 29) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.IS_RINGTONE,
            MediaStore.Audio.Media.IS_NOTIFICATION,
            MediaStore.Audio.Media.IS_ALARM
        )
        val list = ArrayList<Track>()
        try {
            context.contentResolver.query(collection, projection, null, null, null)?.use { c ->
                val iId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val iTitle = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val iArtist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val iAlbum = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val iDur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val iAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val iRing = c.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_RINGTONE)
                val iNoti = c.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_NOTIFICATION)
                val iAlarm = c.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_ALARM)
                while (c.moveToNext()) {
                    val duration = c.getLong(iDur)
                    if (duration < MIN_DURATION_MS) continue
                    if (c.getInt(iRing) != 0 || c.getInt(iNoti) != 0 || c.getInt(iAlarm) != 0) continue
                    val id = c.getLong(iId)
                    list.add(
                        Track(
                            id = id,
                            title = clean(c.getString(iTitle), "Sin título"),
                            artist = clean(c.getString(iArtist), "Artista desconocido"),
                            album = clean(c.getString(iAlbum), "Álbum desconocido"),
                            durationMs = duration,
                            addedAt = c.getLong(iAdded),
                            uri = ContentUris.withAppendedId(collection, id)
                        )
                    )
                }
            }
        } catch (e: Exception) {
        }
        return list.sortedBy { it.title.lowercase() }
    }

    private fun clean(value: String?, fallback: String): String {
        val v = value?.trim()
        return if (v.isNullOrEmpty() || v == MediaStore.UNKNOWN_STRING) fallback else v
    }
}
