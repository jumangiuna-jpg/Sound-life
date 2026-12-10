package com.mireproductor.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RestScreen() {
    val context = LocalContext.current
    var remainingTime by remember { mutableStateOf(RestManager.getRemainingTime(context)) }
    var customMinutes by remember { mutableStateOf("") }

    // Actualizador del reloj
    LaunchedEffect(RestManager.isResting) {
        while (RestManager.isResting) {
            remainingTime = RestManager.getRemainingTime(context)
            if (remainingTime <= 0) {
                RestManager.isResting = false
                break
            }
            delay(1000)
        }
    }

    if (RestManager.isResting) {
        // BLOQUEO DEL BOTÓN ATRÁS
        BackHandler(enabled = true) { }
        
        Column(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black, Color(0xFF1A0A2E)))).padding(32.dp), 
            horizontalAlignment = Alignment.CenterHorizontally, 
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(120.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(32.dp))
            Text("Modo Descanso Activo", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Estás bloqueado. Usa este tiempo para descansar la vista.", color = TextSecondary, fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(64.dp))
            
            val totalSecs = remainingTime / 1000
            val timeString = String.format("%02d:%02d:%02d", totalSecs / 3600, (totalSecs % 3600) / 60, totalSecs % 60)
            Text(timeString, color = AccentPink, fontSize = 56.sp, fontWeight = FontWeight.Black)
        }
    } else {
        // CONFIGURACIÓN DEL DESCANSO
        Column(Modifier.fillMaxSize().background(BgDark).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(100.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Modo Descanso", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Bloquea la app para desconectarte.", color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp))
            
            OutlinedTextField(
                value = customMinutes, 
                onValueChange = { if (it.all { char -> char.isDigit() }) customMinutes = it }, 
                label = { Text("Minutos") }, 
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), 
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = AccentPurple),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { 
                    val mins = customMinutes.toIntOrNull() ?: 0
                    if (mins > 0) { RestManager.setRestTime(context, mins) } 
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp), 
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink), 
                shape = RoundedCornerShape(16.dp)
            ) { 
                Text("Iniciar Bloqueo", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp) 
            }
        }
    }
}
