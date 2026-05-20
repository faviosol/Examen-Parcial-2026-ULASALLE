package com.solorzano.juegocolores.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.solorzano.juegocolores.model.GameResult
import com.solorzano.juegocolores.ui.theme.Amarillo
import com.solorzano.juegocolores.ui.theme.Azul
import com.solorzano.juegocolores.ui.theme.Morado
import com.solorzano.juegocolores.ui.theme.Naranja
import com.solorzano.juegocolores.ui.theme.Rojo
import com.solorzano.juegocolores.ui.theme.Verde
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("juego_prefs", Context.MODE_PRIVATE)

    val colores = listOf(
        Pair("Rojo", Rojo),
        Pair("Verde", Verde),
        Pair("Azul", Azul),
        Pair("Amarillo", Amarillo),
        Pair("Naranja", Naranja),
        Pair("Morado", Morado)
    )

    private val _colorActual = MutableStateFlow(Color.Red)
    val colorActual: StateFlow<Color> = _colorActual

    private val _nombreColorActual = MutableStateFlow("Rojo")

    private val _puntaje = MutableStateFlow(0)
    val puntaje: StateFlow<Int> = _puntaje

    private val _tiempoRestante = MutableStateFlow(30)
    val tiempoRestante: StateFlow<Int> = _tiempoRestante

    private val _juegoTerminado = MutableStateFlow(false)
    val juegoTerminado: StateFlow<Boolean> = _juegoTerminado

    private val _situacion = MutableStateFlow("")
    val situacion: StateFlow<String> = _situacion

    private val _highScore = MutableStateFlow(prefs.getInt("high_score", 0))
    val highScore: StateFlow<Int> = _highScore

    // Cargamos el historial guardado en SharedPreferences al iniciar la app
    private val _historial = MutableStateFlow<List<GameResult>>(cargarHistorial())
    val historial: StateFlow<List<GameResult>> = _historial

    private var numeroPartida = prefs.getInt("numero_partida", 0)
    private var timerJob: Job? = null

    //para que se pueda rotar la pantalla
    private var juegoIniciado = false

    // Convierte el texto guardado "5,3,8" en una lista de GameResult
    private fun cargarHistorial(): List<GameResult> {
        val guardado = prefs.getString("historial", "") ?: ""
        if (guardado.isEmpty()) return emptyList()
        return guardado.split(",").mapIndexed { indice, puntaje ->
            GameResult(score = puntaje.toInt(), gameNumber = indice + 1)
        }
    }

    // Convierte la lista a texto "5,3,8" y la guarda en SharedPreferences
    private fun guardarHistorial(lista: List<GameResult>) {
        val texto = lista.joinToString(",") { it.score.toString() }
        prefs.edit().putString("historial", texto).apply()
        prefs.edit().putInt("numero_partida", lista.size).apply()
    }

    fun iniciarJuego() {
        if (juegoIniciado) return
        juegoIniciado = true
        //Aqui usamos una forma que se conoce como patron de doble variable que consta de cambiar el acceso a privado en puntaje escribiendo antes _ de puntaje, tiempoRestante, juegoTerminado y situacion
        //esto solo afecta a MutableStateFlow
        _puntaje.value = 0
        _tiempoRestante.value = 30
        _juegoTerminado.value = false
        _situacion.value = ""
        generarNuevoColor()
        iniciarTimer()
    }

    fun reiniciarJuego() {
        juegoIniciado = false
        iniciarJuego()
    }

    private fun iniciarTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_tiempoRestante.value > 0) {
                delay(1000L)
                _tiempoRestante.value = _tiempoRestante.value - 1
            }
            terminarJuego()
        }
    }

    private fun terminarJuego() {
        _juegoTerminado.value = true
        timerJob?.cancel()

        val puntosFinal = _puntaje.value
        if (puntosFinal > _highScore.value) {
            _highScore.value = puntosFinal
            prefs.edit().putInt("high_score", puntosFinal).apply()
        }

        numeroPartida++
        val resultado = GameResult(score = puntosFinal, gameNumber = numeroPartida)
        val nuevaLista = _historial.value + resultado
        _historial.value = nuevaLista
        guardarHistorial(nuevaLista)
    }

    fun seleccionarColor(nombre: String) {
        if (_juegoTerminado.value) return

        if (nombre == _nombreColorActual.value) {
            _puntaje.value = _puntaje.value + 1
            _situacion.value = "¡Correcto!"
            generarNuevoColor()
        } else {
            _situacion.value = "¡Incorrecto!"
        }
    }

    private fun generarNuevoColor() {
        val indice = (colores.indices).random()
        _colorActual.value = colores[indice].second
        _nombreColorActual.value = colores[indice].first
    }
}
