package com.example.fbcvapp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcvapp.R
import com.example.fbcvapp.presentation.common.PartidoCalendario
import com.example.fbcvapp.presentation.common.mesDe
import com.example.fbcvapp.presentation.common.mesInicial
import com.example.fbcvapp.presentation.common.mesesDelCalendario
import com.example.fbcvapp.ui.theme.GrisLinea
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Componente que pinta el calendario de partidos
//
class MesCalendario(val meses: List<YearMonth>, val actual: YearMonth, val seleccionar: (YearMonth) -> Unit) {
    val indice: Int get() = meses.indexOf(actual)
}

// Se le pasa una lista
@Composable
fun rememberMesCalendario(partidos: List<PartidoCalendario>): MesCalendario {
    val meses = remember(partidos) { mesesDelCalendario(partidos) }
    var seleccion by rememberSaveable { mutableStateOf<String?>(null) }
    val elegido = seleccion?.let { runCatching { YearMonth.parse(it) }.getOrNull() }?.takeIf { it in meses }
    val actual = elegido ?: if (meses.isEmpty()) YearMonth.now() else mesInicial(meses, YearMonth.now())
    return MesCalendario(meses, actual) { seleccion = it.toString() }
}


// Calendario de partidos por meses dentro de una lista: selector de mes fijo arriba y las tarjetas del mes elegido.
// Lo usan el detalle del club y Competiciones. Con [partidos] vacío no añade nada (que lo avise quien llama).

fun LazyListScope.calendarioPartidos(partidos: List<PartidoCalendario>, mes: MesCalendario) {
    if (mes.meses.isEmpty()) return
    stickyHeader(key = "selector-mes") {
        SelectorMes(
            mes = mes.actual,
            conAnio = mes.meses.first().year != mes.meses.last().year,
            hayAnterior = mes.indice > 0,
            haySiguiente = mes.indice < mes.meses.lastIndex,
            onAnterior = { mes.seleccionar(mes.meses[mes.indice - 1]) },
            onSiguiente = { mes.seleccionar(mes.meses[mes.indice + 1]) },
        )
    }
    val delMes = partidos.filter { mesDe(it) == mes.actual }
    if (delMes.isEmpty()) {
        item(key = "mes-vacio") {
            Text(
                stringResource(R.string.cal_mes_vacio),
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        items(delMes, key = { it.partido.id }) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) { TarjetaCalendario(it) }
        }
    }
}

@Composable
fun SelectorMes(
    mes: YearMonth,
    conAnio: Boolean,
    hayAnterior: Boolean,
    haySiguiente: Boolean,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
) {
    val nombre = mes.month.getDisplayName(TextStyle.FULL, Locale("es", "ES")).replaceFirstChar { it.uppercase() }
    val colores = IconButtonDefaults.iconButtonColors(
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f),
    )
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onAnterior, enabled = hayAnterior, colors = colores) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.cal_mes_anterior))
        }
        Text(
            text = if (conAnio) "$nombre ${mes.year}" else nombre,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
        )
        IconButton(onClick = onSiguiente, enabled = haySiguiente, colors = colores) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.cal_mes_siguiente))
        }
    }
}

@Composable
fun TarjetaCalendario(item: PartidoCalendario) {
    val partido = item.partido
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, GrisLinea),
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val enDirecto = partido.estado == "EN_DIRECTO"
            if (enDirecto) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error))
                    Text(
                        stringResource(R.string.directo_etiqueta),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            Text(
                "${stringResource(R.string.cal_jornada, partido.jornada)} · ${fechaLegible(partido.fecha)} · ${partido.hora.take(5)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Tipo de partido: categoría · fase · grupo
            item.competicion?.let {
                Text(
                    it.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                EquipoMarcador(partido.local, Modifier.weight(1f))
                val marcador = if (partido.puntosLocal != null && partido.puntosVisitante != null) {
                    "${partido.puntosLocal} - ${partido.puntosVisitante}"
                } else "VS"
                Text(
                    marcador,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                EquipoMarcador(partido.visitante, Modifier.weight(1f))
            }
            // En directo: cuarto y minuto
            if (enDirecto) {
                val tiempo = listOfNotNull(
                    partido.cuarto?.let { stringResource(R.string.directo_cuarto, it) },
                    partido.minuto?.let { stringResource(R.string.directo_minuto, it) },
                ).joinToString(" · ")
                if (tiempo.isNotEmpty()) {
                    Text(
                        tiempo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
            // Campo de juego: pabellón y, si se conoce, su dirección
            if (item.pabellon != null || item.direccion != null) {
                HorizontalDivider(color = GrisLinea, modifier = Modifier.padding(bottom = 10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    Column {
                        item.pabellon?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        item.direccion?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// "2026-11-14" -> "14/11/2026"; si no se puede interpretar se deja tal cual
private fun fechaLegible(fecha: String): String =
    runCatching { LocalDate.parse(fecha).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(fecha)
