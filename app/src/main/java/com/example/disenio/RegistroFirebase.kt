package com.example.disenio

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object RegistroFirebase {

    private val db = FirebaseFirestore.getInstance()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun registrarLluviaSiNoExiste(fecha: LocalDate) {
        val fechaStr = fecha.format(formatter)
        val docRef = db.collection("lluvia").document(fechaStr)

        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                docRef.set(mapOf("huboLluvia" to true))
            }
        }
    }

    fun registrarRiegoSiNoExiste(fecha: LocalDate) {
        val fechaStr = fecha.format(formatter)
        val docRef = db.collection("riego").document(fechaStr)

        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                docRef.set(mapOf("huboRiego" to true))
            }
        }
    }

    fun inicializarGraficaMes() {
        val hoy = LocalDate.now()
        val mesActual = obtenerMesEnTexto(hoy)
        val docRef = db.collection("graficaLluvia").document(mesActual)

        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                val diasDelMes = hoy.lengthOfMonth()
                docRef.set(mapOf("totalDias" to diasDelMes, "diasConLluvia" to 0))
            }
        }
    }

    fun sumarDiaLluvioso(fecha: LocalDate) {
        val mesActual = obtenerMesEnTexto(fecha)
        val fechaStr = fecha.format(formatter)
        val docLluvia = db.collection("lluvia").document(fechaStr)

        docLluvia.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                docLluvia.set(mapOf("huboLluvia" to true)).addOnSuccessListener {
                    db.collection("graficaLluvia").document(mesActual)
                        .update("diasConLluvia", FieldValue.increment(1))
                }
            }
        }
    }

    fun actualizarConsumoAgua(fecha: LocalDate, minutosEncendido: Int, litrosPorMinuto: Float) {
        val litrosDia = litrosPorMinuto * minutosEncendido
        val mesActual = obtenerMesEnTexto(fecha)
        val docRef = db.collection("consumoAgua").document(mesActual)

        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                docRef.set(
                    mapOf(
                        "litrosDia" to litrosDia,
                        "litrosSemana" to litrosDia,
                        "litrosMes" to litrosDia
                    )
                )
            } else {
                val incremento = litrosDia.toDouble()
                docRef.update("litrosDia", FieldValue.increment(incremento))
                docRef.update("litrosSemana", FieldValue.increment(incremento))
                docRef.update("litrosMes", FieldValue.increment(incremento))
            }
        }
    }

    fun obtenerMesEnTexto(fecha: LocalDate): String {
        return fecha.month.getDisplayName(java.time.format.TextStyle.FULL, Locale("es"))
            .replaceFirstChar { it.lowercase() }
    }
}
