package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Equipo
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class EquipoDao : ReadOnlyDAO<Equipo, Int> {
    private val tabla = Supa.client.from("equipos")

    override suspend fun obtenerTodos(): List<Equipo> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Equipo? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()

    suspend fun deClub(clubId: Int): List<Equipo> =
        tabla.select { filter { eq("club_id", clubId) } }.decodeList()
}
