package com.solorzano.juegocolores.ui.screens

import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solorzano.juegocolores.R
import com.solorzano.juegocolores.viewmodel.GameViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: GameViewModel, onJuegoTerminado: () -> Unit) {

    val colorActual by viewModel.colorActual.collectAsState()
    val puntaje by viewModel.puntaje.collectAsState()
    val tiempoRestante by viewModel.tiempoRestante.collectAsState()
    val juegoTerminado by viewModel.juegoTerminado.collectAsState()
    val situacion by viewModel.situacion.collectAsState()
//Variables que involucran a la rotación del juego
    val configuracion = LocalConfiguration.current
    val esHorizontal = configuracion.orientation == Configuration.ORIENTATION_LANDSCAPE

    val colorAnimado by animateColorAsState(
        targetValue = colorActual,
        animationSpec = tween(durationMillis = 500)
    )

    LaunchedEffect(Unit) {
        viewModel.iniciarJuego()
    }

    LaunchedEffect(juegoTerminado) {
        if (juegoTerminado) {
            onJuegoTerminado()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.puntaje) + puntaje,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.tiempo) + tiempoRestante + stringResource(R.string.segundos),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(if (esHorizontal) 8.dp else 32.dp))
//En esta sección lo que hacemos es involucrar al tamaño para que al rotar se puedan visualizar las 6 opciones puesto que al rotar solo observamos 2.
            Box(
                modifier = Modifier
                    .size(if (esHorizontal) 80.dp else 200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorAnimado)
            )

            Spacer(modifier = Modifier.height(if (esHorizontal) 8.dp else 24.dp))

            Text(text = stringResource(R.string.que_color), fontSize = 18.sp)

            Spacer(modifier = Modifier.height(if (esHorizontal) 4.dp else 8.dp))

            if (situacion.isNotEmpty()) {
                Text(
                    text = situacion,
                    fontSize = 16.sp,
                    color = if (situacion == stringResource(R.string.correcto)) Color(0xFF4CAF50) else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val filas = viewModel.colores.chunked(2)
            filas.forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fila.forEach { (nombre, color) ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val presionado by interactionSource.collectIsPressedAsState()
                        val escala by animateFloatAsState(
                            targetValue = if (presionado) 0.92f else 1f,
                            animationSpec = tween(durationMillis = 100)
                        )
                        Button(
                            onClick = { viewModel.seleccionarColor(nombre) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .graphicsLayer(scaleX = escala, scaleY = escala),
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            interactionSource = interactionSource
                        ) {
                            Text(text = nombre, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
