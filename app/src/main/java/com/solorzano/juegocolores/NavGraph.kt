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
    //Este archivo es muy interesante porque permite hacer un recuerdo en cuanto a la navegación por las interfaces, mediante la función rememberNavController
    //nos permite recorrer adelante y atrás sin que se rompa diría que es como un GPS
    val navController = rememberNavController()
    val viewModel: GameViewModel = viewModel()
//Aqui simplemente lo que pasa es la navegación que esta separada del contexto de los puntajes del juego al momento de girar la pantalla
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
                    navController.navigate("game") {
                        popUpTo("welcome")
                    }
                }
            )
        }
    }
}
