package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.ClasificacionDao
import com.example.fbcvapp.data.model.FilaClasificacion
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.cargar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Clasificación de un grupo. */
class ClasificacionViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancia del DAO
    private val clasificacionDao = ClasificacionDao()

    // Resultado de la consulta que observa la pantalla
    private val _estado = MutableLiveData<Carga<List<FilaClasificacion>>>(Carga.Cargando)
    val estado: LiveData<Carga<List<FilaClasificacion>>> = _estado

    private var grupoId: Int? = null
    private var trabajo: Job? = null

    // Carga la clasificación del grupo
    fun deGrupo(grupoId: Int) {
        this.grupoId = grupoId
        trabajo?.cancel()
        trabajo = viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar { clasificacionDao.deGrupo(grupoId) }
        }
    }

    // Repite la última consulta
    fun reintentar() {
        grupoId?.let(::deGrupo)
    }
}
