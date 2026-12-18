package com.ejemplo.multimediaapp.screens.reproductor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.multimediaapp.media.MediaState
import com.ejemplo.multimediaapp.navigation.Screen
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
@Composable
fun ReproductorScreen(
    onNavigate: (String) -> Unit,
    vm: ReproductorViewModel = viewModel()
) {

    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val grabando by vm.grabando.collectAsState()
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> if (concedido) vm.iniciarGrabacion() }
    val completado by vm.completado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (completado) Text("✅ Reproducción completada", color = MaterialTheme.colorScheme.primary)
        Button(onClick = { vm.cargarVideo() }) { Text("Vídeo") }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                if (ok) vm.iniciarGrabacion() else permisoLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }, enabled = !grabando) { Text("🎙 Grabar") }
            Button(onClick = { vm.detenerGrabacion() }, enabled = grabando) { Text("⏹ Parar") }
            Button(onClick = { vm.reproducirGrabacion() }) { Text("▶ Reproducir grabación") }
        }

        Text("Reproductor", style = MaterialTheme.typography.headlineMedium)
        Text("Estado: ${state::class.simpleName}")
        when (val s = state) {
            is MediaState.Error -> Text("⚠️ ${s.message}", color = MaterialTheme.colorScheme.error)
            else -> {}
        }
        val indice by vm.indice.collectAsState()
        Text("Pista: ${ListaReproduccion.pistas[indice].titulo}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.anterior() }) { Text("⏮") }
            Button(onClick = { vm.play() }) { Text("▶") }
            Button(onClick = { vm.pause() }) { Text("⏸") }
            Button(onClick = { vm.siguiente() }) { Text("⏭") }
            Button(onClick = { vm.stop() }) { Text("⏹") }
        }
        // Barra de posición: se refresca cada 500 ms mientras suena
        var pos by remember { mutableIntStateOf(0) }
        var dur by remember { mutableIntStateOf(1) }
        LaunchedEffect(state) {
            if (state is MediaState.Paused || state is MediaState.Playing) {
                dur = vm.duration().coerceAtLeast(1)
            }
            if (state is MediaState.Preparing || state is MediaState.Idle) pos = 0
            while (state is MediaState.Playing) {
                pos = vm.position()
                delay(500)
            }
        }
        Slider(
            value = pos.toFloat(),
            onValueChange = { pos = it.toInt(); vm.seekTo(it.toInt()) },
            valueRange = 0f..dur.toFloat()
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onNavigate(Screen.Pizarra.route) }) { Text("Pizarra") }
            OutlinedButton(onClick = { onNavigate(Screen.Procesamiento.route) }) { Text("Procesamiento") }
        }
    }
}