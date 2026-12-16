package com.ejemplo.multimediaapp.screens.reproductor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ejemplo.multimediaapp.media.AudioRecorder
import com.ejemplo.multimediaapp.media.MediaController
import com.ejemplo.multimediaapp.media.MediaSource
import com.ejemplo.multimediaapp.media.MediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
class ReproductorViewModel(app: Application) : AndroidViewModel(app) {
    private val controller = MediaController(app.applicationContext)
    private val recorder = AudioRecorder(app.applicationContext)   // ← NUEVO
    val state: StateFlow<MediaState> = controller.state
    private val _indice = MutableStateFlow(0)
    val indice: StateFlow<Int> = _indice.asStateFlow()
    private val _grabando = MutableStateFlow(false)               // ← NUEVO
    val grabando: StateFlow<Boolean> = _grabando.asStateFlow()    // ← NUEVO
    private var ultimaGrabacion: File? = null                     // ← NUEVO
    val completado: StateFlow<Boolean> = controller.completado

    fun cargarVideo() = controller.load(
        MediaSource.Url("https://samplelib.com/mp4/sample-5s.mp4")
    )
    fun cargarPista(i: Int) {
        _indice.value = i
        controller.load(ListaReproduccion.pistas[i].fuente)
    }
    fun siguiente() {
        cargarPista((_indice.value + 1) % ListaReproduccion.pistas.size)
    }
    fun anterior() {
        cargarPista((_indice.value - 1 + ListaReproduccion.pistas.size) % ListaReproduccion.pistas.size)
    }
    fun iniciarGrabacion() {                                      // ← NUEVO
        recorder.start()
        _grabando.value = true
    }
    fun detenerGrabacion() {                                      // ← NUEVO
        ultimaGrabacion = recorder.stop()
        _grabando.value = false
    }
    fun reproducirGrabacion() {                                   // ← NUEVO
        ultimaGrabacion?.let { controller.load(MediaSource.Archivo(it.absolutePath)) }
    }
    fun play() = controller.play()
    fun pause() = controller.pause()
    fun stop() = controller.stop()
    fun seekTo(ms: Int) = controller.seekTo(ms)
    fun position() = controller.position()
    fun duration() = controller.duration()
    override fun onCleared() {
        super.onCleared()
        if (_grabando.value) recorder.stop()
        controller.release()
    }
}