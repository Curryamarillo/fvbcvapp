package com.example.fbcvapp.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fbcvapp.R
import com.example.fbcvapp.data.model.Ficha
import com.example.fbcvapp.presentation.common.Carga
import com.example.fbcvapp.presentation.viewmodel.FichaUiState
import com.example.fbcvapp.presentation.viewmodel.FichaViewModel
import com.example.fbcvapp.ui.ContenidoCarga
import com.example.fbcvapp.ui.PantallaConBarra

// ficha del usuario
@Composable
fun FichaScreen(
    viewModel: FichaViewModel,
    usuario: String,
    onAtras: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val estado by viewModel.estado.observeAsState(Carga.Cargando)
    val guardado by viewModel.guardado.observeAsState(FichaUiState())
    val foto by viewModel.foto.observeAsState()
    // este remember se encarga de la foto
    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::cambiarFoto)
    }
    LaunchedEffect(usuario) { viewModel.cargar(usuario) }

    PantallaConBarra(stringResource(R.string.ficha_titulo), onAtras, modifier) {
        ContenidoCarga(estado, viewModel::reintentar) { ficha ->
            FichaFormulario(
                ficha = ficha,
                foto = foto,
                guardado = guardado,
                onCambiarFoto = {
                    selectorFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onEditar = viewModel::limpiarMensaje,
                onGuardar = viewModel::guardar,
            )
        }
    }
}

@Composable
private fun FichaFormulario(
    ficha: Ficha,
    foto: Bitmap?,
    guardado: FichaUiState,
    onCambiarFoto: () -> Unit,
    onEditar: () -> Unit,
    onGuardar: (Ficha) -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(ficha.nombre) }
    var apellidos by rememberSaveable { mutableStateOf(ficha.apellidos) }
    var email by rememberSaveable { mutableStateOf(ficha.email) }
    var telefono by rememberSaveable { mutableStateOf(ficha.telefono) }

    val colores = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.secondary,
        focusedLabelColor = MaterialTheme.colorScheme.secondary,
        cursorColor = MaterialTheme.colorScheme.secondary,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Foto + usuario: el usuario identifica la ficha y no se edita
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Sin foto elegida se ve un icono genérico de persona
            val avatar = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                .clickable(role = Role.Button, onClick = onCambiarFoto)
            if (foto != null) {
                val pintor = remember(foto) { BitmapPainter(foto.asImageBitmap()) }
                Image(
                    painter = pintor,
                    contentDescription = stringResource(R.string.ficha_foto),
                    contentScale = ContentScale.Crop,
                    modifier = avatar,
                )
            } else {
                Box(
                    modifier = avatar.background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_persona),
                        contentDescription = stringResource(R.string.ficha_foto),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.ficha_usuario),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = ficha.usuario,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(onClick = onCambiarFoto, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(R.string.ficha_cambiar_foto), color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it; onEditar() },
            label = { Text(stringResource(R.string.ficha_nombre)) },
            singleLine = true,
            colors = colores,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = apellidos,
            onValueChange = { apellidos = it; onEditar() },
            label = { Text(stringResource(R.string.ficha_apellidos)) },
            singleLine = true,
            colors = colores,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; onEditar() },
            label = { Text(stringResource(R.string.ficha_email)) },
            singleLine = true,
            colors = colores,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it; onEditar() },
            label = { Text(stringResource(R.string.ficha_telefono)) },
            singleLine = true,
            colors = colores,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )

        guardado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (guardado.guardada) {
            Text(stringResource(R.string.ficha_guardada), color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = { onGuardar(Ficha(ficha.usuario, nombre, apellidos, email, telefono)) },
            enabled = !guardado.guardando,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (guardado.guardando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(stringResource(R.string.ficha_guardar))
        }
    }
}
