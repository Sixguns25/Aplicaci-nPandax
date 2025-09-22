package com.tesis.multimedia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tesis.multimedia.data.UsuarioDao
import com.tesis.multimedia.model.Usuario
import kotlinx.coroutines.launch

class AuthViewModel(
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    var usuarioActual: Usuario? = null
        private set

    fun login(nombre: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val usuario = usuarioDao.login(nombre, password)
            if (usuario != null) {
                usuarioActual = usuario
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun registrar(usuario: Usuario, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            usuarioDao.insertar(usuario)
            usuarioActual = usuario
            onResult(true)
        }
    }

    fun logout() {
        usuarioActual = null
    }
}
