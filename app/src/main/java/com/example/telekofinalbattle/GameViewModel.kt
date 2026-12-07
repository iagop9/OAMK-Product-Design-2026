package com.example.telekofinalbattle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.telekofinalbattle.logic.* // Importamos tu carpeta logic

class GameViewModel(application: Application) : AndroidViewModel(application) {

    // --- ESTADO DE LA UI (Compose observa estas variables) ---
    var jugador by mutableStateOf(GuerreroZ.crearGoku())
    var ia by mutableStateOf(GuerreroZ.crearFreezer())

    var textoLog by mutableStateOf("¡Bienvenido! Elige nivel.")
    var turnoJugador by mutableStateOf(true)
    var juegoTerminado by mutableStateOf(false)

    // Un contador "truco" para forzar que la pantalla se actualice cuando cambia la vida
    var refreshTrigger by mutableStateOf(0)

    // --- CONFIGURACIÓN INTERNA ---
    private var esModoDificil = false
    private var agenteRL: AgenteRL? = null

    // 1. INICIAR COMBATE
    fun iniciarCombate(modoDificil: Boolean) {
        esModoDificil = modoDificil
        juegoTerminado = false
        turnoJugador = true
        refreshTrigger = 0

        // Reiniciar personajes
        jugador = GuerreroZ.crearGoku()
        ia = if (modoDificil) GuerreroZ.crearCell() else GuerreroZ.crearFreezer()

        textoLog = if (modoDificil) "MODO DIFÍCIL: vs Cell (IA RL)" else "MODO FÁCIL: vs Freezer (Heurística)"

        // Cargar cerebro si es difícil
        if (esModoDificil && agenteRL == null) {
            // Aquí usamos el método nuevo que añadiste en el Paso 1
            agenteRL = AgenteRL.cargarEstadoDesdeAssets(getApplication(), "agente_rl_estado.ser")
            agenteRL?.epsilon = 0.0 // Modo serio (sin movimientos aleatorios)
        }
    }

    // 2. TURNO DEL JUGADOR (Tú pulsas un botón)
    fun ejecutarTurnoJugador(ataque: Ataque) {
        if (!turnoJugador || juegoTerminado) return

        // Atacas
        jugador.usarAtaque(ataque, ia)
        textoLog = "¡Usaste ${ataque.nombre}!"
        actualizarPantalla()

        if (!ia.estaVivo()) {
            textoLog = "¡VICTORIA! Has ganado."
            juegoTerminado = true
            return
        }

        // Turno de la IA
        turnoJugador = false
        ejecutarTurnoIA()
    }

    // 3. TURNO DE LA IA (Automático)
    private fun ejecutarTurnoIA() {
        // Elegimos qué cerebro usar
        val ataqueIA: Ataque = if (esModoDificil && agenteRL != null) {
            // --- CEREBRO DIFÍCIL (RL) ---

            // 1. Obtenemos los datos en formato primitivo (DoubleArray)
            val estadoArray = ia.obtenerStatsBaseRL()

            // 2. CONVERSIÓN: Creamos el Vector<Double> que exige Java
            val estadoVector = java.util.Vector<Double>()
            for (valor in estadoArray) {
                estadoVector.add(valor)
            }

            // 3. Llamada corregida: Pasamos solo el vector (1 argumento)
            val indice = agenteRL!!.seleccionarAccion(estadoVector)

            // 4. Protección: Aseguramos que el índice existe en la lista de ataques
            val indiceSeguro = indice.coerceIn(0, ia.movimientos.size - 1)
            ia.movimientos[indiceSeguro]

        } else {
            // --- CEREBRO FÁCIL (Heurística) ---
            IAHeuristica.seleccionarAtaque(ia, jugador)
        }

        // La IA ataca
        ia.usarAtaque(ataqueIA, jugador)
        textoLog += "\nEl rival usó ${ataqueIA.nombre}"

        // Forzamos actualización visual
        refreshTrigger++

        if (!jugador.estaVivo()) {
            textoLog = "¡DERROTA! Te han vencido."
            juegoTerminado = true
        }

        turnoJugador = true
    }

    private fun actualizarPantalla() {
        refreshTrigger++ // Esto avisa a Compose de que redibuje las barras de vida
    }
}