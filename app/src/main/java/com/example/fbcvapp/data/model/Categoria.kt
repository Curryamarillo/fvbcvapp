package com.example.fbcvapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Categoria(
    var id: Int = 0,
    @SerialName("tipo_id") var tipoId: Int,
    var nombre: String,
)
