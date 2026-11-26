package com.example.fbcvapp.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.fbcvapp.presentation.common.FilaJugador
import com.example.fbcvapp.presentation.common.PartidoCalendario
import com.example.fbcvapp.presentation.common.ResumenEstadistica
import com.example.fbcvapp.presentation.common.mesDe
import com.example.fbcvapp.presentation.common.mesInicial
import com.example.fbcvapp.presentation.common.mesesDelCalendario
import com.example.fbcvapp.presentation.common.porcentaje
import com.example.fbcvapp.presentation.viewmodel.ClubDetalle
import com.example.fbcvapp.presentation.viewmodel.ClubDetalleViewModel
import com.example.fbcvapp.ui.BarraNavegacion
import com.example.fbcvapp.ui.calendarioPartidos
import com.example.fbcvapp.ui.rememberMesCalendario
import com.example.fbcvapp.ui.ContenidoCarga
import com.example.fbcvapp.ui.EquipoMarcador
import com.example.fbcvapp.ui.Escudo
import com.example.fbcvapp.ui.theme.GrisBanda
import com.example.fbcvapp.ui.theme.GrisLinea
import com.example.fbcvapp.ui.theme.RojoDirecto
import com.example.fbcvapp.ui.theme.VerdeStats
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val PESTANA_DETALLE = 0
private const val PESTANA_ESTADISTICA = 1
private const val PESTANA_CALENDARIO = 2

/** Detalle del club elegido, con tres pestañas: Detalle, Estadística y Calendario. Se pinta dentro de ClubScreen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubDetalleScreen(
    viewModel: ClubDetalleViewModel,
    clubId: Int,
    usuario: String,
    onAtras: () -> Unit,
    onInicio: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detalle by viewModel.estado.observeAsState(Carga.Cargando)
    val estadistica by viewModel.estadistica.observeAsState(Carga.Cargando)
    val calendario by viewModel.calendario.observeAsState(Carga.Cargando)
    var pestana by rememberSaveable { mutableIntStateOf(PESTANA_DETALLE) }

    LaunchedEffect(clubId) { viewModel.cargar(clubId) }
    // Estadística y calendario se piden al abrir su pestaña (y cuando ya se conocen los equipos del club)
    LaunchedEffect(pestana, detalle) {
        when (pestana) {
            PESTANA_ESTADISTICA -> viewModel.cargarEstadistica()
            PESTANA_CALENDARIO -> viewModel.cargarCalendario()
        }
    }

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
        Column(Modifier.fillMaxSize().padding(padding)) {
            Pestanas(seleccionada = pestana, onSeleccion = { pestana = it })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (pestana) {
                    PESTANA_DETALLE -> ContenidoCarga(detalle, viewModel::reintentar) { DetalleClub(it) }
                    PESTANA_ESTADISTICA -> ContenidoCarga(estadistica, viewModel::reintentarEstadistica) {
                        EstadisticaClub(it)
                    }
                    else -> ContenidoCarga(calendario, viewModel::reintentarCalendario) { CalendarioClub(it) }
                }
            }
        }
    }
}

/** Fila de pestañas: la activa lleva un subrayado naranja. */
@Composable
private fun Pestanas(seleccionada: Int, onSeleccion: (Int) -> Unit) {
    val titulos = listOf(R.string.club_tab_detalle, R.string.club_tab_estadistica, R.string.club_tab_calendario)
    Column {
        Row(Modifier.fillMaxWidth()) {
            titulos.forEachIndexed { indice, titulo ->
                val activa = indice == seleccionada
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(role = Role.Tab) { onSeleccion(indice) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(titulo).uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activa) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 14.dp),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (activa) MaterialTheme.colorScheme.secondary else GrisLinea)
                    )
                }
            }
        }
    }
}

// ───────────────────────────── DETALLE ─────────────────────────────

