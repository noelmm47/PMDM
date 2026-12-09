package com.ejemplo.geodam

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState

@Composable
fun MapScreen() {
    val viewModel: MapViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locationState = rememberLocationState(provider = rememberDefaultLocationProvider())
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Se relanza cada vez que cambia el estado del permiso
    LaunchedEffect(locationState.permission) {
        when (val perm = locationState.permission) {
            is LocationPermission.Granted -> showSettingsDialog = false
            is LocationPermission.NotGranted ->
                if (perm.canRequest == false) showSettingsDialog = true
                else locationState.requestPermission()
            else -> {
                // Estado Unknown / NotDetermined: aún no se ha determinado.
                // No forzamos el diálogo de ajustes; se puede intentar solicitar.
                locationState.requestPermission()
            }
        }
    }

    LaunchedEffect(locationState.lastLocation) {
        if (locationState.lastLocation != null) viewModel.onLocationAvailable()
    }

    // Recuperación: permiso denegado de forma permanente
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Ubicación necesaria") },
            text = { Text("Activa el permiso de ubicación en Ajustes para ver tu posición en el mapa.") },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    context.startActivity(Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    ))
                }) { Text("Abrir Ajustes") }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Cancelar") }
            }
        )
    }

    val mapState = rememberMapState()
    MaplibreMap(state = mapState, modifier = Modifier.fillMaxSize())
}