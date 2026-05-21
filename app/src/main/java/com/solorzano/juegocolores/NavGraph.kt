package com.solorzano.juegocolores

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.solorzano.juegocolores.ui.screens.GameScreen
import com.solorzano.juegocolores.ui.screens.ResultScreen
import com.solorzano.juegocolores.ui.screens.WelcomeScreen
import com.solorzano.juegocolores.viewmodel.GameViewModel

@Composable
fun NavGraph() {
    // rememberNavController actúa como el GPS de la app: recuerda en qué pantalla estamos
    val navController = rememberNavController()
    // El ViewModel se crea aquí y se comparte entre GameScreen y ResultScreen
    // para que el puntaje no se pierda al cambiar de pantalla
    val viewModel: GameViewModel = viewModel()

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(
                onIniciarJuego = {
                    navController.navigate("game")
                }
            )
        }
        composable("game") {
            GameScreen(
                viewModel = viewModel,
                onJuegoTerminado = {
                    navController.navigate("result")
                }
            )
        }
        composable("result") {
            ResultScreen(
                viewModel = viewModel,
                onVolverAJugar = {
                    viewModel.reiniciarJuego()
                    // popUpTo limpia el stack hasta "welcome" para que al presionar atrás
                    // desde el juego no regrese a la pantalla de resultados anterior
                    navController.navigate("game") {
                        popUpTo("welcome")
                    }
                }
            )
        }
    }
}