@Composable
private fun DetalleClub(detalle: ClubDetalle) {
    val club = detalle.club
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                club.nombre.uppercase(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Escudo(club.slug, Modifier.size(72.dp))
        }

        // En la base de datos los datos que faltan pueden venir como "" además de null
        val telefono = club.telefono?.takeIf { it.isNotBlank() }
        val email = club.email?.takeIf { it.isNotBlank() }
        val direccion = club.direccion?.takeIf { it.isNotBlank() }
        val pabellon = club.pabellon?.takeIf { it.isNotBlank() }
        val camiseta = club.camiseta?.takeIf { it.isNotBlank() }
        val pantalon = club.pantalon?.takeIf { it.isNotBlank() }

        val contacto = listOfNotNull(
            telefono?.let { FilaDato.Vector(Icons.Filled.Phone, it) },
            email?.let { FilaDato.Vector(Icons.Filled.Email, it) },
            direccion?.let { FilaDato.Vector(Icons.Filled.LocationOn, it) },
            pabellon?.let { FilaDato.Recurso(R.drawable.ic_baloncesto, it) },
        )
        if (contacto.isNotEmpty()) {
            SeccionTitulo(R.string.club_contacto)
            contacto.forEach { FilaConIcono(it) }
        }

        if (detalle.equipos.isNotEmpty()) {
            SeccionTitulo(R.string.club_ficha_equipo)
            detalle.equipos.forEach { d ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        d.equipo.nombre.uppercase(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    d.categoria?.let {
                        Text(
                            it.nombre.uppercase(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                HorizontalDivider(color = GrisLinea)
            }
        }

        if (camiseta != null || pantalon != null) {
            SeccionTitulo(R.string.club_equipacion)
            camiseta?.let { FilaTexto(stringResource(R.string.club_camiseta, it).uppercase()) }
            pantalon?.let { FilaTexto(stringResource(R.string.club_pantalones, it).uppercase()) }
        }

        val grupos = detalle.equipos.mapNotNull { it.grupo }.distinctBy { it.id }
        if (grupos.isNotEmpty()) {
            SeccionTitulo(R.string.club_grupos)
            grupos.forEach { g ->
                // Sin pantalla de grupo todavía: el chevron solo indica que habrá destino
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${g.fase} - ${g.nombre}".uppercase(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                HorizontalDivider(color = GrisLinea)
            }
        }

        SeccionTitulo(R.string.club_acciones)
        // Solo pintado: los favoritos se persistirán con la pantalla de Favoritos
        FilaConIcono(FilaDato.Recurso(R.drawable.ic_favorito, stringResource(R.string.club_anadir_favorito).uppercase()))
    }
}

private sealed interface FilaDato {
    val texto: String

    data class Vector(val icono: ImageVector, override val texto: String) : FilaDato
    data class Recurso(@DrawableRes val icono: Int, override val texto: String) : FilaDato
}

@Composable
private fun SeccionTitulo(titulo: Int) {
    Text(
        text = stringResource(titulo).uppercase(),
        modifier = Modifier.fillMaxWidth().background(GrisBanda).padding(horizontal = 16.dp, vertical = 10.dp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun FilaConIcono(dato: FilaDato) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val tinte = MaterialTheme.colorScheme.secondary
        when (dato) {
            is FilaDato.Vector -> Icon(dato.icono, contentDescription = null, tint = tinte, modifier = Modifier.size(24.dp))
            is FilaDato.Recurso -> Icon(painterResource(dato.icono), contentDescription = null, tint = tinte, modifier = Modifier.size(24.dp))
        }
        Text(dato.texto.uppercase(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(color = GrisLinea)
}

@Composable
private fun FilaTexto(texto: String) {
    Text(
        texto,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    HorizontalDivider(color = GrisLinea)
}

// ─────────────────────────── ESTADÍSTICA ───────────────────────────

@Composable
private fun EstadisticaClub(resumen: ResumenEstadistica) {
    val t = resumen.totales
    if (t.partidos == 0) {
        Text(
            stringResource(R.string.est_vacio),
            modifier = Modifier.fillMaxSize().padding(24.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Los tres datos principales
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            DatoGrande(stringResource(R.string.est_partidos), "${t.partidos}")
            DatoGrande(stringResource(R.string.est_victorias), "${t.victorias}")
            DatoGrande(stringResource(R.string.est_derrotas), "${t.derrotas}")
        }
        HorizontalDivider(color = GrisLinea)

        // Puntos a favor y en contra, totales y por partido
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            Dato(stringResource(R.string.est_pf), "${t.puntosFavor}")
            Dato(stringResource(R.string.est_pf_p), formatear(t.mediaPuntosFavor))
            Dato(stringResource(R.string.est_pc), "${t.puntosContra}")
            Dato(stringResource(R.string.est_pc_p), formatear(t.mediaPuntosContra))
        }
        HorizontalDivider(color = GrisLinea)

        // Tiros: círculos gruesos que ocupan todo el ancho de su columna, con los datos dentro
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Donut(stringResource(R.string.est_t1), t.t1Anotados, t.t1Intentados, Modifier.weight(1f))
            Donut(stringResource(R.string.est_t2), t.t2Anotados, t.t2Intentados, Modifier.weight(1f))
            Donut(stringResource(R.string.est_t3), t.t3Anotados, t.t3Intentados, Modifier.weight(1f))
        }

        SeccionTitulo(R.string.est_jugadores)
        CabeceraJugadores()
        resumen.jugadores.forEach { FilaJugadorEstadistica(it) }
    }
}

@Composable
private fun DatoGrande(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(etiqueta.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(etiqueta.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

/** Anillo grueso verde que ocupa su columna; dentro: la etiqueta (T1/T2/T3), el % de acierto y "anotados/intentados". */
@Composable
private fun Donut(etiqueta: String, anotados: Int, intentados: Int, modifier: Modifier = Modifier) {
    val pct = porcentaje(anotados, intentados)
    Box(modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { (pct ?: 0) / 100f },
            modifier = Modifier.fillMaxSize(),
            color = VerdeStats,
            trackColor = RojoDirecto,
            strokeWidth = 16.dp,
            strokeCap = StrokeCap.Butt,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(etiqueta, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                pct?.let { "$it%" } ?: "–",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text("$anotados/$intentados", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CabeceraJugadores() {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val estilo = MaterialTheme.typography.labelSmall
        val color = MaterialTheme.colorScheme.onPrimary
        Text(stringResource(R.string.est_col_nombre), Modifier.weight(3f), style = estilo, fontWeight = FontWeight.Bold, color = color)
        listOf(R.string.est_col_pj, R.string.est_col_pts, R.string.est_col_med, R.string.est_col_reb, R.string.est_col_ast)
            .forEach { Text(stringResource(it), Modifier.weight(1f), style = estilo, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.End) }
    }
}

@Composable
private fun FilaJugadorEstadistica(j: FilaJugador) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            listOfNotNull(j.dorsal?.let { "#$it" }, j.nombre).joinToString(" "),
            Modifier.weight(3f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
        listOf("${j.partidos}", "${j.puntos}", formatear(j.mediaPuntos), "${j.rebotes}", "${j.asistencias}")
            .forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End) }
    }
    HorizontalDivider(color = GrisLinea)
}

private fun formatear(valor: Double): String = String.format(Locale.getDefault(), "%.1f", valor)

// ───────────────────────────── CALENDARIO ─────────────────────────────

@Composable
private fun CalendarioClub(partidos: List<PartidoCalendario>) {
    if (partidos.isEmpty()) {
        Text(
            stringResource(R.string.cal_vacio),
            modifier = Modifier.fillMaxSize().padding(24.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val mes = rememberMesCalendario(partidos)
    val lista = rememberLazyListState()
    LaunchedEffect(mes.actual) { lista.scrollToItem(0) }   // al cambiar de mes la lista vuelve arriba
    LazyColumn(Modifier.fillMaxSize(), state = lista) { calendarioPartidos(partidos, mes) }
}
