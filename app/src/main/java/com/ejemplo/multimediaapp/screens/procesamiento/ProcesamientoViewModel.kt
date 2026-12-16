package com.ejemplo.multimediaapp.screens.procesamiento

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Filtro { NINGUNO, GRIS, SEPIA, INVERTIDO }

class ProcesamientoViewModel : ViewModel() {

    private val _original = MutableStateFlow<Bitmap?>(null)
    val original: StateFlow<Bitmap?> = _original.asStateFlow()

    private val _procesada = MutableStateFlow<Bitmap?>(null)
    val procesada: StateFlow<Bitmap?> = _procesada.asStateFlow()

    private val _filtro = MutableStateFlow(Filtro.NINGUNO)
    val filtro: StateFlow<Filtro> = _filtro.asStateFlow()

    fun cargar(bitmap: Bitmap) { _original.value = bitmap; aplicar(_filtro.value) }

    fun aplicar(filtro: Filtro) {
        _filtro.value = filtro
        val src = _original.value ?: return
        val matriz = when (filtro) {
            Filtro.NINGUNO -> null
            Filtro.GRIS -> ColorMatrix().apply { setSaturation(0f) }
            Filtro.SEPIA -> ColorMatrix(floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            Filtro.INVERTIDO -> ColorMatrix(floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            ))
        }
        val salida = Bitmap.createBitmap(src.width, src.height, src.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(salida)
        val paint = Paint().apply { matriz?.let { colorFilter = ColorMatrixColorFilter(it) } }
        canvas.drawBitmap(src, 0f, 0f, paint)
        _procesada.value = salida
    }
}