package com.example.fbcvapp.data.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Equipo(
    var id: Int = 0,
    @SerialName("club_id") var clubId: Int,
    @SerialName("grupo_id") var grupoId: Int,
    var nombre: String,
) {
    // Embebido con select("*, clubes(*)"): no es columna
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    var clubes: Club? = null
}
