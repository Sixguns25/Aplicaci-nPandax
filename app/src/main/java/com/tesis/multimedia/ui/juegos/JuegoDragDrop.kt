package com.tesis.multimedia.ui.juegos

import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tesis.multimedia.R
import com.tesis.multimedia.model.Progreso
import com.tesis.multimedia.viewmodel.AuthViewModel
import com.tesis.multimedia.viewmodel.ProgresoViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// Data class para bounds
private data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun contains(x: Float, y: Float) = x >= left && x <= right && y >= top && y <= bottom
}

@Composable
fun JuegoDragDrop(
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: ProgresoViewModel = viewModel()
) {
    val context = LocalContext.current

    // 🎵 Sonidos
    val soundPool = remember { SoundPool.Builder().setMaxStreams(3).build() }
    val soundCorrecto = remember { soundPool.load(context, R.raw.correct, 1) }
    val soundIncorrecto = remember { soundPool.load(context, R.raw.wrong, 1) }
    val soundCompleto = remember { soundPool.load(context, R.raw.complete, 1) }

    // Pares emoji -> palabra
    val pares = listOf("🐶" to "Perro", "🐱" to "Gato", "🐮" to "Vaca")

    // Estados del juego
    val targetBounds = remember { mutableStateMapOf<String, Bounds>() }
    val draggableStart = remember { mutableStateMapOf<String, Offset>() }
    val draggableSize = remember { mutableStateMapOf<String, IntSize>() }
    val offsets = remember { mutableStateMapOf<String, Offset>() }
    val matched = remember { mutableStateMapOf<String, String>() }

    var intentos by remember { mutableStateOf(0) }
    var juegoTerminado by remember { mutableStateOf(false) }
    var estrellas by remember { mutableStateOf(0) }

    // Modal inicial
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

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔙 Botón volver
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.Start)) {
            Text("⬅️ Volver")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("🎮 Arrastra y Suelta", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (!mostrarModal && !juegoTerminado) {
            Text("Intentos: $intentos")
            Text("Tiempo: ${tiempoTranscurrido / 1000} s")
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Columna de emojis arrastrables
                Column(verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    pares.forEach { (emoji, palabra) ->
                        if (!matched.values.contains(emoji)) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(Color.Cyan, RoundedCornerShape(8.dp))
                                    .onGloballyPositioned { coords ->
                                        if (!draggableStart.containsKey(emoji)) {
                                            draggableStart[emoji] = coords.positionInRoot()
                                            draggableSize[emoji] = coords.size
                                            if (!offsets.containsKey(emoji)) offsets[emoji] = Offset.Zero
                                        }
                                    }
                                    .offset {
                                        val off = offsets[emoji] ?: Offset.Zero
                                        IntOffset(off.x.roundToInt(), off.y.roundToInt())
                                    }
                                    .pointerInput(emoji) {
                                        detectDragGestures(
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val prev = offsets[emoji] ?: Offset.Zero
                                                offsets[emoji] = prev + dragAmount
                                            },
                                            onDragEnd = {
                                                val start = draggableStart[emoji] ?: Offset.Zero
                                                val size = draggableSize[emoji] ?: IntSize(0, 0)
                                                val off = offsets[emoji] ?: Offset.Zero
                                                val centerX = start.x + off.x + size.width / 2f
                                                val centerY = start.y + off.y + size.height / 2f
                                                val hit = targetBounds.entries.find { it.value.contains(centerX, centerY) }
                                                if (hit != null) {
                                                    val targetWord = hit.key
                                                    val expectedWord = pares.find { it.first == emoji }?.second
                                                    intentos++
                                                    if (expectedWord == targetWord) {
                                                        matched[targetWord] = emoji
                                                        soundPool.play(soundCorrecto, 1f, 1f, 0, 0, 1f)
                                                    } else {
                                                        soundPool.play(soundIncorrecto, 1f, 1f, 0, 0, 1f)
                                                    }
                                                    offsets[emoji] = Offset.Zero
                                                } else {
                                                    offsets[emoji] = Offset.Zero
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 32.sp)
                            }
                        } else {
                            Box(modifier = Modifier.size(80.dp))
                        }
                    }
                }

                // Columna de palabras (targets)
                Column(verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    pares.forEach { (_, palabra) ->
                        Box(
                            modifier = Modifier
                                .size(width = 140.dp, height = 80.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    val size = coords.size
                                    targetBounds[palabra] = Bounds(pos.x, pos.y, pos.x + size.width, pos.y + size.height)
                                }
                                .background(if (matched.containsKey(palabra)) Color(0xFFB9F6CA) else Color.LightGray, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (matched.containsKey(palabra)) {
                                Text(matched[palabra] ?: "", fontSize = 32.sp)
                            } else {
                                Text(palabra, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }

        // 🎉 Juego completado
        if (matched.size == pares.size && !juegoTerminado) {
            juegoTerminado = true
            val duracionSegundos = (tiempoTranscurrido / 1000).toInt()

            // ⭐ Calcular estrellas
            estrellas = when {
                intentos <= pares.size * 2 && duracionSegundos <= 30 -> 3
                intentos <= pares.size * 3 && duracionSegundos <= 60 -> 2
                else -> 1
            }

            viewModel.insertar(
                Progreso(
                    usuarioId = authViewModel.usuarioActual?.id ?: 0,
                    juego = "DragDrop",
                    puntaje = estrellas,
                    intentos = intentos,
                    tiempo = tiempoTranscurrido,
                    fecha = System.currentTimeMillis()
                )
            )

            soundPool.play(soundCompleto, 1f, 1f, 0, 0, 1f)
        }

        AnimatedVisibility(visible = juegoTerminado, enter = fadeIn() + scaleIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎉 ¡Muy bien! Completaste el juego")
                Row { repeat(estrellas) { Text("⭐", style = MaterialTheme.typography.headlineLarge) } }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (estrellas) {
                        3 -> "¡Excelente! Muy rápido y preciso 🎯"
                        2 -> "Bien hecho, pero puedes mejorar ⏳"
                        else -> "¡Lo lograste! Sigue practicando 💪"
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    matched.clear()
                    offsets.clear()
                    draggableStart.clear()
                    draggableSize.clear()
                    intentos = 0
                    juegoTerminado = false
                    tiempoTranscurrido = 0L
                    estrellas = 0
                    mostrarModal = true
                }) {
                    Text("Reiniciar")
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
                    Text("Arrastra el emoji hasta la palabra correcta.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("⭐ 3 estrellas → Rápido (≤30s) y con pocos intentos")
                    Text("⭐ 2 estrellas → Tiempo ≤60s o algunos intentos extra")
                    Text("⭐ 1 estrella → Completó el juego con más intentos/tiempo")
                }
            }
        )
    }
}
