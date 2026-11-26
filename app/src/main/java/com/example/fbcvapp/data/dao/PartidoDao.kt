package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Partido
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

// Dao de partido
class PartidoDao : ReadOnlyDAO<Partido, Int> {
    private val tabla = Supa.client.from("partidos")

    // Equipo local/visitante con su club embebido
    private val partidoCompleto = Columns.raw(
        "*, local:equipos!partidos_local_id_fkey(*, clubes(*)), " +
        "visitante:equipos!partidos_visitante_id_fkey(*, clubes(*))"
    )

    override suspend fun obtenerTodos(): List<Partido> =
        tabla.select(partidoCompleto) { order("fecha", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Partido? =
        tabla.select(partidoCompleto) { filter { eq("id", id) } }.decodeSingleOrNull()

    suspend fun enDirecto(): List<Partido> =
        tabla.select(partidoCompleto) {
            filter { eq("estado", "EN_DIRECTO") }
            order("hora", Order.ASCENDING)
        }.decodeList()

    suspend fun calendarioDeEquipo(equipoId: Int): List<Partido> =
        tabla.select(partidoCompleto) {
            filter { or { eq("local_id", equipoId); eq("visitante_id", equipoId) } }
            order("fecha", Order.ASCENDING)
        }.decodeList()

    // Partidos de esos grupos por fecha y hora; sin grupos no se consulta nada
    suspend fun deGrupos(grupoIds: List<Int>): List<Partido> =
        if (grupoIds.isEmpty()) emptyList()
        else tabla.select(partidoCompleto) {
            filter { isIn("grupo_id", grupoIds) }
            order("fecha", Order.ASCENDING)
            order("hora", Order.ASCENDING)
        }.decodeList()
}
