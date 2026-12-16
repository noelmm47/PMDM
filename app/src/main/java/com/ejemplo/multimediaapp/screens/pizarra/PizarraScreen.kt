package com.ejemplo.multimediaapp.screens.pizarra

import android.graphics.Paint
import android.graphics.PathMeasure
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.multimediaapp.navigation.Screen
import com.ejemplo.multimediaapp.util.ImageExporter

@Composable
fun PizarraScreen(
    onNavigate: (String) -> Unit,
    vm: PizarraViewModel = viewModel()
) {
    val trazos by vm.trazos.collectAsState()
    val color by vm.colorActual.collectAsState()
    val animar by vm.animar.collectAsState()
    val context = LocalContext.current
    var tamaño by remember { mutableStateOf(0 to 0) }
    var frame by remember { mutableLongStateOf(0L) }

    // Bucle de animación: solo corre cuando "animar" es true
    LaunchedEffect(animar) {
        while (animar) {
            withFrameNanos { frame = it }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pizarra", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(android.graphics.Color.BLACK, android.graphics.Color.RED, android.graphics.Color.BLUE)
                .forEach { c -> Button(onClick = { vm.cambiarColor(c) }) { Text(if (c == color) "●" else "○") } }
            OutlinedButton(onClick = { vm.limpiar() }) { Text("Limpiar") }
            OutlinedButton(onClick = { vm.toggleAnimar() }) { Text(if (animar) "Parar" else "Animar") }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth().weight(1f).padding(8.dp)
                .onSizeChanged { tamaño = it.width to it.height }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { vm.iniciarTrazo(it.x, it.y) },
                        onDrag = { change, _ ->
                            change.consume()
                            vm.continuarTrazo(change.position.x, change.position.y)
                        },
                        onDragEnd = { vm.finalizarTrazo() }
                    )
                }
        ) {
            drawIntoCanvas { canvas ->
                trazos.forEach { t ->
                    val paint = Paint().apply {
                        this.color = t.color; strokeWidth = t.grosor
                        style = Paint.Style.STROKE; isAntiAlias = true
                    }
                    canvas.nativeCanvas.drawPath(t.path, paint)
                }
            }
            // Punto animado sobre el último trazo
            if (animar && trazos.isNotEmpty()) {
                frame // fuerza recomposición al cambiar frame
                val t = (frame % 2_000_000_000L) / 2_000_000_000f
                val pm = PathMeasure(trazos.last().path, false)
                val pos = FloatArray(2)
                pm.getPosTan(t * pm.length, pos, null)
                drawCircle(Color.Magenta, radius = 12f, center = Offset(pos[0], pos[1]))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val bmp = vm.exportarBitmap(tamaño.first, tamaño.second)
                ImageExporter.guardarEnGaleria(context, bmp, "pizarra_${System.currentTimeMillis()}.png")
            }) { Text("Exportar PNG") }
            OutlinedButton(onClick = { onNavigate(Screen.Reproductor.route) }) { Text("Volver") }
        }
    }
}