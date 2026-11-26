package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.GrupoDao
import com.example.fbcvapp.data.model.Grupo
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// grupos de una categoria
class GrupoViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val grupoDao = GrupoDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<Grupo>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<Grupo>>> = _estado

    private var categoriaId: Int? = null
    private var trabajo: Job? = null

    // Carga los grupos de la categoría
    fun deCategoria(categoriaId: Int) {
        this.categoriaId = categoriaId
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { grupoDao.deCategoria(categoriaId) }
        }
    }

    // Repite la última consulta
    fun reintentar() {
        categoriaId?.let(::deCategoria)
    }
}
