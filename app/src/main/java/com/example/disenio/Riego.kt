package com.example.disenio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disenio.ui.theme.*
import kotlin.math.sin

class Riego : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DisenioTheme {
                AppRiego()
            }
        }
    }
}

@Composable
fun AppRiego() {
    val context = LocalContext.current

    val autoBomba = remember { mutableStateOf(PreferencesHelper.recuperarModo(context, "autoBomba")) }
    val autoServo = remember { mutableStateOf(PreferencesHelper.recuperarModo(context, "autoServo")) }
    val manualBomba = remember { mutableStateOf(PreferencesHelper.recuperarModo(context, "manualBomba")) }
    val manualServo = remember { mutableStateOf(PreferencesHelper.recuperarModo(context, "manualServo")) }
    val nivelAgua = AppState.nivelAgua.value
    LaunchedEffect(Unit) {
        MqttManager.reconectarSiEsNecesario()

        when {
            autoBomba.value -> MqttManager.publish(MqttManager.TOPICO_BOMBA, "auto")
            manualBomba.value -> MqttManager.publish(MqttManager.TOPICO_BOMBA, "1")
            else -> MqttManager.publish(MqttManager.TOPICO_BOMBA, "0")
        }

        when {
            autoServo.value -> MqttManager.publish(MqttManager.TOPICO_SERVO, "auto")
            manualServo.value -> MqttManager.publish(MqttManager.TOPICO_SERVO, "1")
            else -> MqttManager.publish(MqttManager.TOPICO_SERVO, "0")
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
            item { InfoCardRiego() }
            item { InfoCardAguaRiego(nivelAgua) }
            item { SwitchRiego(autoBomba, MqttManager, manualBomba) }
            item { SwitchCompuerta(autoServo, MqttManager, manualServo) }
            item { InfoCardBotonRegar(manualBomba, MqttManager, autoBomba) }
            item { InfoCardBotonAbrir(manualServo, MqttManager, autoServo) }
        }
    }
}

@Composable
fun SeccionRiego(texto: String, color: androidx.compose.ui.graphics.Color) {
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
fun InfoCardRiego() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorSecundario
        )
    ) {
        Text(
            text = "Riego",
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
fun InfoCardAguaRiego(nivelAgua: Float = 0.87f) {
    val infiniteTransition = rememberInfiniteTransition()
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorTerciario
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(nivelAgua)
                        .align(Alignment.BottomCenter)
                        .drawWithContent {
                            drawContent()
                            
                            for (i in 0..3) {
                                drawPath(
                                    path = Path().apply {
                                        val waveHeight = 15f
                                        val waveLength = size.width / 2

                                        moveTo(0f, size.height)

                                        for (x in 0..size.width.toInt() step 10) {
                                            val y =
                                                waveHeight * sin(waveOffset + x.toFloat() / waveLength * 2 * Math.PI.toFloat())
                                            lineTo(x.toFloat(), y)
                                        }

                                        lineTo(size.width, size.height)
                                        close()
                                    },
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            colorSecundario.copy(alpha = 0.9f),
                                            colorSecundario.copy(alpha = 0.7f)
                                        ),
                                        startY = 0f,
                                        endY = 50f
                                    ),
                                    alpha = 0.6f
                                )
                            }
                        }
                        .background(
                            colorSecundario,
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                ) {
                    Text(
                        text = "${(nivelAgua * 100).toInt()}%",
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                        style = TextStyle(
                            fontSize = 48.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontFamily = miFuente,
                            shadow = Shadow(
                                color = MaterialTheme.colorScheme.onPrimary,
                                offset = Offset(2f, 2f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Disponible: ${(nivelAgua * 100).toInt()}%",
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = miFuente
                    )
                )
            }
        }
    }
}

