package com.solorzano.juegocolores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.solorzano.juegocolores.ui.theme.JuegoColoresTheme

// Punto de entrada de la app. Solo aplica el tema y delega toda la navegación a NavGraph
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JuegoColoresTheme {
                NavGraph()
            }
        }
    }
}