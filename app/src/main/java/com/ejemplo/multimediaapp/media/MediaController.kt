package com.ejemplo.multimediaapp.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
sealed class MediaSource {
    data class Raw(val resId: Int) : MediaSource()
    data class Asset(val name: String) : MediaSource()
    data class Url(val url: String) : MediaSource()
    data class Archivo(val ruta: String) : MediaSource()
}
class MediaController(private val context: Context) {
    private val _completado = MutableStateFlow(false)
    val completado: StateFlow<Boolean> = _completado.asStateFlow()
    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow<MediaState>(MediaState.Idle)
    val state: StateFlow<MediaState> = _state.asStateFlow()
    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun load(source: MediaSource) {
        if (source is MediaSource.Url && !hasInternet()) {   // ← NUEVO
            _state.value = MediaState.Error("Sin conexión a Internet")
            return
        }
        release()
        _completado.value = false
        _state.value = MediaState.Preparing
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setOnPreparedListener { _state.value = MediaState.Paused }
            setOnCompletionListener {
                    _state.value = MediaState.Completed
                    _completado.value = true
            }
            setOnErrorListener { _, what, extra ->
                _state.value = MediaState.Error("MediaPlayer what=$what extra=$extra")
                false   // false para ver la traza completa en Logcat
            }
            try {
                when (source) {
                    is MediaSource.Raw -> {
                        val uri = Uri.parse("android.resource://${context.packageName}/${source.resId}")
                        setDataSource(context, uri)
                    }
                    is MediaSource.Asset -> {
                        val afd = context.assets.openFd(source.name)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        // NO cerrar afd aquí
                    }
                    is MediaSource.Url -> setDataSource(source.url)
                    is MediaSource.Archivo -> setDataSource(
                        context,
                        Uri.fromFile(File(source.ruta))
                    )
                }
                prepareAsync()
            } catch (e: IOException) {
                _state.value = MediaState.Error("IOException: ${e.message}")
            } catch (e: IllegalStateException) {
                _state.value = MediaState.Error("IllegalState: ${e.message}")
            }
        }
    }
    fun play() {
        mediaPlayer?.let {
            if (_state.value is MediaState.Paused || _state.value is MediaState.Completed) {
                _completado.value = false
                it.start()
                _state.value = MediaState.Playing
                audioManager.requestAudioFocus(
                    null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN
                )
            }
        }
    }
    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _state.value = MediaState.Paused
                audioManager.abandonAudioFocus(null)
            }
        }
    }
    fun stop() {
        mediaPlayer?.let {
            val s = _state.value
            if (s is MediaState.Playing || s is MediaState.Paused || s is MediaState.Completed) {
                it.stop()                                // queda en estado Stopped...
                audioManager.abandonAudioFocus(null)
                _state.value = MediaState.Preparing
                it.prepareAsync()                        // ...y se vuelve a preparar para poder dar a ▶
            }
        }
    }
    fun seekTo(ms: Int) { mediaPlayer?.seekTo(ms) }
    fun position(): Int = mediaPlayer?.currentPosition ?: 0
    fun duration(): Int = mediaPlayer?.duration ?: 0
    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        audioManager.abandonAudioFocus(null)
        _state.value = MediaState.Idle
    }
    private fun hasInternet(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}