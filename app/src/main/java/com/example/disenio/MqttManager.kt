package com.example.disenio

import android.util.Log
import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.MqttGlobalPublishFilter.ALL
import com.hivemq.client.mqtt.MqttClientState
import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish
import java.nio.charset.StandardCharsets
import java.time.LocalDate

object MqttManager {
    private const val HOST = "7cb9f18d3e9a47f5b431527eec8753a5.s1.eu.hivemq.cloud"
    private const val USERNAME = "tristan"
    private const val PASSWORD = "Tris12345"
    private const val PORT = 8883

    const val TOPICO_SERVO = "control-servo"
    const val TOPICO_BOMBA = "control-bomba"
    const val TOPICO_LLUVIA = "sensor-lluvia"
    const val TOPICO_HUMEDAD = "sensor-humedad"
    const val TOPICO_NIVEL = "sensor-nivel"
    const val TOPICO_ESTADO_BOMBA = "estado-bomba"
    const val TOPICO_MODO_SERVO = "modo-servo"
    const val TOPICO_MODO_BOMBA = "modo-bomba"

    private val client = MqttClient.builder()
        .useMqttVersion5()
        .serverHost(HOST)
        .serverPort(PORT)
        .sslWithDefaultConfig()
        .buildBlocking()

    private val topicosSuscritos = mutableSetOf<String>()

    fun connect(): Boolean {
        return try {
            val result = client.connectWith()
                .simpleAuth()
                .username(USERNAME)
                .password(StandardCharsets.UTF_8.encode(PASSWORD))
                .applySimpleAuth()
                .send()
            Log.d("MQTT", "Conectado: ${result.reasonCode}")
            true
        } catch (e: Exception) {
            Log.e("MQTT", "Fallo conexión: ${e.message}")
            false
        }
    }

    fun reconectarSiEsNecesario(): Boolean {
        if (client.state != MqttClientState.CONNECTED) {
            Log.d("MQTT", "Reconexión necesaria...")
            return connect()
        }
        return true
    }

    fun disconnect() {
        if (client.state == MqttClientState.CONNECTED) {
            client.disconnect()
            Log.d("MQTT", "Desconectado")
        }
    }

    fun publish(topic: String, message: String) {
        if (client.state == MqttClientState.CONNECTED) {
            client.publishWith()
                .topic(topic)
                .payload(StandardCharsets.UTF_8.encode(message))
                .send()
            Log.d("MQTT", "Publicado '$message' en '$topic'")
        }
    }

    fun subscribe(topic: String, onMessageReceived: (topic: String, message: String) -> Unit) {
        if (!topicosSuscritos.contains(topic) && client.state == MqttClientState.CONNECTED) {
            client.subscribeWith()
                .topicFilter(topic)
                .qos(MqttQos.AT_LEAST_ONCE)
                .send()

            topicosSuscritos.add(topic)

            Thread {
                val stream = client.publishes(ALL)
                while (client.state == MqttClientState.CONNECTED) {
                    val publish: Mqtt5Publish = stream.receive()
                    val receivedTopic = publish.topic.toString()
                    val payload = String(publish.payloadAsBytes, StandardCharsets.UTF_8)

                    if (receivedTopic == topic) {
                        onMessageReceived(receivedTopic, payload)
                    }
                }
            }.start()
        }
    }

    fun iniciarRastreoConsumoAgua() {
        var tiempoInicio: Long? = null

        subscribe(TOPICO_ESTADO_BOMBA) { _, mensaje ->
            val tiempoActual = System.currentTimeMillis()

            if (mensaje == "1") {
                tiempoInicio = tiempoActual
            } else if (mensaje == "0") {
                tiempoInicio?.let { inicio ->
                    val duracionMs = tiempoActual - inicio
                    val minutosEncendido = (duracionMs / 60000.0).toInt().coerceAtLeast(1)
                    tiempoInicio = null

                    val flujoLitrosPorMinuto = 100f / 60f
                    RegistroFirebase.actualizarConsumoAgua(
                        LocalDate.now(),
                        minutosEncendido,
                        flujoLitrosPorMinuto
                    )
                }
            }
        }
    }
}