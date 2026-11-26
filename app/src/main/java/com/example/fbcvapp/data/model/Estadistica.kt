package com.example.fbcvapp.data.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Estadistica(
    @SerialName("partido_id") var partidoId: Int,
    @SerialName("jugador_id") var jugadorId: Int,
    @SerialName("equipo_id") var equipoId: Int,
    var minutos: Int = 0,
    var puntos: Int = 0,
    @SerialName("t1_a") var t1Anotados: Int = 0,
    @SerialName("t1_i") var t1Intentados: Int = 0,
    @SerialName("t2_a") var t2Anotados: Int = 0,
    @SerialName("t2_i") var t2Intentados: Int = 0,
    @SerialName("t3_a") var t3Anotados: Int = 0,
    @SerialName("t3_i") var t3Intentados: Int = 0,
    var rebotes: Int = 0,
    var asistencias: Int = 0,
    var faltas: Int = 0,
) {
    // Embebido con select("*, jugadores(*)"): no es columna
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    var jugadores: Jugador? = null
}
