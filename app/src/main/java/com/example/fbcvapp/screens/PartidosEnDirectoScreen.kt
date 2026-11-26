package com.example.fbcvapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fbcvapp.R
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.viewmodel.PartidosEnDirectoViewModel
import com.example.fbcvapp.ui.ContenidoCarga
import com.example.fbcvapp.ui.PantallaConBarra
import com.example.fbcvapp.ui.TarjetaCalendario

// pantalla partidos en directo
@Composable
fun PartidosEnDirectoScreen(
    viewModel: PartidosEnDirectoViewModel,
    onAtras: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val estado by viewModel.estado.observeAsState(Carga.Cargando)

    PantallaConBarra(stringResource(R.string.home_directo), onAtras, modifier) {
        ContenidoCarga(estado, viewModel::reintentar) { partidos ->
            if (partidos.isEmpty()) {
                Text(
                    stringResource(R.string.directo_vacio),
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(partidos, key = { it.partido.id }) { TarjetaCalendario(it) }
                }
            }
        }
    }
}
