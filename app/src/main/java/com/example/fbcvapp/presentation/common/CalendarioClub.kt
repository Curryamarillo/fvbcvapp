package com.example.fbcvapp.presentation.common

import com.example.fbcvapp.data.model.Categoria
import com.example.fbcvapp.data.model.Grupo
import com.example.fbcvapp.data.model.Partido
import java.time.YearMonth

// partido de calendario
data class PartidoCalendario(
    val partido: Partido,
    val competicion: String?,   // "Categoría · Fase · Grupo"
    val pabellon: String?,
    val direccion: String?,
)

// lista de partidos del calendario, mapea de la mase de datos
fun aCalendario(partidos: List<Partido>, grupos: Map<Int, Grupo>, categorias: Map<Int, Categoria>): List<PartidoCalendario> =
    partidos.map { p ->
        val grupo = grupos[p.grupoId]
        val clubLocal = p.local?.clubes
        PartidoCalendario(
            partido = p,
            competicion = listOfNotNull(categorias[grupo?.categoriaId]?.nombre, grupo?.fase, grupo?.nombre)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
                .ifEmpty { null },
            pabellon = p.pabellon.sinVacio() ?: clubLocal?.pabellon.sinVacio(),
            direccion = clubLocal?.direccion.sinVacio(),
        )
    }

private fun String?.sinVacio(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

// mes de partido
fun mesDe(p: PartidoCalendario): YearMonth? =
    runCatching { YearMonth.parse(p.partido.fecha.take(7)) }.getOrNull()

// meses del calendario de partidos
fun mesesDelCalendario(partidos: List<PartidoCalendario>): List<YearMonth> {
    val usados = partidos.mapNotNull(::mesDe)
    if (usados.isEmpty()) return emptyList()
    val ultimo = usados.max()
    return generateSequence(usados.min()) { it.plusMonths(1) }.takeWhile { it <= ultimo }.toList()
}

// mes inicial
fun mesInicial(meses: List<YearMonth>, hoy: YearMonth): YearMonth = when {
    hoy in meses -> hoy
    hoy < meses.first() -> meses.first()
    else -> meses.last()
}
