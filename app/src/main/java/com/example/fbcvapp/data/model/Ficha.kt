package com.example.fbcvapp.data.model

// ficha del usuario
data class Ficha(
    val usuario: String,
    val nombre: String = "",
    val apellidos: String = "",
    val email: String = "",
    val telefono: String = "",
)
