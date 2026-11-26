package com.example.fbcvapp.data.dao


import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Estadistica
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

// Clave compuesta, equipo, jugador
class EstadisticaDao {
    private val db = Supa.client

    // Estadísticas de partido
    suspend fun dePartido(partidoId: Int): List<Estadistica> =
        db.from("estadisticas").select(Columns.raw("*, jugadores(*)")) {
            filter { eq("partido_id", partidoId) }
            order("puntos", Order.DESCENDING)
        }.decodeList()

    // todas las estadisticas de equipo
    suspend fun deEquipo(equipoId: Int): List<Estadistica> =
        db.from("estadisticas").select(Columns.raw("*, jugadores(*)")) {
            filter { eq("equipo_id", equipoId) }
        }.decodeList()
}
