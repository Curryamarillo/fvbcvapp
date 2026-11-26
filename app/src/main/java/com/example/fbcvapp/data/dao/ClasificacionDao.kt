package com.example.fbcvapp.data.dao


import com.example.fbcvapp.data.Supa
import com.example.fbcvapp.data.model.FilaClasificacion
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

// No implementa la ReadOnlyDAO, pide a Supabase datos
class ClasificacionDao {
    private val db = Supa.client

    suspend fun deGrupo(grupoId: Int): List<FilaClasificacion> =
        db.from("clasificacion").select {
            filter { eq("grupo_id", grupoId) }
            order("posicion", Order.ASCENDING)
        }.decodeList()
}
