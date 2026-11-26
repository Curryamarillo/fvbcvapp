package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Grupo
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

// Dao de grupo
class GrupoDao : ReadOnlyDAO<Grupo, Int> {
    private val tabla = Supa.client.from("grupos")

    override suspend fun obtenerTodos(): List<Grupo> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Grupo? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()

    suspend fun deCategoria(categoriaId: Int): List<Grupo> =
        tabla.select { filter { eq("categoria_id", categoriaId) } }.decodeList()
}
