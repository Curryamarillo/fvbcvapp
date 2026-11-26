package com.example.fbcvapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcvapp.R
import com.example.fbcvapp.presentation.viewmodel.LoginUiState
import com.example.fbcvapp.presentation.viewmodel.LoginViewModel
import com.example.fbcvapp.ui.theme.BlancoMedio
import com.example.fbcvapp.ui.theme.BlancoSuave
import com.example.fbcvapp.ui.theme.BordeTenue
import com.example.fbcvapp.ui.theme.ErrorClaro
import com.example.fbcvapp.ui.theme.FbcvAppTheme
import com.example.fbcvapp.ui.theme.camposSobreAzul

// Pantalla de login: conecta el ViewModel con la UI
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginOk: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val estado by viewModel.estado.observeAsState(LoginUiState())
    val loginOk by viewModel.loginOk.observeAsState()
    LaunchedEffect(loginOk) {
        loginOk?.let {
            viewModel.consumirLoginOk()
            onLoginOk(it)
        }
    }

    LoginContent(
        cargando = estado.cargando,
        error = estado.error,
        onEnviar = viewModel::enviar,
        onEditar = viewModel::limpiarError,
        modifier = modifier,
    )
}

@Composable
private fun LoginContent(
    cargando: Boolean,
    error: String?,
    onEnviar: (usuario: String, password: String, repetir: String?, mensajeNoCoinciden: String) -> Unit,
    onEditar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var repetir by rememberSaveable { mutableStateOf("") }
    var verPassword by rememberSaveable { mutableStateOf(false) }
    var modoRegistro by rememberSaveable { mutableStateOf(false) }

    val noCoinciden = stringResource(R.string.login_no_coinciden)

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_letra),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().size(100.dp),
                contentScale = ContentScale.Fit,
            )

            Card(
                modifier = Modifier.padding(top = 32.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, BordeTenue),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (modoRegistro) R.string.login_titulo_registro else R.string.login_titulo
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    OutlinedTextField(
                        value = usuario,
                        onValueChange = { usuario = it; onEditar() },
                        label = { Text(stringResource(R.string.login_usuario)) },
                        singleLine = true,
                        enabled = !cargando,
                        isError = error != null,
                        colors = camposSobreAzul(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; onEditar() },
                        label = { Text(stringResource(R.string.login_password)) },
                        singleLine = true,
                        enabled = !cargando,
                        isError = error != null,
                        colors = camposSobreAzul(),
                        visualTransformation =
                            if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(
                                onClick = { verPassword = !verPassword },
                                colors = ButtonDefaults.textButtonColors(contentColor = BlancoMedio),
                            ) {
                                Text(stringResource(if (verPassword) R.string.login_ocultar else R.string.login_mostrar))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (modoRegistro) {
                        OutlinedTextField(
                            value = repetir,
                            onValueChange = { repetir = it; onEditar() },
                            label = { Text(stringResource(R.string.login_repetir)) },
                            singleLine = true,
                            enabled = !cargando,
                            isError = error != null,
                            colors = camposSobreAzul(),
                            visualTransformation =
                                if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    error?.let {
                        Text(text = it, color = ErrorClaro, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { onEnviar(usuario, password, if (modoRegistro) repetir else null, noCoinciden) },
                        enabled = !cargando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (cargando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Text(
                            fontSize = 16.sp,
                            text = stringResource(
                                if (modoRegistro) R.string.login_boton_registro else R.string.login_entrar
                            ))
                    }

                    TextButton(
                        onClick = {
                            modoRegistro = !modoRegistro
                            repetir = ""
                            onEditar()
                        },
                        enabled = !cargando,
                        colors = ButtonDefaults.textButtonColors(contentColor = BlancoSuave),
                        modifier = Modifier.fillMaxWidth(),
                    ) {

                        Text(
                            fontSize = 16.sp,
                            text = stringResource(
                                if (modoRegistro) R.string.login_ir_login else R.string.login_ir_registro
                            ))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    FbcvAppTheme { LoginContent(cargando = false, error = null, onEnviar = { _, _, _, _ -> }, onEditar = {}) }
}
