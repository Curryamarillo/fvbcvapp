package com.example.fbcvapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val EsquemaFbcv = lightColorScheme(
    primary = AzulFbcv,
    onPrimary = Blanco,
    primaryContainer = AzulFbcvOscuro,
    onPrimaryContainer = Blanco,
    secondary = NaranjaFbcv,
    onSecondary = Blanco,
    tertiary = VerdeStats,
    error = RojoDirecto,
    background = GrisFondo,
    onBackground = TextoPrincipal,
    surface = Blanco,
    onSurface = TextoPrincipal,
    surfaceVariant = GrisFondo,
    onSurfaceVariant = AzulFbcvClaro,
    outlineVariant = GrisLinea,
)

// La app original usa mayúsculas y peso semibold en cabeceras. Si añades Montserrat
// (res/font/montserrat_*.ttf), sustituye FontFamily.Default por ella aquí.
private val TipografiaFbcv = Typography(
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = 0.5.sp),
    labelLarge  = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.8.sp),
    bodyMedium  = TextStyle(fontWeight = FontWeight.Normal,   fontSize = 14.sp),
    bodySmall   = TextStyle(fontWeight = FontWeight.Normal,   fontSize = 12.sp),
)

/** Colores de OutlinedTextField para formularios sobre fondo azul (Login / Registro). */
@Composable
fun camposSobreAzul() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Blanco,
    unfocusedTextColor = Blanco,
    disabledTextColor = BlancoApagado,
    errorTextColor = Blanco,
    focusedBorderColor = NaranjaFbcv,
    unfocusedBorderColor = BordeCampo,
    disabledBorderColor = BordeTenue,
    errorBorderColor = ErrorClaro,
    focusedLabelColor = NaranjaFbcv,
    unfocusedLabelColor = BlancoMedio,
    errorLabelColor = ErrorClaro,
    cursorColor = NaranjaFbcv,
    errorCursorColor = ErrorClaro,
)

@Composable
fun FbcvAppTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = AzulFbcvOscuro.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(colorScheme = EsquemaFbcv, typography = TipografiaFbcv, content = content)
}
