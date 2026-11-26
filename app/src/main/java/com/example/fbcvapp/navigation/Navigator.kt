package com.example.fbcvapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fbcvapp.presentation.viewmodel.EstadoSesion
import com.example.fbcvapp.presentation.viewmodel.SesionViewModel
import com.example.fbcvapp.screens.ClubScreen
import com.example.fbcvapp.screens.CompeticionesScreen
import com.example.fbcvapp.screens.FichaScreen
import com.example.fbcvapp.screens.HomeScreen
import com.example.fbcvapp.screens.LoginScreen
import com.example.fbcvapp.screens.PartidosEnDirectoScreen
import com.example.fbcvapp.screens.SplashScreen
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val SPLASH_MS = 1500L.milliseconds

/** Grafo de navegación: Splash -> Login -> Home -> (Club | Competiciones | Partidos en directo). */
@Composable
fun Navigator(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val sesionViewModel: SesionViewModel = viewModel()
    val estadoSesion by sesionViewModel.estado.observeAsState(EstadoSesion.Desconocida)
    val usuarioActual = (estadoSesion as? EstadoSesion.Activa)?.usuario.orEmpty()

    // Cierra la sesión y vacía el back stack (lo usan Home y las pantallas con barra inferior)
    val cerrarSesion = {
        sesionViewModel.cerrar()
        navController.navigate(Routes.LoginScreen.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SplashScreen.route,
        modifier = modifier,
    ) {
        composable(Routes.SplashScreen.route) {
            val sesion by sesionViewModel.estado.observeAsState(EstadoSesion.Desconocida)
            var splashTerminado by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(SPLASH_MS)
                splashTerminado = true
            }
            // Pasados el splash y la lectura de la sesión: con sesión guardada se salta el login
            LaunchedEffect(splashTerminado, sesion) {
                if (!splashTerminado) return@LaunchedEffect
                val destino = when (val actual = sesion) {
                    EstadoSesion.Desconocida -> return@LaunchedEffect
                    EstadoSesion.SinSesion -> Routes.LoginScreen.route
                    is EstadoSesion.Activa -> Routes.HomeScreen.create(actual.usuario)
                }
                navController.navigate(destino) {
                    popUpTo(Routes.SplashScreen.route) { inclusive = true }
                }
            }
            SplashScreen()
        }

        composable(Routes.LoginScreen.route) {
            LoginScreen(
                viewModel = viewModel(),
                onLoginOk = { usuario ->
                    sesionViewModel.iniciar(usuario)
                    navController.navigate(Routes.HomeScreen.create(usuario)) {
                        popUpTo(Routes.LoginScreen.route) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.HomeScreen.route,
            arguments = listOf(navArgument(Routes.HomeScreen.ARG_USUARIO) { type = NavType.StringType }),
        ) { entry ->
            HomeScreen(
                usuario = entry.arguments?.getString(Routes.HomeScreen.ARG_USUARIO).orEmpty(),
                onFicha = {
                    navController.navigate(
                        Routes.FichaScreen.create(entry.arguments?.getString(Routes.HomeScreen.ARG_USUARIO).orEmpty())
                    )
                },
                onClub = { navController.navigate(Routes.ClubScreen.route) },
                onCompeticiones = { navController.navigate(Routes.CompeticionesScreen.route) },
                onPartidosEnDirecto = { navController.navigate(Routes.PartidosEnDirectoScreen.route) },
                onCerrarSesion = cerrarSesion,
            )
        }

        composable(
            route = Routes.FichaScreen.route,
            arguments = listOf(navArgument(Routes.FichaScreen.ARG_USUARIO) { type = NavType.StringType }),
        ) { entry ->
            FichaScreen(
                viewModel = viewModel(),
                usuario = entry.arguments?.getString(Routes.FichaScreen.ARG_USUARIO).orEmpty(),
                onAtras = { navController.popBackStack() },
            )
        }

        composable(Routes.ClubScreen.route) {
            ClubScreen(
                viewModel = viewModel(),
                detalleViewModel = viewModel(),
                usuario = usuarioActual,
                onAtras = { navController.popBackStack() },
                onInicio = { navController.popBackStack(Routes.HomeScreen.route, inclusive = false) },
                onCerrarSesion = cerrarSesion,
            )
        }

        composable(Routes.CompeticionesScreen.route) {
            CompeticionesScreen(
                viewModel = viewModel(),
                usuario = usuarioActual,
                onAtras = { navController.popBackStack() },
                onInicio = { navController.popBackStack(Routes.HomeScreen.route, inclusive = false) },
                onCerrarSesion = cerrarSesion,
            )
        }

        composable(Routes.PartidosEnDirectoScreen.route) {
            PartidosEnDirectoScreen(viewModel = viewModel(), onAtras = { navController.popBackStack() })
        }
    }
}
