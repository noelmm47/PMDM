package com.ejemplo.geodam

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MapUiState(
    val hasLocation: Boolean = false,
    val cameraFollowing: Boolean = true
)

class MapViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    fun onLocationAvailable() = _uiState.update { it.copy(hasLocation = true) }
    fun toggleFollowing() = _uiState.update { it.copy(cameraFollowing = !it.cameraFollowing) }
    fun setFollowing(enabled: Boolean) = _uiState.update { it.copy(cameraFollowing = enabled) }
}