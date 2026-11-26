package com.example.fbcvapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcvapp.R
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.common.SeleccionCompeticion
import com.example.fbcvapp.presentation.common.categoriasDe
import com.example.fbcvapp.presentation.common.fasesDe
import com.example.fbcvapp.presentation.common.gruposDe
import com.example.fbcvapp.presentation.viewmodel.CompeticionesViewModel
import com.example.fbcvapp.ui.BarraNavegacion
import com.example.fbcvapp.ui.calendarioPartidos
import com.example.fbcvapp.ui.rememberMesCalendario
import com.example.fbcvapp.ui.theme.GrisBanda
import com.example.fbcvapp.ui.theme.GrisLinea

// Niveles del acordeón
private const val NIVEL_TIPO = 0
private const val NIVEL_CATEGORIA = 1
private const val NIVEL_FASE = 2
private const val NIVEL_GRUPO = 3

// opcion de nivel de acordeon
private data class Opcion(val clave: String, val texto: String)

// competiciones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompeticionesScreen(
    viewModel: CompeticionesViewModel,
    usuario: String,
    onAtras: () -> Unit,
    onInicio: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogo by viewModel.catalogo.observeAsState(Carga.Cargando)
    val seleccion by viewModel.seleccion.observeAsState(SeleccionCompeticion())
    val partidos by viewModel.partidos.observeAsState(Carga.Datos(emptyList()))
    var abierto by rememberSaveable { mutableIntStateOf(NIVEL_TIPO) }
    val alternar = { nivel: Int -> abierto = if (abierto == nivel) -1 else nivel }

    val lista = (partidos as? Carga.Datos)?.valor.orEmpty()
    val mes = rememberMesCalendario(lista)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.logo_letra),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.height(32.dp),
                        contentScale = ContentScale.Fit,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.volver))
                    }
                },
                actions = {
                    IconButton(onClick = onInicio) {
                        Icon(Icons.Filled.Home, stringResource(R.string.club_ir_inicio))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = { BarraNavegacion(usuario, onCerrarSesion) },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item(key = "cabecera") { CabeceraCompeticiones() }

            when (val c = catalogo) {
                Carga.Cargando -> item(key = "cargando") { Cargando() }
                is Carga.Error -> item(key = "error") { ErrorConReintento(viewModel::reintentar) }
                is Carga.Datos -> {
                    val cat = c.valor

                    seccionDesplegable(
                        clave = "tipo", titulo = R.string.comp_tipo, expandida = abierto == NIVEL_TIPO,
                        elegida = cat.tipos.firstOrNull { it.id == seleccion.tipoId }?.nombre,
                        opciones = cat.tipos.map { Opcion(it.id.toString(), it.nombre) },
                        onAlternar = { alternar(NIVEL_TIPO) },
                        onElegir = { viewModel.elegirTipo(it.toInt()); abierto = NIVEL_CATEGORIA },
                    )
                    if (seleccion.tipoId != null) seccionDesplegable(
                        clave = "categoria", titulo = R.string.comp_categoria, expandida = abierto == NIVEL_CATEGORIA,
                        elegida = cat.categorias.firstOrNull { it.id == seleccion.categoriaId }?.nombre,
                        opciones = categoriasDe(cat, seleccion).map { Opcion(it.id.toString(), it.nombre) },
                        onAlternar = { alternar(NIVEL_CATEGORIA) },
                        onElegir = { viewModel.elegirCategoria(it.toInt()); abierto = NIVEL_FASE },
                    )
                    if (seleccion.categoriaId != null) seccionDesplegable(
                        clave = "fase", titulo = R.string.comp_fase, expandida = abierto == NIVEL_FASE,
                        elegida = seleccion.fase,
                        opciones = fasesDe(cat, seleccion).map { Opcion(it, it) },
                        onAlternar = { alternar(NIVEL_FASE) },
                        onElegir = { viewModel.elegirFase(it); abierto = NIVEL_GRUPO },
                    )
                    if (seleccion.fase != null) seccionDesplegable(
                        clave = "grupo", titulo = R.string.comp_grupo, expandida = abierto == NIVEL_GRUPO,
                        elegida = cat.grupos.firstOrNull { it.id == seleccion.grupoId }?.nombre,
                        opciones = gruposDe(cat, seleccion).map { Opcion(it.id.toString(), it.nombre) },
                        onAlternar = { alternar(NIVEL_GRUPO) },
                        onElegir = { viewModel.elegirGrupo(it.toInt()); abierto = -1 },
                    )

                    // Partidos de lo elegido (desde que hay tipo)
                    if (seleccion.tipoId != null) when (val p = partidos) {
                        Carga.Cargando -> item(key = "partidos-cargando") { Cargando() }
                        is Carga.Error -> item(key = "partidos-error") { ErrorConReintento(viewModel::cargarPartidos) }
                        is Carga.Datos -> if (p.valor.isEmpty()) {
                            item(key = "sin-partidos") {
                                Text(
                                    stringResource(R.string.comp_sin_partidos),
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else calendarioPartidos(p.valor, mes)
                    }
                }
            }
        }
    }
}

// texto de ayuda de competiciones
@Composable
private fun CabeceraCompeticiones() {
    Column {
        Box(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.comp_ayuda),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 56.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 44.dp)
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_competiciones),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Spacer(Modifier.height(52.dp))   // la mitad del círculo que cae sobre el blanco
    }
}

// un nivel del acordeon, es una función de extensión sobre el constructor de LazyColumn
// no tiene composable por eso, añade items a la lista y evita que se recomponga
private fun LazyListScope.seccionDesplegable(
    clave: String,
    titulo: Int,
    expandida: Boolean,
    elegida: String?,
    opciones: List<Opcion>,
    onAlternar: () -> Unit,
    onElegir: (String) -> Unit,
) {
    item(key = "$clave-banda") {
        Row(
            Modifier
                .fillMaxWidth()
                .background(GrisBanda)
                .clickable(role = Role.Button, onClick = onAlternar)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(titulo).uppercase(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                if (expandida) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
    if (expandida) {
        items(opciones, key = { "$clave-${it.clave}" }) { opcion ->
            FilaOpcion(opcion.texto, elegida = opcion.texto == elegida) { onElegir(opcion.clave) }
        }
    } else if (elegida != null) {
        item(key = "$clave-elegida") { FilaOpcion(elegida, elegida = true, onClick = onAlternar) }
    }
}

@Composable
private fun FilaOpcion(texto: String, elegida: Boolean, onClick: () -> Unit) {
    Column {
        Text(
            texto.uppercase(),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (elegida) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        )
        HorizontalDivider(color = GrisLinea)
    }
}

@Composable
private fun Cargando() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun ErrorConReintento(onReintentar: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.error_carga), color = MaterialTheme.colorScheme.onSurface)
        Button(onClick = onReintentar, modifier = Modifier.padding(top = 16.dp)) { Text(stringResource(R.string.reintentar)) }
    }
}
