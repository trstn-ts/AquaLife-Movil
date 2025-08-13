package com.example.disenio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disenio.ui.theme.DisenioTheme
import com.example.disenio.ui.theme.colorPrimario
import com.example.disenio.ui.theme.colorSecundario
import com.example.disenio.ui.theme.colorTerciario
import com.example.disenio.ui.theme.miFuente
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import java.time.LocalDate

class Estadisticas: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DisenioTheme {
                AppEstadis()
            }
        }
    }

}

@Composable
fun AppEstadis() {
    val fechasLluvia = remember { mutableStateListOf<String>() }
    val fechasRiego = remember { mutableStateListOf<String>() }
    val datosLluvia = remember { mutableStateListOf<Triple<String, Float, Float>>() }

    val consumoDiario = remember { mutableStateOf(0f) }
    val consumoSemanal = remember { mutableStateOf(0f) }
    val consumoMensual = remember { mutableStateOf(0f) }
    val mesActual = LocalDate.now().monthValue
    val nombreMes = when (mesActual) {
        1 -> "enero"
        2 -> "febrero"
        3 -> "marzo"
        4 -> "abril"
        5 -> "mayo"
        6 -> "junio"
        7 -> "julio"
        8 -> "agosto"
        9 -> "septiembre"
        10 -> "octubre"
        11 -> "noviembre"
        12 -> "diciembre"
        else -> "enero"
    }
    val ordenMeses = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    LaunchedEffect(Unit) {
        Firebase.firestore.collection("lluvia")
            .whereEqualTo("huboLluvia", true)
            .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { result ->
                fechasLluvia.clear()
                fechasLluvia.addAll(result.documents.map { it.id })
            }
        Firebase.firestore.collection("riego")
            .whereEqualTo("huboRiego", true)
            .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { result ->
                fechasRiego.clear()
                fechasRiego.addAll(result.documents.map { it.id })
            }
        Firebase.firestore.collection("graficaLluvia")
            .get()
            .addOnSuccessListener { result ->
                datosLluvia.clear()
                result.documents.forEach { doc ->
                    val mes = doc.id.replaceFirstChar { it.uppercase() }
                    val diasConLluvia = doc.getLong("diasConLluvia")?.toFloat() ?: 0f
                    val totalDias = doc.getLong("totalDias")?.toFloat() ?: 1f
                    datosLluvia.add(Triple(mes, diasConLluvia, totalDias))
                }
                datosLluvia.sortBy { triple -> ordenMeses.indexOf(triple.first) }
            }
        Firebase.firestore.collection("consumoAgua")
            .document(nombreMes)
            .get()
            .addOnSuccessListener { doc ->
                consumoDiario.value = doc.getDouble("litrosDia")?.toFloat() ?: 0f
                consumoSemanal.value = doc.getDouble("litrosSemana")?.toFloat() ?: 0f
                consumoMensual.value = doc.getDouble("litrosMes")?.toFloat() ?: 0f
            }
    }
    Scaffold(
        bottomBar = { BottomNavBar() }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorPrimario)
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "AquaLife",
                        style = TextStyle(
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontFamily = miFuente
                        )
                    )
                    Text(
                        text = "Monitoreo de sistema de riego",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            fontFamily = miFuente
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            item {
                InfoCardEstadis()
            }
            item {
                InfoCardEstadis2(fechasLluvia)
            }
            item {
                InfoCardEstadis3(fechasRiego)
            }
            item {
                InfoCardGraficaBarras(datosLluvia)
            }
            item {
                InfoCardEstadis4(litrosDia = consumoDiario.value, litrosSemana = consumoSemanal.value, litrosMes = consumoMensual.value)
            }
        }
    }
}

@Composable
fun SeccionEstadis(texto: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color)
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = texto,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = TextStyle(
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.surface,
                fontFamily = miFuente
            )
        )
    }
}

@Composable
fun InfoCardEstadis() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorSecundario
        )
    ) {
        Text(
            text = "Estadisticas",
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterHorizontally),
            style = TextStyle(
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onPrimary,
                fontFamily = miFuente
            )
        )
    }
}

@Composable
fun InfoCardEstadis2(fechasLluvia: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = colorTerciario)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Últimos días de lluvia:",
                style = TextStyle(
                    fontSize = 18.sp,
                    color = Color.Black,
                    fontFamily = miFuente
                )
            )

            Text(
                text = fechasLluvia.joinToString("\n") { "- $it" },
                style = TextStyle(
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontFamily = miFuente
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun InfoCardEstadis3(fechasRiego: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = colorTerciario)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Últimos días de riego:",
                style = TextStyle(
                    fontSize = 18.sp,
                    color = Color.Black,
                    fontFamily = miFuente
                )
            )

            Text(
                text = fechasRiego.joinToString("\n") { "- $it" },
                style = TextStyle(
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontFamily = miFuente
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun InfoCardGraficaBarras(datos: List<Triple<String, Float, Float>>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = colorTerciario)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Gráfica de lluvia",
                style = TextStyle(fontSize = 18.sp, color = Color.Black, fontFamily = miFuente)
            )

            datos.forEach { (mes, diasLluvia, totalDias) ->
                val proporcion = diasLluvia / totalDias

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = mes,
                        fontSize = 14.sp,
                        color = Color.Black,
                        fontFamily = miFuente
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .background(Color.LightGray)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(proporcion)
                                .background(colorSecundario)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCardEstadis4(litrosDia: Float, litrosSemana: Float, litrosMes: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = colorTerciario)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Consumo de agua:",
                style = TextStyle(fontSize = 18.sp, color = Color.Black, fontFamily = miFuente)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text("Hoy", fontSize = 14.sp, color = Color.Black, fontFamily = miFuente)
                Text("Esta semana", fontSize = 14.sp, color = Color.Black, fontFamily = miFuente)
                Text("Este mes", fontSize = 14.sp, color = Color.Black, fontFamily = miFuente)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text("${litrosDia}L", fontSize = 14.sp, color = colorSecundario, fontFamily = miFuente)
                Text("${litrosSemana}L", fontSize = 14.sp, color = colorSecundario, fontFamily = miFuente)
                Text("${litrosMes}L", fontSize = 14.sp, color = colorSecundario, fontFamily = miFuente)
            }
        }
    }
}


