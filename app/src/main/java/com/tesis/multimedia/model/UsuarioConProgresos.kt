package com.tesis.multimedia.model

import androidx.room.Embedded
import androidx.room.Relation

data class UsuarioConProgresos(
    @Embedded val usuario: Usuario,
    @Relation(
        parentColumn = "id",
        entityColumn = "usuarioId"
    )
    val progresos: List<Progreso>
)