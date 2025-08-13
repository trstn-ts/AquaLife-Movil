package com.example.disenio

import android.app.Application
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        Thread {
            if (MqttManager.reconectarSiEsNecesario()) {
                MqttManager.iniciarRastreoConsumoAgua()

                MqttManager.subscribe(MqttManager.TOPICO_NIVEL) { _, message ->
                    val distancia = message.toFloatOrNull() ?: return@subscribe
                    val porcentaje = ((distancia - 2f) / (20f - 2f)).coerceIn(0f, 1f)
                    AppState.nivelAgua.value = 1f - porcentaje
                }

                MqttManager.subscribe(MqttManager.TOPICO_HUMEDAD) { _, message ->
                    val raw = message.toIntOrNull() ?: return@subscribe
                    val porcentaje = ((4095 - raw) / 4095f * 100).toInt().coerceIn(0, 100)
                    AppState.humedad.value = porcentaje
                }

                MqttManager.subscribe(MqttManager.TOPICO_ESTADO_BOMBA) { _, message ->
                    if (message == "1") {
                        val timestamp = System.currentTimeMillis()
                        val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
                        AppState.ultimoRiego.value = fecha
                    }
                }
            }
        }.start()
    }
}

object AppState {
    val nivelAgua = mutableFloatStateOf(0.87f)
    val humedad = mutableStateOf(68)
    val ultimoRiego = mutableStateOf("20-07-2025")
}
