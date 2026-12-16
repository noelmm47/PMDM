package com.ejemplo.multimediaapp.screens.pizarra

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Trazo(val path: Path, val color: Int, val grosor: Float, val version: Int = 0)

class PizarraViewModel : ViewModel() {

    private val _trazos = MutableStateFlow<List<Trazo>>(emptyList())
    val trazos: StateFlow<List<Trazo>> = _trazos.asStateFlow()

    private val _colorActual = MutableStateFlow(Color.BLACK)
    val colorActual: StateFlow<Int> = _colorActual.asStateFlow()

    private val _animar = MutableStateFlow(false)              // ← para B4.4
    val animar: StateFlow<Boolean> = _animar.asStateFlow()

    private var pathActual: Path? = null
    private var version = 0

    fun cambiarColor(color: Int) { _colorActual.value = color }

    fun iniciarTrazo(x: Float, y: Float) {
        pathActual = Path().apply { moveTo(x, y) }
        version = 0
        _trazos.value = _trazos.value + Trazo(pathActual!!, _colorActual.value, 8f)
    }

    fun continuarTrazo(x: Float, y: Float) {
        val p = pathActual ?: return
        p.lineTo(x, y)
        version++   // el Path es siempre el mismo objeto: sin un dato que cambie, StateFlow no emitiría
        // Reemplaza el último trazo con la versión actualizada
        _trazos.value = _trazos.value.dropLast(1) + Trazo(p, _colorActual.value, 8f, version)
    }

    fun finalizarTrazo() { pathActual = null }

    fun limpiar() { _trazos.value = emptyList() }

    fun toggleAnimar() { _animar.value = !_animar.value }     // ← para B4.4

    fun exportarBitmap(ancho: Int, alto: Int): Bitmap {
        val bmp = Bitmap.createBitmap(ancho.coerceAtLeast(1), alto.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        _trazos.value.forEach { t ->
            val paint = Paint().apply {
                this.color = t.color; strokeWidth = t.grosor
                style = Paint.Style.STROKE; isAntiAlias = true
            }
            canvas.drawPath(t.path, paint)
        }
        return bmp
    }
}