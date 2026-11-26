package com.example.fbcvapp.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fbcvapp.R
import com.example.fbcvapp.ui.BarraNavegacion
import com.example.fbcvapp.ui.theme.FbcvAppTheme
import com.example.fbcvapp.ui.theme.GrisBanda

private val DIAMETRO_CIRCULO = 128.dp
private val GROSOR_BANDA = 56.dp
private const val INCLINACION_BANDA = -10f // grados; negativo = sube hacia la derecha

// pantalla principal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuario: String,
    onFicha: () -> Unit,
    onClub: () -> Unit,
    onCompeticiones: () -> Unit,
    onPartidosEnDirecto: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface, // el blanco de la app
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Image(
                        painter = painterResource(R.drawable.logo_letra),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.height(40.dp),
                        contentScale = ContentScale.Fit,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        bottomBar = { BarraNavegacion(usuario, onCerrarSesion) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            FilaAgregar(onClick = onFicha)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // fondo = color del círculo y de su banda; colorIcono = color del icono
                    BotonCircular(
                        icono = R.drawable.ic_baloncesto, texto = R.string.home_club, onClick = onClub,
                        fondo = GrisBanda, colorIcono = MaterialTheme.colorScheme.primary,
                    )
                    BotonCircular(
                        icono = R.drawable.ic_competiciones, texto = R.string.home_competiciones,
                        onClick = onCompeticiones,
                        fondo = MaterialTheme.colorScheme.secondary, colorIcono = MaterialTheme.colorScheme.primary,
                    )
                    BotonCircular(
                        icono = R.drawable.ic_directo, texto = R.string.home_directo, onClick = onPartidosEnDirecto,
                        fondo = MaterialTheme.colorScheme.primary, colorIcono = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

// fila entre lineas azules
@Composable
private fun FilaAgregar(onClick: () -> Unit) {
    Column {
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    .clickable(role = Role.Button, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.home_agregar),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
    }
}

// Circulo con su boton
@Composable
private fun BotonCircular(
    @DrawableRes icono: Int,
    @StringRes texto: Int,
    onClick: () -> Unit,
    fondo: Color,
    colorIcono: Color,
    modifier: Modifier = Modifier,
) {
    // Toda la zona (círculo + texto) es pulsable, pero el efecto de pulsación se pinta solo en el círculo
    val interaccion = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clickable(
                interactionSource = interaccion,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(DIAMETRO_CIRCULO)
                // La banda se dibuja ANTES del clip circular, así que sobresale del círculo.
                // El contenedor con scroll la recorta en los bordes de la pantalla.
                .drawBehind {
                    val largo = size.width * 12 // sobrado para llegar a ambos bordes
                    rotate(degrees = INCLINACION_BANDA, pivot = center) {
                        drawRect(
                            color = fondo,
                            topLeft = Offset(center.x - largo / 2, center.y - GROSOR_BANDA.toPx() / 2),
                            size = Size(largo, GROSOR_BANDA.toPx()),
                        )
                    }
                }
                .clip(CircleShape)
                .background(fondo)
                .indication(interaccion, ripple()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = colorIcono,
                modifier = Modifier.size(DIAMETRO_CIRCULO / 2),
            )
        }
        Text(
            text = stringResource(texto).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    FbcvAppTheme { HomeScreen("ana", {}, {}, {}, {}, {}) }
}
