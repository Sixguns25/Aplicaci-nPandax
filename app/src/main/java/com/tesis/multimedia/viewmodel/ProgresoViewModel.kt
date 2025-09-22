package com.tesis.multimedia.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.tesis.multimedia.data.AppDatabase
import com.tesis.multimedia.model.Progreso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProgresoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "multimedia_db"
    )
        .fallbackToDestructiveMigration() // 👈 aquí añadimos esto
        .build()

    private val _progresos = MutableStateFlow<List<Progreso>>(emptyList())
    val progresos: StateFlow<List<Progreso>> = _progresos

    fun insertar(progreso: Progreso) {
        viewModelScope.launch {
            db.progresoDao().insertar(progreso)
            // refrescar SOLO los progresos del usuario que jugó
            _progresos.value = db.progresoDao().obtenerPorUsuario(progreso.usuarioId)
        }
    }

    fun cargarTodo() {
        viewModelScope.launch {
            _progresos.value = db.progresoDao().obtenerTodo()
        }
    }

    fun cargarPorUsuario(usuarioId: Int) {
        viewModelScope.launch {
            _progresos.value = db.progresoDao().obtenerPorUsuario(usuarioId)
        }
    }
}
