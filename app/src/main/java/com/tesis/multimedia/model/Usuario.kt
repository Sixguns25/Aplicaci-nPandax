package com.tesis.multimedia.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: String,              // "niño" o "especialista"
    val especialidad: String? = null, // solo aplica si es especialista
    val password: String           // clave simple para login
)
