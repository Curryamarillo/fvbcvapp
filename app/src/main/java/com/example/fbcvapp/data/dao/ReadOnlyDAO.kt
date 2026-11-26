package com.example.fbcvapp.data.dao

// Dao de solo lectura con un tipo genérico
interface ReadOnlyDAO<T, ID> {
    // Devuelve todos los registros.
    suspend fun obtenerTodos(): List<T>

    // Devuelve cuántos registros hay con ese id
    suspend fun existe(id: ID): Int

    // Devuelve el registro con ese id, o null si no existe.
    suspend fun obtenerPorId(id: ID): T?
}
