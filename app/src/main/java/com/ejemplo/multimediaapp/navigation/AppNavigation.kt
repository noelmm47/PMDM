package com.ejemplo.multimediaapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ejemplo.multimediaapp.screens.pizarra.PizarraScreen
import com.ejemplo.multimediaapp.screens.procesamiento.ProcesamientoScreen
import com.ejemplo.multimediaapp.screens.reproductor.ReproductorScreen
sealed class Screen(val route: String) {
    data object Reproductor : Screen("reproductor")
    data object Pizarra : Screen("pizarra")
    data object Procesamiento : Screen("procesamiento")
}
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Reproductor.route) {
        composable(Screen.Reproductor.route) {
            ReproductorScreen(onNavigate = { navController.navigate(it) })
        }
        composable(Screen.Pizarra.route) {
            PizarraScreen(onNavigate = { navController.navigate(it) })
        }
        composable(Screen.Procesamiento.route) {
            ProcesamientoScreen(onNavigate = { navController.navigate(it) })
        }
    }
}