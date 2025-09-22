package com.tesis.multimedia.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tesis.multimedia.model.Progreso

@Dao
interface ProgresoDao {

    // Insertar progreso
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(progreso: Progreso)

    // Obtener todos los progresos de un usuario
    @Query("SELECT * FROM progreso WHERE usuarioId = :usuarioId ORDER BY fecha DESC")
    suspend fun obtenerPorUsuario(usuarioId: Int): List<Progreso>

    // Obtener todos los progresos de un usuario en un juego específico
    @Query("SELECT * FROM progreso WHERE usuarioId = :usuarioId AND juego = :nombreJuego ORDER BY fecha DESC")
    suspend fun obtenerPorUsuarioYJuego(usuarioId: Int, nombreJuego: String): List<Progreso>

    // (opcional) Obtener todos los progresos de todos los usuarios (para especialistas/admin)
    @Query("SELECT * FROM progreso ORDER BY fecha DESC")
    suspend fun obtenerTodo(): List<Progreso>
}
