package com.mireproductor.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object MediaCache {
    var audioList by mutableStateOf<List<Track>>(emptyList())
        private set
    var videoList by mutableStateOf<List<Track>>(emptyList())
        private set
    var isLoaded by mutableStateOf(false)
        private set

    fun load(context: Context) {
        if (isLoaded) return // Si ya cargó, no volver a buscar (evita cierres)
        
        CoroutineScope(Dispatchers.IO).launch {
            val loader = LocalMediaLoader(context.applicationContext)
            audioList = loader.loadAudio()
            videoList = loader.loadVideo()
            isLoaded = true
        }
    }
}
