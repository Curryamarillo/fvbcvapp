package com.example.fbcvapp.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fbcvapp.R
import com.example.fbcvapp.ui.theme.BlancoMedio

// Barra de navegación, solo se pinta el icono de la pelota y no tiene interacción
// He agregado un Dropdown Menu para cerrar sesión y así probar el login
@Composable
fun BarraNavegacion(usuario: String, onCerrarSesion: () -> Unit) {
    var menuAbierto by remember { mutableStateOf(false) }

    NavigationBar(containerColor = MaterialTheme.colorScheme.primary) {
        ItemNavegacion(R.drawable.ic_baloncesto, R.string.nav_inicio, seleccionado = true, onClick = {})
        ItemNavegacion(R.drawable.ic_carnet, R.string.nav_carnet, onClick = {})
        ItemNavegacion(R.drawable.ic_favorito, R.string.nav_favoritos, onClick = {})
        ItemNavegacion(R.drawable.ic_notificaciones, R.string.nav_notificaciones, onClick = {})
        ItemNavegacion(
            icono = R.drawable.ic_menu,
            descripcion = R.string.nav_menu,
            onClick = { menuAbierto = true },
            extra = {
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_hola, usuario), fontWeight = FontWeight.SemiBold) },
                        onClick = {},
                        enabled = false,
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_cerrar_sesion)) },
                        leadingIcon = {
                            Icon(painterResource(R.drawable.ic_logout), contentDescription = null, Modifier.size(20.dp))
                        },
                        onClick = {
                            menuAbierto = false
                            onCerrarSesion()
                        },
                    )
                }
            },
        )
    }
}

@Composable
private fun RowScope.ItemNavegacion(
    @DrawableRes icono: Int,
    @StringRes descripcion: Int,
    onClick: () -> Unit,
    seleccionado: Boolean = false,
    extra: @Composable () -> Unit = {},
) {
    NavigationBarItem(
        selected = seleccionado,
        onClick = onClick,
        icon = {
            // El Box ancla el menú desplegable (si lo hay) al icono
            Box {
                Icon(
                    painter = painterResource(icono),
                    contentDescription = stringResource(descripcion),
                    modifier = Modifier.size(28.dp),
                )
                extra()
            }
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.secondary,
            unselectedIconColor = BlancoMedio,
            indicatorColor = Color.Transparent,
        ),
    )
}
