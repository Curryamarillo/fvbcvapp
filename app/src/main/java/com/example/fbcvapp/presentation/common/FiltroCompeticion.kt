package com.example.fbcvapp.presentation.common

import com.example.fbcvapp.data.model.Categoria
import com.example.fbcvapp.data.model.Grupo
import com.example.fbcvapp.data.model.Tipo

// clase de datos del catalogo, se usa para filtrar
data class Catalogo(val tipos: List<Tipo>, val categorias: List<Categoria>, val grupos: List<Grupo>)

// depende de los de arriba
data class SeleccionCompeticion(
    val tipoId: Int? = null,
    val categoriaId: Int? = null,
    val fase: String? = null,
    val grupoId: Int? = null,
)

// Al elegir un nivel se reinician los de debajo
fun elegirTipo(id: Int): SeleccionCompeticion = SeleccionCompeticion(tipoId = id)
fun SeleccionCompeticion.elegirCategoria(id: Int) = copy(categoriaId = id, fase = null, grupoId = null)
fun SeleccionCompeticion.elegirFase(fase: String) = copy(fase = fase, grupoId = null)
fun SeleccionCompeticion.elegirGrupo(id: Int) = copy(grupoId = id)

// categorias, todas si no hay filtro
fun categoriasDe(c: Catalogo, s: SeleccionCompeticion): List<Categoria> =
    c.categorias.filter { s.tipoId == null || it.tipoId == s.tipoId }

// Grupos de la categoría elegida; si no hay, los de las categorías del tipo; si tampoco, todos
private fun gruposDeLaCategoria(c: Catalogo, s: SeleccionCompeticion): List<Grupo> {
    val categorias = if (s.categoriaId != null) setOf(s.categoriaId) else categoriasDe(c, s).map { it.id }.toSet()
    return c.grupos.filter { it.categoriaId in categorias }
}

// fases sin repetir
fun fasesDe(c: Catalogo, s: SeleccionCompeticion): List<String> =
    gruposDeLaCategoria(c, s).map { it.fase }.distinct()

// grupos de la fase
fun gruposDe(c: Catalogo, s: SeleccionCompeticion): List<Grupo> =
    gruposDeLaCategoria(c, s).filter { s.fase == null || it.fase == s.fase }

// grupos que cumplen con todo lo seleccionado
fun gruposSeleccionados(c: Catalogo, s: SeleccionCompeticion): List<Grupo> =
    gruposDe(c, s).filter { s.grupoId == null || it.id == s.grupoId }
