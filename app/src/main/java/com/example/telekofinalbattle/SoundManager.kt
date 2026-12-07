package com.example.telekofinalbattle

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

class SoundManager(private val context: Context) {
    private var musicPlayer: MediaPlayer? = null

    // SOUNDPOOL: El motor de audio de baja latencia
    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<Int, Int>() // Diccionario para guardar los sonidos cargados

    init {
        // Configuración profesional de audio
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10) // Hasta 10 sonidos a la vez
            .setAudioAttributes(audioAttributes)
            .build()

        // --- PRE-CARGA DE SONIDOS (Crucial para eliminar el delay) ---
        // Aquí cargamos todos tus efectos en la memoria RAM al iniciar
        loadSound(R.raw.mouse_click_sound)
        loadSound(R.raw.dbz_teleport)
        loadSound(R.raw.golpe)
        loadSound(R.raw.carga_ki)
        loadSound(R.raw.transformacion_goku)

        // Carga opcional (si existen)
        try { loadSound(R.raw.kamehameha) } catch (e: Exception) {}
        try { loadSound(R.raw.vegeta_final_flash) } catch (e: Exception) {}
    }

    // Función interna para cargar
    private fun loadSound(resId: Int) {
        val soundId = soundPool.load(context, resId, 1)
        soundMap[resId] = soundId
    }

    // ---------------------------------------------------------
    // 1. EFECTOS DE SONIDO (INSTANTÁNEOS CON SOUNDPOOL)
    // ---------------------------------------------------------
    fun playSfx(resId: Int, speed: Float = 1.0f, volume: Float = 1.0f) {
        val soundId = soundMap[resId]

        if (soundId != null) {
            // play(id, volIzquierda, volDerecha, prioridad, loop, velocidad)
            soundPool.play(soundId, volume, volume, 1, 0, speed)
        } else {
            // Si el sonido no estaba cargado, lo cargamos para la próxima vez
            // (La primera vez no sonará si no estaba pre-cargado, pero evitamos crasheos)
            loadSound(resId)
        }
    }

    // Para compatibilidad con tu código anterior de UI
    fun playUiSound(resId: Int) {
        playSfx(resId, 1.0f, 1.0f)
    }

    // ---------------------------------------------------------
    // 2. MÚSICA DE FONDO (CON MEDIAPLAYER - ARCHIVOS LARGOS)
    // ---------------------------------------------------------
    fun playMusic(resId: Int) {
        try {
            stopMusic()
            musicPlayer = MediaPlayer.create(context, resId)
            musicPlayer?.isLooping = true
            musicPlayer?.setVolume(0.5f, 0.5f)
            musicPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopMusic() {
        musicPlayer?.stop()
        musicPlayer?.release()
        musicPlayer = null
    }

    // Limpieza de memoria al cerrar la app
    fun release() {
        stopMusic()
        soundPool.release()
    }
}