package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.Sesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// estado sesion del usuario
sealed interface EstadoSesion {
    data object Desconocida : EstadoSesion          // aún leyendo el fichero
    data object SinSesion : EstadoSesion
    data class Activa(val usuario: String) : EstadoSesion
}

// sesion persistente
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia de la sesión
    private val sesion = Sesion(application)

    // Estado que observa el Navigator
    private val _estado = MutableLiveData<EstadoSesion>(EstadoSesion.Desconocida)
    val estado: LiveData<EstadoSesion> = _estado

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val usuario = sesion.usuarioActual()
            _estado.postValue(if (usuario == null) EstadoSesion.SinSesion else EstadoSesion.Activa(usuario))
        }
    }

    // Guarda el usuario que acaba de entrar
    fun iniciar(usuario: String) {
        _estado.value = EstadoSesion.Activa(usuario)
        viewModelScope.launch(Dispatchers.IO) {
            sesion.iniciar(usuario)
        }
    }

    // Borra la sesión guardada
    fun cerrar() {
        _estado.value = EstadoSesion.SinSesion
        viewModelScope.launch(Dispatchers.IO) {
            sesion.cerrar()
        }
    }
}
