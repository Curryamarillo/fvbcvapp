package com.example.fbcvapp.data.dao

// Dao general, como la mayoría son de solo lectura, este modifica los registros
interface GeneralDAO<T, ID> : ReadOnlyDAO<T, ID> {
    suspend fun agregar(entidad: T): Long

    suspend fun actualizar(entidad: T): Int

    suspend fun eliminar(entidad: T): Int
}
