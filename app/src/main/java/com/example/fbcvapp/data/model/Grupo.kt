package com.example.fbcvapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Grupo(
    var id: Int = 0,
    @SerialName("categoria_id") var categoriaId: Int,
    var fase: String,
    var nombre: String,
)
