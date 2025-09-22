package com.tesis.multimedia.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progreso")
data class Progreso(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,            // 🔑 ID del niño al que pertenece este progreso
    val juego: String,             // "memoria", "quiz", "dragdrop"
    val puntaje: Int,              // estrellas o puntaje
    val intentos: Int,             // intentos usados
    val tiempo: Long,              // en milisegundos
    val fecha: Long                // timestamp
)
