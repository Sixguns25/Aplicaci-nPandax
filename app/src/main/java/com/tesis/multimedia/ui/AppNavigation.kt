package com.tesis.multimedia.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tesis.multimedia.ui.auth.PantallaLogin
import com.tesis.multimedia.ui.auth.PantallaRegistro
import com.tesis.multimedia.ui.inicio.PantallaInicio
import com.tesis.multimedia.ui.juegos.JuegoMemoria
import com.tesis.multimedia.ui.juegos.JuegoQuiz
import com.tesis.multimedia.ui.juegos.PantallaJuegos
import com.tesis.multimedia.ui.configuracion.PantallaConfig
import com.tesis.multimedia.ui.juegos.JuegoDragDrop
import com.tesis.multimedia.ui.progreso.PantallaProgreso
import com.tesis.multimedia.viewmodel.AuthViewModel

@Composable
fun AppNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login" // 👈 ahora empezamos en login
    ) {
        // Login
        composable("login") {
            PantallaLogin(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        // Registro
        composable("registro") {
            PantallaRegistro(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        // Menú de inicio (niños)
        composable("inicio") {
            PantallaInicio(navController, authViewModel)
        }

        // Menú de juegos
        composable("juegos") {
            PantallaJuegos(
                onNavigateJuegoMemoria = { navController.navigate("juego_memoria") },
                onNavigateJuegoQuiz = { navController.navigate("juego_quiz") },
                onNavigateJuegoDragDrop = { navController.navigate("juego_dragdrop") }
            )
        }

        // Juegos (ahora con authViewModel para guardar usuarioId)
        composable("juego_memoria") { JuegoMemoria(navController, authViewModel) }
        composable("juego_quiz") { JuegoQuiz(navController, authViewModel) }
        composable("juego_dragdrop") { JuegoDragDrop(navController, authViewModel) }

        // Progreso (para especialistas o niños)
        composable("progreso") {
            PantallaProgreso(navController, authViewModel)
        }

        // Configuración
        composable("configuracion") { PantallaConfig() }
    }
}
