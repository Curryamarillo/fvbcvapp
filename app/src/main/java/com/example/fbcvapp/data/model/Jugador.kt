package com.example.fbcvapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Jugador(
    var id: Int = 0,
    @SerialName("equipo_id") var equipoId: Int,
    var nombre: String,
    var apellidos: String,
    var dorsal: Int,
    var posicion: String? = null,
)
