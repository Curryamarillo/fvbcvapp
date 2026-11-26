package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.JugadorDao
import com.example.fbcvapp.data.model.Jugador
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// plantilla e un equipo
class JugadorViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val jugadorDao = JugadorDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<Jugador>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<Jugador>>> = _estado

    private var equipoId: Int? = null
    private var trabajo: Job? = null

    // Carga los jugadores del equipo
    fun deEquipo(equipoId: Int) {
        this.equipoId = equipoId
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { jugadorDao.deEquipo(equipoId) }
        }
    }

    // Repite la última consulta
    fun reintentar() {
        equipoId?.let(::deEquipo)
    }
}
