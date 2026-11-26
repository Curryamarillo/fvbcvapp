package com.example.fbcvapp.navigation

import android.net.Uri

sealed class Routes(val route: String) {
    object SplashScreen : Routes("splash_screen")
    object LoginScreen : Routes("login_screen")

    // Usuario obligatorio en la ruta
    object HomeScreen : Routes("home_screen/{usuario}") {
        const val ARG_USUARIO = "usuario"
        fun create(usuario: String) = "home_screen/${Uri.encode(usuario)}"
    }

    // Ficha del usuario con sesión
    object FichaScreen : Routes("ficha_screen/{usuario}") {
        const val ARG_USUARIO = "usuario"
        fun create(usuario: String) = "ficha_screen/${Uri.encode(usuario)}"
    }

    object ClubScreen : Routes("club_screen")
    object CompeticionesScreen : Routes("competiciones_screen")
    object PartidosEnDirectoScreen : Routes("partidos_en_directo_screen")
}
