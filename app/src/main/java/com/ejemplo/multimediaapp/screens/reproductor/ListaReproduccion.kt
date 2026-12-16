package com.ejemplo.multimediaapp.screens.reproductor

import com.ejemplo.multimediaapp.media.MediaSource
import com.ejemplo.multimediaapp.media.MediaSource.Raw

data class Pista(val titulo: String, val fuente: MediaSource)
object ListaReproduccion {
    val pistas = listOf(
        Pista("Local", Raw(com.ejemplo.multimediaapp.R.raw.media)),
        //Requiere un archivo mp3 llamado media
        Pista("Asset", MediaSource.Asset("otro.mp3")),
        Pista("Remoto", MediaSource.Url("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"))
    )
}