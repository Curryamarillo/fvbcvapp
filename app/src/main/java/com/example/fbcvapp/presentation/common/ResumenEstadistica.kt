package com.example.fbcvapp.presentation.common

import com.example.fbcvapp.data.model.Estadistica
import com.example.fbcvapp.data.model.Partido
import kotlin.math.roundToInt

// resumen de estadisticas
data class TotalesEquipo(
    val partidos: Int,
    val victorias: Int,
    val derrotas: Int,
    val puntosFavor: Int,
    val puntosContra: Int,
    val t1Anotados: Int, val t1Intentados: Int,
    val t2Anotados: Int, val t2Intentados: Int,
    val t3Anotados: Int, val t3Intentados: Int,
) {
    val mediaPuntosFavor: Double get() = media(puntosFavor, partidos)
    val mediaPuntosContra: Double get() = media(puntosContra, partidos)
}

// fila de la tabla de jugadores
data class FilaJugador(
    val jugadorId: Int,
    val nombre: String,
    val dorsal: Int?,
    val partidos: Int,
    val puntos: Int,
    val rebotes: Int,
    val asistencias: Int,
) {
    val mediaPuntos: Double get() = media(puntos, partidos)
}

data class ResumenEstadistica(val totales: TotalesEquipo, val jugadores: List<FilaJugador>)

// porcentajes de acierto
fun porcentaje(anotados: Int, intentados: Int): Int? =
    if (intentados == 0) null else (anotados * 100.0 / intentados).roundToInt()

private fun media(total: Int, partidos: Int): Double = if (partidos == 0) 0.0 else total.toDouble() / partidos

// resumen del club ya finalizados
fun resumir(filas: List<Estadistica>, partidos: List<Partido>, equipoIds: Collection<Int>): ResumenEstadistica {
    val finalizados = partidos
        .filter { it.estado == "FINALIZADO" && it.puntosLocal != null && it.puntosVisitante != null }
        .distinctBy { it.id }

    // Cada partido aporta un resultado por cada equipo del club que lo juega (normalmente uno)
    val resultados = finalizados.flatMap { p ->
        listOfNotNull(
            if (p.localId in equipoIds) p.puntosLocal!! to p.puntosVisitante!! else null,
            if (p.visitanteId in equipoIds) p.puntosVisitante!! to p.puntosLocal!! else null,
        )
    }

    val idsFinalizados = finalizados.map { it.id }.toSet()
    val propias = filas.filter { it.partidoId in idsFinalizados }

    val totales = TotalesEquipo(
        partidos = resultados.size,
        victorias = resultados.count { (pf, pc) -> pf > pc },
        derrotas = resultados.count { (pf, pc) -> pf < pc },
        puntosFavor = resultados.sumOf { it.first },
        puntosContra = resultados.sumOf { it.second },
        t1Anotados = propias.sumOf { it.t1Anotados }, t1Intentados = propias.sumOf { it.t1Intentados },
        t2Anotados = propias.sumOf { it.t2Anotados }, t2Intentados = propias.sumOf { it.t2Intentados },
        t3Anotados = propias.sumOf { it.t3Anotados }, t3Intentados = propias.sumOf { it.t3Intentados },
    )
    val jugadores = propias.groupBy { it.jugadorId }.map { (id, delJugador) ->
        val jugador = delJugador.firstNotNullOfOrNull { it.jugadores }
        FilaJugador(
            jugadorId = id,
            nombre = jugador?.let { "${it.nombre} ${it.apellidos}".trim() } ?: "#$id",
            dorsal = jugador?.dorsal,
            partidos = delJugador.map { it.partidoId }.distinct().size,
            puntos = delJugador.sumOf { it.puntos },
            rebotes = delJugador.sumOf { it.rebotes },
            asistencias = delJugador.sumOf { it.asistencias },
        )
    }.sortedByDescending { it.puntos }
    return ResumenEstadistica(totales, jugadores)
}
