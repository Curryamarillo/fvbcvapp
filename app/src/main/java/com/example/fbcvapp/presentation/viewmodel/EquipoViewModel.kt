package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.EquipoDao
import com.example.fbcvapp.data.model.Equipo
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// equipos de un club
class EquipoViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val equipoDao = EquipoDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<Equipo>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<Equipo>>> = _estado

    private var clubId: Int? = null
    private var trabajo: Job? = null

    // Carga los equipos del club
    fun deClub(clubId: Int) {
        this.clubId = clubId
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { equipoDao.deClub(clubId) }
        }
    }

    // Repite la última consulta
    fun reintentar() {
        clubId?.let(::deClub)
    }
}
