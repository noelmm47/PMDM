package com.ejemplo.multimediaapp.media

sealed class MediaState {
    data object Idle : MediaState()
    data object Preparing : MediaState()
    data object Playing : MediaState()
    data object Paused : MediaState()
    data object Completed : MediaState()
    data class Error(val message: String) : MediaState()
}