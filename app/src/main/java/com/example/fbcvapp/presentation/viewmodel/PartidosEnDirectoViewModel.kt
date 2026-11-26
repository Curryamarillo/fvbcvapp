package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.CategoriaDao
import com.example.fbcvapp.data.dao.GrupoDao
import com.example.fbcvapp.data.dao.PartidoDao
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.PartidoCalendario
import com.example.fbcvapp.presentation.common.aCalendario
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// partidos en directo
class PartidosEnDirectoViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancias de los DAO
    private val partidoDao = PartidoDao()
    private val grupoDao = GrupoDao()
    private val categoriaDao = CategoriaDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<PartidoCalendario>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<PartidoCalendario>>> = _estado

    init {
        reintentar()
    }

    // Carga (o vuelve a cargar) los partidos en directo
    fun reintentar() {
        viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar {
                val grupos = grupoDao.obtenerTodos().associateBy { it.id }
                val categorias = categoriaDao.obtenerTodos().associateBy { it.id }
                aCalendario(partidoDao.enDirecto(), grupos, categorias)
            }
        }
    }
}
