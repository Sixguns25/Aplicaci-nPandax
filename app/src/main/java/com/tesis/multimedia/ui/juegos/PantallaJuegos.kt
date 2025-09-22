package com.tesis.multimedia.ui.juegos

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaJuegos(
    onNavigateJuegoMemoria: () -> Unit,
    onNavigateJuegoQuiz: () -> Unit,
    onNavigateJuegoDragDrop: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Pantalla de Juegos 🎮",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = onNavigateJuegoMemoria, modifier = Modifier.fillMaxWidth()) {
                Text("🃏 Juego de Memoria")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onNavigateJuegoQuiz, modifier = Modifier.fillMaxWidth()) {
                Text("🐾 Quiz de Animales")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onNavigateJuegoDragDrop, modifier = Modifier.fillMaxWidth()) {
                Text("🧩 Juego de Arrastrar y Soltar")
            }
        }
    }
}
