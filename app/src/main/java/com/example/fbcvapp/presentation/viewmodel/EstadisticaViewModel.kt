package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.EstadisticaDao
import com.example.fbcvapp.data.model.Estadistica
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Box de cada equipo que pinta las estadisticas
class EstadisticaViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val estadisticaDao = EstadisticaDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<Estadistica>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<Estadistica>>> = _estado

    private var partidoId: Int? = null
    private var trabajo: Job? = null

    // Carga las estadísticas del partido
    fun dePartido(partidoId: Int) {
        this.partidoId = partidoId
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { estadisticaDao.dePartido(partidoId) }
        }
    }

    // Repite la última consulta
    fun reintentar() {
        partidoId?.let(::dePartido)
    }
}
