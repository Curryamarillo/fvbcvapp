package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.CategoriaDao
import com.example.fbcvapp.data.dao.GrupoDao
import com.example.fbcvapp.data.dao.PartidoDao
import com.example.fbcvapp.data.dao.TipoDao
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.Catalogo
import com.example.fbcvapp.presentation.common.PartidoCalendario
import com.example.fbcvapp.presentation.common.SeleccionCompeticion
import com.example.fbcvapp.presentation.common.aCalendario
import com.example.fbcvapp.presentation.common.cargar
import com.example.fbcvapp.presentation.common.elegirCategoria
import com.example.fbcvapp.presentation.common.elegirFase
import com.example.fbcvapp.presentation.common.elegirGrupo
import com.example.fbcvapp.presentation.common.elegirTipo as seleccionConTipo
import com.example.fbcvapp.presentation.common.gruposSeleccionados
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// competiciones
class CompeticionesViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancias de los DAO
    private val tipoDao = TipoDao()
    private val categoriaDao = CategoriaDao()
    private val grupoDao = GrupoDao()
    private val partidoDao = PartidoDao()

    // Lo que se puede elegir
    private val _catalogo = MutableLiveData<Carga<Catalogo>>(Carga.Cargando)
    val catalogo: LiveData<Carga<Catalogo>> = _catalogo

    // Lo elegido hasta ahora (sobrevive al giro de pantalla)
    private val _seleccion = MutableLiveData(SeleccionCompeticion())
    val seleccion: LiveData<SeleccionCompeticion> = _seleccion

    // Partidos de lo elegido
    private val _partidos = MutableLiveData<Carga<List<PartidoCalendario>>>(Carga.Datos(emptyList()))
    val partidos: LiveData<Carga<List<PartidoCalendario>>> = _partidos

    private var trabajoPartidos: Job? = null

    init {
        reintentar()
    }

    // Carga (o vuelve a cargar) el catálogo
    fun reintentar() {
        viewModelScope.launch(Dispatchers.IO) {
            _catalogo.cargar { Catalogo(tipoDao.obtenerTodos(), categoriaDao.obtenerTodos(), grupoDao.obtenerTodos()) }
            if (_seleccion.value?.tipoId != null) cargarPartidos()
        }
    }

    fun elegirTipo(id: Int) = cambiar { seleccionConTipo(id) }
    fun elegirCategoria(id: Int) = cambiar { it.elegirCategoria(id) }
    fun elegirFase(fase: String) = cambiar { it.elegirFase(fase) }
    fun elegirGrupo(id: Int) = cambiar { it.elegirGrupo(id) }

    private fun cambiar(nueva: (SeleccionCompeticion) -> SeleccionCompeticion) {
        _seleccion.value = nueva(_seleccion.value ?: SeleccionCompeticion())
        cargarPartidos()
    }

    // Pide los partidos de los grupos elegidos; sin tipo elegido no se enseña nada
    fun cargarPartidos() {
        trabajoPartidos?.cancel()
        val seleccion = _seleccion.value ?: return
        val catalogo = (_catalogo.value as? Carga.Datos)?.valor
        if (seleccion.tipoId == null || catalogo == null) {
            _partidos.value = Carga.Datos(emptyList())
            return
        }
        val grupos = gruposSeleccionados(catalogo, seleccion)
        val gruposPorId = catalogo.grupos.associateBy { it.id }
        val categoriasPorId = catalogo.categorias.associateBy { it.id }
        trabajoPartidos = viewModelScope.launch(Dispatchers.IO) {
            _partidos.cargar {
                aCalendario(partidoDao.deGrupos(grupos.map { it.id }), gruposPorId, categoriasPorId)
            }
        }
    }
}
