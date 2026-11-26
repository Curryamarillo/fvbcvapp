package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Jugador
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

// dao de jugador
class JugadorDao : ReadOnlyDAO<Jugador, Int> {
    private val tabla = Supa.client.from("jugadores")

    override suspend fun obtenerTodos(): List<Jugador> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Jugador? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()

    suspend fun deEquipo(equipoId: Int): List<Jugador> =
        tabla.select {
            filter { eq("equipo_id", equipoId) }
            order("dorsal", Order.ASCENDING)
        }.decodeList()
}
