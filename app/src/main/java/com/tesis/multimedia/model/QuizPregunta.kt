package com.tesis.multimedia.model

data class QuizPregunta(
    val imagen: Int,          // recurso de la imagen
    val sonido: Int,          // recurso del sonido
    val opciones: List<String>, // opciones de respuesta
    val respuestaCorrecta: String
)
