package com.itmbu.itmleadcell.obj

import android.content.Context
import android.media.MediaRecorder
import android.util.Log
import java.io.File

object CallRecorderManager {
    private var recorder: MediaRecorder? = null
    private var filePath: String? = null

    fun start(context: Context) {
        try {
            val dir = File(context.getExternalFilesDir(null), "CallRecords")
            if (!dir.exists()) dir.mkdirs()

            filePath = "${dir.absolutePath}/call_${System.currentTimeMillis()}.m4a"

            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(filePath)

                prepare()
                start()
            }

            Log.e("RECORDER", "Started: $filePath")

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop(): String? {
        return try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            Log.e("RECORDER", "Stopped")
            filePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}