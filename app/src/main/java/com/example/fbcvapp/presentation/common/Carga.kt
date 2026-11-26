package com.example.fbcvapp.presentation.common

import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CancellationException

// estado de la carga de supabase
sealed interface Carga<out T> {
    data object Cargando : Carga<Nothing>
    data class Error(val mensaje: String) : Carga<Nothing>
    data class Datos<T>(val valor: T) : Carga<T>
}

// carga de datos
suspend fun <T> MutableLiveData<Carga<T>>.cargar(bloque: suspend () -> T) {
    postValue(Carga.Cargando)
    postValue(
        try {
            Carga.Datos(bloque())
        } catch (e: CancellationException) {
            throw e // no tragarse la cancelación (nueva búsqueda, ViewModel destruido)
        } catch (e: Exception) {
            Carga.Error(e.message.orEmpty())
        }
    )
}
