package com.example.fbcvapp.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.R
import com.example.fbcvapp.data.model.Club
import com.example.fbcvapp.ui.ContenidoCarga
import com.example.fbcvapp.ui.Escudo
import com.example.fbcvapp.presentation.viewmodel.ClubDetalleViewModel
import com.example.fbcvapp.presentation.viewmodel.ClubViewModel
import com.example.fbcvapp.ui.PantallaConBarra

// buscador de clubes
@Composable
fun ClubScreen(
    viewModel: ClubViewModel,
    detalleViewModel: ClubDetalleViewModel,
    usuario: String,
    onAtras: () -> Unit,
    onInicio: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var seleccionado by rememberSaveable { mutableStateOf<Int?>(null) }
    BackHandler(enabled = seleccionado != null) { seleccionado = null }

    val clubId = seleccionado
    if (clubId != null) {
        ClubDetalleScreen(
            viewModel = detalleViewModel,
            clubId = clubId,
            usuario = usuario,
            onAtras = { seleccionado = null },
            onInicio = onInicio,
            onCerrarSesion = onCerrarSesion,
            modifier = modifier,
        )
        return
    }

    val busqueda by viewModel.busqueda.observeAsState("")
    val estado by viewModel.estado.observeAsState(Carga.Cargando)

    PantallaConBarra(stringResource(R.string.home_club), onAtras, modifier) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = viewModel::buscar,
                label = { Text(stringResource(R.string.club_buscar)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            ContenidoCarga(estado, viewModel::reintentar) { clubes ->
                if (clubes.isEmpty()) {
                    Text(
                        stringResource(R.string.club_vacio),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(clubes, key = { it.id }) { club ->
                            FilaClub(club, onClick = { seleccionado = club.id })
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaClub(club: Club, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Escudo(club.slug, Modifier.size(48.dp))
        Column {
            Text(club.nombre, style = MaterialTheme.typography.titleMedium)
            club.provincia?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
