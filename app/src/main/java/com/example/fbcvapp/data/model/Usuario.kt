package com.example.fbcvapp.data.model

/** Usuario de la app (login local). La contraseña se guarda como hash, nunca en claro. */
data class Usuario(
    var usuario: String,
    var hash: String,
    var sal: String,
)
