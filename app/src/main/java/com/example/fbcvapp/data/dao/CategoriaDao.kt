package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Categoria
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class CategoriaDao : ReadOnlyDAO<Categoria, Int> {
    private val tabla = Supa.client.from("categorias")

    override suspend fun obtenerTodos(): List<Categoria> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Categoria? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()

    suspend fun deTipo(tipoId: Int): List<Categoria> =
        tabla.select { filter { eq("tipo_id", tipoId) } }.decodeList()
}
