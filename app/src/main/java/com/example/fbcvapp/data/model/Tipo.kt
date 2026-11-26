package com.example.fbcvapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Tipo(
    var id: Int = 0,
    var nombre: String,
)
