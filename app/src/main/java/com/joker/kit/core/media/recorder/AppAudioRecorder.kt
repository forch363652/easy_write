package com.joker.kit.core.media.recorder

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AppAudioRecorder {
    private var mediaRecorder: MediaRecorder? = null

    fun start(context: Context, outputFile: File) {
        stop()
        outputFile.parentFile?.mkdirs()
        if (!outputFile.exists()) {
            outputFile.createNewFile()
        }

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }

        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outputFile.absolutePath)
            prepare()
            start()
        }
        mediaRecorder = recorder
    }

    fun stop() {
        mediaRecorder?.runCatching {
            stop()
            release()
        }
        mediaRecorder = null
    }
}
