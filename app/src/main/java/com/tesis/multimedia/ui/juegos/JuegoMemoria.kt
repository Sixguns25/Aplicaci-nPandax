package com.tesis.multimedia.ui.juegos

import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tesis.multimedia.model.Progreso
import com.tesis.multimedia.viewmodel.ProgresoViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.tesis.multimedia.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun JuegoMemoria(
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: ProgresoViewModel = viewModel()
) {
    val context = LocalContext.current

    // 🎵 Sonidos
    val soundPool = remember { SoundPool.Builder().setMaxStreams(3).build() }
    val soundCorrecto = remember { soundPool.load(context, com.tesis.multimedia.R.raw.correct, 1) }
    val soundIncorrecto = remember { soundPool.load(context, com.tesis.multimedia.R.raw.wrong, 1) }
    val soundCompleto = remember { soundPool.load(context, com.tesis.multimedia.R.raw.complete, 1) }

    // Lista de cartas (pares de emojis)
    val emojis = listOf("🐶", "🐱", "🐰", "🐸")
    val cartas = remember { (emojis + emojis).shuffled(Random(System.currentTimeMillis())) }

    // Estado del juego
    var cartasVolteadas by remember { mutableStateOf(listOf<Int>()) }
    var cartasAdivinadas by remember { mutableStateOf(setOf<Int>()) }
    var intentos by remember { mutableStateOf(0) }
    var juegoTerminado by remember { mutableStateOf(false) }
    var estrellas by remember { mutableStateOf(0) }

    // Estado del modal de inicio
    var mostrarModal by remember { mutableStateOf(true) }

    // Tiempo de inicio y cronómetro
    var tiempoInicio by remember { mutableStateOf<Long?>(null) }
    var tiempoTranscurrido by remember { mutableStateOf(0L) }

    // Actualizar cronómetro cada segundo
    LaunchedEffect(juegoTerminado, mostrarModal) {
        while (!juegoTerminado && !mostrarModal) {
            delay(1000)
            tiempoInicio?.let {
                tiempoTranscurrido = System.currentTimeMillis() - it
            }
        }
    }

    // Pantalla principal
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔙 Botón para volver
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.Start)) {
            Text("⬅️ Volver")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("🎮 Juego de Memoria", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (!mostrarModal) {
            // Mostrar datos del juego
            Text("Intentos: $intentos")
            Text("Tiempo: ${tiempoTranscurrido / 1000} s")
            Spacer(modifier = Modifier.height(16.dp))

            // Tablero 2x4
            Column {
                for (fila in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (columna in 0..3) {
                            val index = fila * 4 + columna
                            if (index < cartas.size) {
                                CartaMemoria(
                                    contenido = cartas[index],
                                    visible = cartasVolteadas.contains(index) || cartasAdivinadas.contains(index),
                                    onClick = {
                                        if (!juegoTerminado &&
                                            !cartasVolteadas.contains(index) &&
                                            !cartasAdivinadas.contains(index)
                                        ) {
                                            cartasVolteadas = cartasVolteadas + index
                                            if (cartasVolteadas.size == 2) {
                                                intentos++
                                                if (cartas[cartasVolteadas[0]] == cartas[cartasVolteadas[1]]) {
                                                    cartasAdivinadas = cartasAdivinadas + cartasVolteadas
                                                    soundPool.play(soundCorrecto, 1f, 1f, 0, 0, 1f)
                                                } else {
                                                    soundPool.play(soundIncorrecto, 1f, 1f, 0, 0, 1f)
                                                }
                                                cartasVolteadas = emptyList()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (cartasAdivinadas.size == cartas.size && !juegoTerminado) {
                juegoTerminado = true
                val duracionSegundos = (tiempoTranscurrido / 1000).toInt()
                val pares = cartas.size / 2

                // ⭐ Calcular estrellas
                estrellas = when {
                    intentos <= pares * 2 && duracionSegundos <= 30 -> 3
                    intentos <= pares * 3 && duracionSegundos <= 60 -> 2
                    else -> 1
                }

                // Guardar en Room
                viewModel.insertar(
                    Progreso(
                        usuarioId = authViewModel.usuarioActual?.id ?: 0,
                        juego = "Memoria",
                        puntaje = estrellas,
                        intentos = intentos,
                        tiempo = tiempoTranscurrido,
                        fecha = System.currentTimeMillis()
                    )
                )

                // 🎵 Sonido de juego completado
                soundPool.play(soundCompleto, 1f, 1f, 0, 0, 1f)
            }

            // Mensaje final con animación
            AnimatedVisibility(
                visible = juegoTerminado,
                enter = fadeIn() + scaleIn()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉 ¡Felicidades! Has completado en $intentos intentos")
                    Spacer(modifier = Modifier.height(8.dp))

                    // Estrellas obtenidas
                    Row {
                        repeat(estrellas) {
                            Text("⭐", style = MaterialTheme.typography.headlineLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = when (estrellas) {
                            3 -> "¡Excelente! Rápido y con pocos intentos 🎯"
                            2 -> "Muy bien, pero puedes mejorar ⏳"
                            else -> "¡Sigue practicando, lo importante es completar! 💪"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = {
                        cartasVolteadas = emptyList()
                        cartasAdivinadas = emptySet()
                        intentos = 0
                        juegoTerminado = false
                        tiempoTranscurrido = 0L
                        estrellas = 0
                        mostrarModal = true // volver a mostrar instrucciones
                    }) {
                        Text("Reiniciar")
                    }
                }
            }
        }
    }

    // 📖 Modal de instrucciones al inicio
    if (mostrarModal) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                Button(onClick = {
                    mostrarModal = false
                    tiempoInicio = System.currentTimeMillis() // iniciar cronómetro al empezar
                }) {
                    Text("Comenzar ▶️")
                }
            },
            title = { Text("📖 Instrucciones") },
            text = {
                Column {
                    Text("Encuentra los pares de cartas iguales.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("⭐ 3 estrellas → Rápido (≤30s) y con pocos intentos")
                    Text("⭐ 2 estrellas → Tiempo ≤60s o algunos intentos extra")
                    Text("⭐ 1 estrella → Completado con más intentos/tiempo")
                }
            }
        )
    }
}

@Composable
fun CartaMemoria(contenido: String, visible: Boolean, onClick: () -> Unit) {
    // Animación de giro
    val rotation by animateFloatAsState(
        targetValue = if (visible) 0f else 180f,
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(80.dp)
            .rotate(rotation)
            .background(
                color = if (visible) Color.Cyan else Color.Gray,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (visible) {
            Text(text = contenido, style = MaterialTheme.typography.headlineLarge)
        }
    }
}
