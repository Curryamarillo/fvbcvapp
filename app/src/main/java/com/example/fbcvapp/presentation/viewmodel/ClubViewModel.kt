package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.ClubDao
import com.example.fbcvapp.data.model.Club
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val DEBOUNCE_MS = 300L.milliseconds

// estado de la pantalla de clubes
class ClubViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val clubDao = ClubDao()

    // Texto del buscador
    private val _busqueda = MutableLiveData("")
    val busqueda: LiveData<String> = _busqueda

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<Club>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<Club>>> = _estado

    private var trabajo: Job? = null

    init {
        buscar("")
    }

    // Busca clubes por nombre; cancela la búsqueda anterior y espera un poco mientras se escribe
    fun buscar(texto: String) {
        _busqueda.value = texto
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            if (texto.isNotBlank()) delay(DEBOUNCE_MS)
            _estado.cargar { clubDao.buscar(texto) }
        }
    }

    // Repite la última búsqueda
    fun reintentar() = buscar(_busqueda.value.orEmpty())
}
