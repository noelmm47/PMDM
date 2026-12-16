package com.ejemplo.multimediaapp.media

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var archivo: File? = null
    fun start(): File {
        val f = File(context.cacheDir, "grabacion_${System.currentTimeMillis()}.m4a")
        archivo = f
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(f.absolutePath)
            prepare()
            start()
        }
        return f
    }
    fun stop(): File? {
        recorder?.let {
            it.stop()
            it.release()
        }
        recorder = null
        return archivo
    }
}