package com.mireproductor.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object RestManager {
    private const val PREFS_NAME = "rest_prefs"
    private const val KEY_END_TIME = "rest_end_time"
    
    // ESTADO GLOBAL PARA SABER SI ESTÁ BLOQUEADO
    var isResting by mutableStateOf(false)

    fun setRestTime(context: Context, minutes: Int) {
        val endTime = System.currentTimeMillis() + (minutes * 60 * 1000)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putLong(KEY_END_TIME, endTime).apply()
        isResting = true
    }
    fun getRemainingTime(context: Context): Long {
        val endTime = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_END_TIME, 0)
        val now = System.currentTimeMillis()
        val diff = if (endTime > now) endTime - now else 0
        if (diff == 0L) isResting = false
        return diff
    }
    fun checkStatus(context: Context) {
        isResting = getRemainingTime(context) > 0
    }
}
