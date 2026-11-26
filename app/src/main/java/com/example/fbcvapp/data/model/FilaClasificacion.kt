package com.example.fbcvapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// No es una tabla, es una fila que sirve para pintar la clasificación
@Serializable
data class FilaClasificacion(
    @SerialName("grupo_id") val grupoId: Int,
    @SerialName("equipo_id") val equipoId: Int,
    val nombre: String,
    val pj: Int,
    val pg: Int,
    val pp: Int,
    val pf: Int,
    val pc: Int,
    val diferencia: Int,
    val puntos: Int,
    val posicion: Int,
)
