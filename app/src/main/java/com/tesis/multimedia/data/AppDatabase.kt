package com.tesis.multimedia.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tesis.multimedia.model.Progreso
import com.tesis.multimedia.model.Usuario

@Database(
    entities = [Usuario::class, Progreso::class], // 👈 ahora son dos entidades
    version = 2, // 👈 importante: aumentar la versión porque cambió el esquema
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao // 👈 nuevo DAO
    abstract fun progresoDao(): ProgresoDao
}
