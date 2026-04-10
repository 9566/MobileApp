package com.smile.beggary.utils

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * 🎙️ Secure Consent Recording Utility
 * Captures high-trust verbal consent per BRD legal requirements.
 * Optimized for hardware-level compatibility across all Android devices.
 */
class AudioHelper(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null

    private var currentAudioFile: File? = null

    fun startRecording(): String? {
        return try {
            val audioFile = createAudioFile(context)
            currentAudioFile = audioFile // Store the file reference
            if (audioFile.exists()) audioFile.delete() // Ensure a fresh file

            // 🛡️ Reliable Hardware Initialization
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile.absolutePath)
                setMaxDuration(30000) // BRD MFR-07: Max 30 seconds
                prepare()
                start()
            }
            Log.d("AudioHelper", "Recording started successfully at: ${audioFile.absolutePath}")
            audioFile.absolutePath
        } catch (e: Exception) {
            Log.e("AudioHelper", "CRITICAL Hardware Failure: Recording failed to start", e)
            mediaRecorder?.reset()
            mediaRecorder?.release()
            mediaRecorder = null
            currentAudioFile = null
            null
        }
    }

    fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
            Log.d("AudioHelper", "Recording stopped and released.")
        } catch (e: Exception) {
            Log.e("AudioHelper", "Failed to stop recording cleanly", e)
        } finally {
            mediaRecorder = null
        }
    }

    private fun createAudioFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        // Preferring cache for secure temporary storage per MoSJE policy
        val storageDir = context.cacheDir
        return File.createTempFile("CONSENT_${timeStamp}_", ".m4a", storageDir)
    }
}
