package com.tesis.multimedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.tesis.multimedia.data.AppDatabase
import com.tesis.multimedia.ui.AppNavigation
import com.tesis.multimedia.ui.theme.SistemaInteractivoMultimediaTheme
import com.tesis.multimedia.viewmodel.AuthViewModel
import com.tesis.multimedia.viewmodel.AuthViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Crear la base de datos Room
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mi_db"
        ).build()

        // 2. Crear el AuthViewModel con Factory
        val authViewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(db.usuarioDao())
        )[AuthViewModel::class.java]

        // 3. Pasar authViewModel a la navegación
        setContent {
            SistemaInteractivoMultimediaTheme {
                AppNavigation(authViewModel)
            }
        }
    }
}
