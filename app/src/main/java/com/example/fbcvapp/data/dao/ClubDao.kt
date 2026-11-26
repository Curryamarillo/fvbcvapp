package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Club
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class ClubDao : ReadOnlyDAO<Club, Int> {
    private val tabla = Supa.client.from("clubes")

    override suspend fun obtenerTodos(): List<Club> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Club? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()

    // Clubes ordenados por nombre
    suspend fun buscar(busqueda: String = ""): List<Club> =
        tabla.select {
            if (busqueda.isNotBlank()) filter { ilike("nombre", "%$busqueda%") }
            order("nombre", Order.ASCENDING)
        }.decodeList()
}
