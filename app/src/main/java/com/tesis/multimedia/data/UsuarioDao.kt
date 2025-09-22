package com.tesis.multimedia.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tesis.multimedia.model.Usuario

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE nombre = :nombre AND password = :password LIMIT 1")
    suspend fun login(nombre: String, password: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE tipo = 'niño'")
    suspend fun obtenerNinos(): List<Usuario>

    @Query("SELECT * FROM usuarios WHERE tipo = 'especialista'")
    suspend fun obtenerEspecialistas(): List<Usuario>
}
