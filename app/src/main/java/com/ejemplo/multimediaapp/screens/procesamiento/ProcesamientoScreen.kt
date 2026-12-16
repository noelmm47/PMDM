package com.ejemplo.multimediaapp.screens.procesamiento

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.multimediaapp.navigation.Screen
import com.ejemplo.multimediaapp.util.ImageExporter

@Composable
fun ProcesamientoScreen(
    onNavigate: (String) -> Unit,
    vm: ProcesamientoViewModel = viewModel()
) {
    val procesada by vm.procesada.collectAsState()
    val filtro by vm.filtro.collectAsState()
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { stream ->
                BitmapFactory.decodeStream(stream)?.let(vm::cargar)
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Procesamiento", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch("image/*") }) { Text("Elegir") }
            Button(onClick = { vm.aplicar(Filtro.NINGUNO) }) { Text("Original") }
            Button(onClick = { vm.aplicar(Filtro.GRIS) }) { Text("Gris") }
            Button(onClick = { vm.aplicar(Filtro.SEPIA) }) { Text("Sepia") }
            Button(onClick = { vm.aplicar(Filtro.INVERTIDO) }) { Text("Invertir") }
        }

        procesada?.let {
            Image(it.asImageBitmap(), "Procesada", Modifier.fillMaxWidth().weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = procesada != null, onClick = {
                procesada?.let { ImageExporter.guardarEnGaleria(context, it, "filtro_${filtro.name}.png") }
            }) { Text("PNG") }
            Button(enabled = procesada != null, onClick = {
                procesada?.let { ImageExporter.guardarEnGaleria(context, it, "filtro_${filtro.name}.jpg", Bitmap.CompressFormat.JPEG, 90) }
            }) { Text("JPG 90") }
            Button(enabled = procesada != null && Build.VERSION.SDK_INT >= 30, onClick = {
                procesada?.let { ImageExporter.guardarEnGaleria(context, it, "filtro_${filtro.name}.webp", Bitmap.CompressFormat.WEBP_LOSSY, 80) }
            }) { Text("WebP 80") }
            OutlinedButton(onClick = { onNavigate(Screen.Reproductor.route) }) { Text("Volver") }
        }
    }
}