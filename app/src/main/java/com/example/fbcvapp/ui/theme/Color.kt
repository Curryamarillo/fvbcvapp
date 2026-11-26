package com.example.fbcvapp.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta muestreada de las capturas del enunciado (app oficial FBCV). Valores aproximados (JPEG).
val AzulFbcv        = Color(0xFF1F437B) // topBar, bottomBar, cabeceras de sección
val AzulFbcvOscuro  = Color(0xFF183C6C) // status bar, pressed
val AzulFbcvClaro   = Color(0xFF647799) // textos secundarios sobre blanco, iconos inactivos
val NaranjaFbcv     = Color(0xFFE4541A) // acento: botón Competiciones, pestaña activa, iconos de contacto
val VerdeStats      = Color(0xFFA8CC00) // donuts de T1/T2/T3 en Estadísticas
val RojoDirecto     = Color(0xFFE30C30) // punto "EN DIRECTO"
val GrisFondo       = Color(0xFFF1F1F2) // fondo de pantallas y separadores
val GrisLinea       = Color(0xFFDDDDE0) // divisores de lista
val GrisBanda       = Color(0xFFECECEE) // círculo y banda del botón "Club" en el Home
val Blanco          = Color(0xFFFFFFFF)
val TextoPrincipal  = Color(0xFF1B1B1F)

// Formularios sobre fondo azul (Login / Registro)
val ErrorClaro      = Color(0xFFFF8A80)                 // error legible sobre azul oscuro (RojoDirecto no contrasta)
val BlancoSuave     = Blanco.copy(alpha = 0.85f)        // enlaces / acciones secundarias
val BlancoMedio     = Blanco.copy(alpha = 0.70f)        // etiquetas y acciones terciarias
val BlancoApagado   = Blanco.copy(alpha = 0.50f)        // texto deshabilitado
val BordeCampo      = Blanco.copy(alpha = 0.30f)        // borde de campo en reposo
val BordeTenue      = Blanco.copy(alpha = 0.12f)        // borde de tarjeta / campo deshabilitado
