package com.solorzano.juegocolores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.solorzano.juegocolores.ui.theme.JuegoColoresTheme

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
