package com.tesis.multimedia.ui.juegos

import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tesis.multimedia.R
import com.tesis.multimedia.model.Progreso
import com.tesis.multimedia.model.QuizPregunta
import com.tesis.multimedia.viewmodel.AuthViewModel
import com.tesis.multimedia.viewmodel.ProgresoViewModel
import kotlinx.coroutines.delay

@Composable
fun JuegoQuiz(
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: ProgresoViewModel = viewModel()
) {
    val context = LocalContext.current

    // 🎵 Sonidos de feedback
    val soundPool = remember { SoundPool.Builder().setMaxStreams(3).build() }
    val soundCorrecto = remember { soundPool.load(context, R.raw.correct, 1) }
    val soundIncorrecto = remember { soundPool.load(context, R.raw.wrong, 1) }
    val soundCompleto = remember { soundPool.load(context, R.raw.complete, 1) }

    // Lista de preguntas con imagen + sonido
    val preguntas = listOf(
        QuizPregunta(
            imagen = R.drawable.perro,
            sonido = R.raw.perro,
            opciones = listOf("Perro", "Gato", "Vaca"),
            respuestaCorrecta = "Perro"
        ),
        QuizPregunta(
            imagen = R.drawable.gato,
            sonido = R.raw.gato,
            opciones = listOf("Gato", "Perro", "Vaca"),
            respuestaCorrecta = "Gato"
        ),
        QuizPregunta(
            imagen = R.drawable.vaca,
            sonido = R.raw.vaca,
            opciones = listOf("Vaca", "Gato", "Perro"),
            respuestaCorrecta = "Vaca"
        )
    )

    // Estado del juego
    var indicePregunta by remember { mutableStateOf(0) }
    var respuestasCorrectas by remember { mutableStateOf(0) }
    var juegoTerminado by remember { mutableStateOf(false) }
    var estrellas by remember { mutableStateOf(0) }

    // Modal de instrucciones
    var mostrarModal by remember { mutableStateOf(true) }

    // Tiempo
    var tiempoInicio by remember { mutableStateOf<Long?>(null) }
    var tiempoTranscurrido by remember { mutableStateOf(0L) }

    // Actualizar cronómetro
    LaunchedEffect(juegoTerminado, mostrarModal) {
        while (!juegoTerminado && !mostrarModal) {
            delay(1000)
            tiempoInicio?.let {
                tiempoTranscurrido = System.currentTimeMillis() - it
            }
        }
    }

    // Contenido de la pantalla
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 🔙 Botón volver
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.Start)) {
            Text("⬅️ Volver")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("📝 Juego de Sonidos", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (!mostrarModal) {
            if (!juegoTerminado) {
                Text("Pregunta ${indicePregunta + 1} de ${preguntas.size}")
                Text("Tiempo: ${tiempoTranscurrido / 1000} s")
                Spacer(modifier = Modifier.height(16.dp))

                val pregunta = preguntas[indicePregunta]

                // Imagen
                Image(
                    painter = painterResource(id = pregunta.imagen),
                    contentDescription = "Imagen de pregunta",
                    modifier = Modifier.size(200.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Botón para reproducir sonido
                Button(onClick = {
                    val mp = MediaPlayer.create(context, pregunta.sonido)
                    mp.start()
                }) {
                    Text("🔊 Escuchar sonido")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Opciones
                pregunta.opciones.forEach { opcion ->
                    Button(
                        onClick = {
                            if (opcion == pregunta.respuestaCorrecta) {
                                respuestasCorrectas++
                                soundPool.play(soundCorrecto, 1f, 1f, 0, 0, 1f)
                            } else {
                                soundPool.play(soundIncorrecto, 1f, 1f, 0, 0, 1f)
                            }

                            if (indicePregunta < preguntas.size - 1) {
                                indicePregunta++
                            } else {
                                juegoTerminado = true
                                val duracionSegundos = (tiempoTranscurrido / 1000).toInt()

                                // ⭐ Calcular estrellas
                                estrellas = when {
                                    respuestasCorrectas == preguntas.size && duracionSegundos <= 30 -> 3
                                    respuestasCorrectas >= preguntas.size - 1 && duracionSegundos <= 60 -> 2
                                    else -> 1
                                }

                                // Guardar progreso en Room
                                viewModel.insertar(
                                    Progreso(
                                        usuarioId = authViewModel.usuarioActual?.id ?: 0,
                                        juego = "Quiz",
                                        puntaje = estrellas,
                                        intentos = respuestasCorrectas,
                                        tiempo = tiempoTranscurrido,
                                        fecha = System.currentTimeMillis()
                                    )
                                )

                                soundPool.play(soundCompleto, 1f, 1f, 0, 0, 1f)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(4.dp)
                    ) {
                        Text(opcion)
                    }
                }
            }

            // 🎉 Resultado final
            AnimatedVisibility(
                visible = juegoTerminado,
                enter = fadeIn() + scaleIn()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉 Juego Terminado")
                    Text("Respuestas correctas: $respuestasCorrectas / ${preguntas.size}")
                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        repeat(estrellas) { Text("⭐", style = MaterialTheme.typography.headlineLarge) }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (estrellas) {
                            3 -> "¡Excelente! Todas correctas y rápido 🎯"
                            2 -> "Muy bien, pero puedes mejorar ⏳"
                            else -> "¡Sigue practicando! 💪"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = {
                        indicePregunta = 0
                        respuestasCorrectas = 0
                        juegoTerminado = false
                        tiempoTranscurrido = 0L
                        estrellas = 0
                        mostrarModal = true
                    }) {
                        Text("Reiniciar Quiz")
                    }
                }
            }
        }
    }

    // 📖 Modal de instrucciones
    if (mostrarModal) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                Button(onClick = {
                    mostrarModal = false
                    tiempoInicio = System.currentTimeMillis()
                }) {
                    Text("Comenzar ▶️")
                }
            },
            title = { Text("📖 Instrucciones") },
            text = {
                Column {
                    Text("Escucha el sonido y selecciona el animal correcto.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("⭐ 3 estrellas → Todas correctas y rápido (≤30s)")
                    Text("⭐ 2 estrellas → Casi todas correctas y ≤60s")
                    Text("⭐ 1 estrella → Completó el quiz con más tiempo/errores")
                }
            }
        )
    }
}