@Composable
fun SwitchRiego(autoBomba: MutableState<Boolean>, mqttManager: MqttManager, manualBomba: MutableState<Boolean>) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Riego automático", style = TextStyle(fontSize = 18.sp, color = androidx.compose.ui.graphics.Color.Black, fontFamily = miFuente))
        Switch(
            checked = autoBomba.value,
            onCheckedChange = {
                autoBomba.value = it
                PreferencesHelper.guardarModo(context, "autoBomba", it)

                mqttManager.publish(MqttManager.TOPICO_BOMBA, if (it) "auto" else "0")

                if (it) {
                    manualBomba.value = false
                    PreferencesHelper.guardarModo(context, "manualBomba", false)
                }

            }
        )
    }
}

@Composable
fun SwitchCompuerta(autoServo: MutableState<Boolean>, mqttManager: MqttManager, manualServo: MutableState<Boolean>) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Compuerta automatica", style = TextStyle(fontSize = 18.sp, color = androidx.compose.ui.graphics.Color.Black, fontFamily = miFuente))
        Switch(
            checked = autoServo.value,
            onCheckedChange = {
                autoServo.value = it
                PreferencesHelper.guardarModo(context, "autoServo", it)

                mqttManager.publish(MqttManager.TOPICO_SERVO, if (it) "auto" else "0")

                if (it) {
                    manualServo.value = false
                    PreferencesHelper.guardarModo(context, "manualServo", false)
                }

            }
        )
    }
}

@Composable
fun InfoCardBotonRegar(manualBomba: MutableState<Boolean>, mqttManager: MqttManager, autoBomba: MutableState<Boolean>) {
    val context = LocalContext.current
    val textoBoton = if (manualBomba.value) "Apagar bomba" else "Encender bomba"
    val icono = if (manualBomba.value) R.drawable.gotano else R.drawable.water_drop_24dp_ffffff_fill0_wght400_grad0_opsz24
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                manualBomba.value = !manualBomba.value
                PreferencesHelper.guardarModo(context, "manualBomba", manualBomba.value)

                mqttManager.publish(MqttManager.TOPICO_BOMBA, if (manualBomba.value) "1" else "0")

                if (manualBomba.value) {
                    autoBomba.value = false
                    PreferencesHelper.guardarModo(context, "autoBomba", false)
                }
            },
        colors = CardDefaults.cardColors(containerColor = colorTerciario),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(
                        colorSecundario,
                        shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    )
            )
            Icon(
                painter = painterResource(id = icono),
                contentDescription = "yy",
                tint = androidx.compose.ui.graphics.Color.Black,
                modifier = Modifier
                    .padding(start = 12.dp, end = 8.dp)
                    .size(24.dp)
                    .align(Alignment.CenterVertically)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textoBoton,
                    style = TextStyle(
                        fontSize = 18.sp,
                        color = androidx.compose.ui.graphics.Color.Black,
                        fontFamily = miFuente
                    )
                )
            }
        }
    }
}

@Composable
fun InfoCardBotonAbrir(manualServo: MutableState<Boolean>, mqttManager: MqttManager, autoServo: MutableState<Boolean>) {
    val context = LocalContext.current
    val textoBoton = if (manualServo.value) "Cerrar compuerta" else "Abrir compuerta"
    val icono = if (manualServo.value) R.drawable.cerrado else R.drawable.abrir
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                manualServo.value = !manualServo.value
                PreferencesHelper.guardarModo(context, "manualServo", manualServo.value)

                mqttManager.publish(MqttManager.TOPICO_SERVO, if (manualServo.value) "1" else "0")

                if (manualServo.value) {
                    autoServo.value = false
                    PreferencesHelper.guardarModo(context, "autoServo", false)
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = colorTerciario
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(
                        colorSecundario,
                        shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    )
            )

            Icon(
                painter = painterResource(id = icono),
                contentDescription = "yy",
                tint = androidx.compose.ui.graphics.Color.Black,
                modifier = Modifier
                    .padding(start = 12.dp, end = 8.dp)
                    .size(24.dp)
                    .align(Alignment.CenterVertically)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textoBoton,
                    style = TextStyle(
                        fontSize = 18.sp,
                        color = androidx.compose.ui.graphics.Color.Black,
                        fontFamily = miFuente
                    )
                )
            }
        }
    }
}
