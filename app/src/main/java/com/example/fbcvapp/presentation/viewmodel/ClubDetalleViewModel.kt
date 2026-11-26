package com.example.fbcvapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fbcvapp.data.dao.CategoriaDao
import com.example.fbcvapp.data.dao.ClubDao
import com.example.fbcvapp.data.dao.EquipoDao
import com.example.fbcvapp.data.dao.EstadisticaDao
import com.example.fbcvapp.data.dao.GrupoDao
import com.example.fbcvapp.data.dao.PartidoDao
import com.example.fbcvapp.data.model.Categoria
import com.example.fbcvapp.data.model.Club
import com.example.fbcvapp.data.model.Equipo
import com.example.fbcvapp.data.model.Grupo
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.PartidoCalendario
import com.example.fbcvapp.presentation.common.ResumenEstadistica
import com.example.fbcvapp.presentation.common.aCalendario
import com.example.fbcvapp.presentation.common.cargar
import com.example.fbcvapp.presentation.common.resumir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

// detalle del equipo, grupo, categoria
data class EquipoDetalle(val equipo: Equipo, val grupo: Grupo?, val categoria: Categoria?)

data class ClubDetalle(val club: Club, val equipos: List<EquipoDetalle>)

// detalle del equipo elegido
class ClubDetalleViewModel(application: Application) : AndroidViewModel(application) {

    // Creo instancias de los DAO
    private val clubDao = ClubDao()
    private val equipoDao = EquipoDao()
    private val grupoDao = GrupoDao()
    private val categoriaDao = CategoriaDao()
    private val estadisticaDao = EstadisticaDao()
    private val partidoDao = PartidoDao()

    // Resultados que observa la pantalla
    private val _estado = MutableLiveData<Carga<ClubDetalle>>(Carga.Cargando)
    val estado: LiveData<Carga<ClubDetalle>> = _estado

    private val _estadistica = MutableLiveData<Carga<ResumenEstadistica>>(Carga.Cargando)
    val estadistica: LiveData<Carga<ResumenEstadistica>> = _estadistica

    private val _calendario = MutableLiveData<Carga<List<PartidoCalendario>>>(Carga.Cargando)
    val calendario: LiveData<Carga<List<PartidoCalendario>>> = _calendario

    private var clubId: Int? = null

    // Carga el club; no recarga si ya está cargado
    fun cargar(clubId: Int) {
        if (this.clubId == clubId && _estado.value is Carga.Datos) return
        this.clubId = clubId
        // Otro club: lo cargado del anterior ya no vale
        _estado.value = Carga.Cargando
        _estadistica.value = Carga.Cargando
        _calendario.value = Carga.Cargando
        recargar(clubId)
    }

    fun reintentar() {
        clubId?.let(::recargar)
    }

    private fun recargar(clubId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _estado.cargar {
                val club = clubDao.obtenerPorId(clubId) ?: error("Club no encontrado")
                val grupos = grupoDao.obtenerTodos().associateBy { it.id }
                val categorias = categoriaDao.obtenerTodos().associateBy { it.id }
                val equipos = equipoDao.deClub(clubId).map { equipo ->
                    val grupo = grupos[equipo.grupoId]
                    EquipoDetalle(equipo, grupo, grupo?.let { categorias[it.categoriaId] })
                }
                ClubDetalle(club, equipos)
            }
        }
    }

    // Ids de los equipos del club, o null si el detalle aún no está cargado
    private fun equipoIds(): List<Int>? =
        (_estado.value as? Carga.Datos)?.valor?.equipos?.map { it.equipo.id }

    // Estadística del club (todos sus equipos): marcador de los partidos finalizados + tiros y jugadores de esos partidos
    fun cargarEstadistica() {
        if (_estadistica.value is Carga.Datos) return
        reintentarEstadistica()
    }

    fun reintentarEstadistica() {
        val ids = equipoIds() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _estadistica.cargar {
                coroutineScope {
                    val filas = ids.map { async { estadisticaDao.deEquipo(it) } }
                    val partidos = ids.map { async { partidoDao.calendarioDeEquipo(it) } }
                    resumir(filas.awaitAll().flatten(), partidos.awaitAll().flatten(), ids)
                }
            }
        }
    }

    // Calendario de todos los equipos del club, sin repetidos y por fecha; no recarga si ya está cargado
    fun cargarCalendario() {
        if (_calendario.value is Carga.Datos) return
        reintentarCalendario()
    }

    fun reintentarCalendario() {
        val ids = equipoIds() ?: return
        // Grupos y categorías de los equipos del club (ya cargados con el detalle): dan la competición de cada partido
        val equipos = (_estado.value as Carga.Datos).valor.equipos
        val grupos = equipos.mapNotNull { it.grupo }.associateBy { it.id }
        val categorias = equipos.mapNotNull { it.categoria }.associateBy { it.id }
        viewModelScope.launch(Dispatchers.IO) {
            _calendario.cargar {
                val partidos = coroutineScope { ids.map { async { partidoDao.calendarioDeEquipo(it) } }.awaitAll() }
                    .flatten()
                    .distinctBy { it.id }
                    .sortedWith(compareBy({ it.fecha }, { it.hora }))
                aCalendario(partidos, grupos, categorias)
            }
        }
    }
}
