package com.example.fbcvapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Club(
    var id: Int = 0,
    var slug: String,          // -> R.drawable.club_<slug>
    var nombre: String,
    var provincia: String? = null,
    var escudo: String? = null,
    var email: String? = null,
    var telefono: String? = null,
    var direccion: String? = null,
    var pabellon: String? = null,
    var camiseta: String? = null,
    var pantalon: String? = null,
    var femenino: Boolean = false,
)
