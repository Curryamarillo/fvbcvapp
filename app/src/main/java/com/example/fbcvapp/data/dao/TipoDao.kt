package com.example.fbcvapp.data.dao

import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.Tipo
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class TipoDao : ReadOnlyDAO<Tipo, Int> {
    private val tabla = Supa.client.from("tipos")

    override suspend fun obtenerTodos(): List<Tipo> =
        tabla.select { order("id", Order.ASCENDING) }.decodeList()

    override suspend fun existe(id: Int): Int = if (obtenerPorId(id) != null) 1 else 0

    override suspend fun obtenerPorId(id: Int): Tipo? =
        tabla.select { filter { eq("id", id) } }.decodeSingleOrNull()
}
