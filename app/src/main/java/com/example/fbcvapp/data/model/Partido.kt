package com.example.fbcvapp.data.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Partido(
    var id: Int = 0,
    @SerialName("grupo_id") var grupoId: Int,
    var jornada: Int,
    var fecha: String,
    var hora: String,
    @SerialName("local_id") var localId: Int,
    @SerialName("visitante_id") var visitanteId: Int,
    var pabellon: String? = null,
    var estado: String,        // PROGRAMADO | EN_DIRECTO | FINALIZADO
    @SerialName("puntos_local") var puntosLocal: Int? = null,
    @SerialName("puntos_visitante") var puntosVisitante: Int? = null,
    var cuarto: Int? = null,
    var minuto: Int? = null,
    var parciales: List<List<Int>> = emptyList(),
) {
    // Embebidos (alias en el select): no son columnas
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    var local: Equipo? = null

    @EncodeDefault(EncodeDefault.Mode.NEVER)
    var visitante: Equipo? = null
}
