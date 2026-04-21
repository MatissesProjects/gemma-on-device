package com.gemmasight.core

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import com.gemmasight.inference.GemmaInferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * ContextualSentinelManager handles TRK-007 (Ambient Safety Monitoring).
 * It listens for audio anomalies and triggers visual verification via Gemma 4.
 */
class ContextualSentinelManager(
    private val context: Context,
    private val gemmaManager: GemmaInferenceManager
) {

    private val _safetyAlerts = MutableSharedFlow<String>(replay = 0)
    val safetyAlerts: SharedFlow<String> = _safetyAlerts

    private val _audioAnomalies = MutableSharedFlow<Int>(replay = 0)
    val audioAnomalies: SharedFlow<Int> = _audioAnomalies

    private val _isSafetyVerificationActive = MutableStateFlow<Boolean>(false)
    val isSafetyVerificationActive: StateFlow<Boolean> = _isSafetyVerificationActive

    private var audioRecord: AudioRecord? = null
    private var isMonitoring = false
    private var monitoringJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    // Sensitivity threshold for audio anomaly detection (Increased to reduce false positives)
    private val ANOMALY_THRESHOLD = 15000 

    /**
     * Starts the low-power audio monitoring loop.
     */
    fun startSentinel() {
        if (isMonitoring) return
        
        val bufferSize = AudioRecord.getMinBufferSize(
            44100, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.UNPROCESSED,
                44100,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )

            audioRecord?.startRecording()
            isMonitoring = true
            
            monitoringJob = scope.launch {
                val buffer = ShortArray(bufferSize)
                while (isMonitoring) {
                    val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (read > 0) {
                        checkAudioAnomaly(buffer, read)
                    }
                }
            }
            Log.d(TAG, "Sentinel monitoring started")
        } catch (e: SecurityException) {
            Log.e(TAG, "Microphone permission denied", e)
        }
    }

    private suspend fun checkAudioAnomaly(buffer: ShortArray, size: Int) {
        var maxAmplitude = 0
        for (i in 0 until size) {
            maxAmplitude = maxOf(maxAmplitude, abs(buffer[i].toInt()))
        }

        if (maxAmplitude > ANOMALY_THRESHOLD) {
            Log.d(TAG, "Audio Anomaly Detected: Amplitude $maxAmplitude")
            _audioAnomalies.emit(maxAmplitude)
        }
    }

    /**
     * Performs a visual verification of a detected audio anomaly.
     */
    suspend fun verifyWithVision(frame: Bitmap, acousticContext: String = "Unknown anomaly") {
        if (_isSafetyVerificationActive.value) return
        
        // Only trigger vision if Gemma is ready to avoid errors
        if (!gemmaManager.isReady()) {
            Log.d(TAG, "Sentinel: Model not ready, skipping vision verification")
            return
        }

        _isSafetyVerificationActive.value = true
        val prompt = """
            Acoustic Context: $acousticContext. 
            Analyze this scene specifically for hazards related to this sound. 
            If you see broken glass, fire, spills, or aggressive movement, state it clearly. 
            Otherwise, summarize the scene's safety status. 
            Keep it to one short sentence.
        """.trimIndent()
        
        try {
            val summary = gemmaManager.generateResponse(prompt, frame)
            _safetyAlerts.emit("SAFETY ALERT: $summary")
        } catch (e: Exception) {
            Log.e(TAG, "Sentinel vision verification failed", e)
        } finally {
            _isSafetyVerificationActive.value = false
        }
    }

    /**
     * Stops monitoring and releases resources.
     */
    fun stopSentinel() {
        isMonitoring = false
        monitoringJob?.cancel()
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }

    companion object {
        private const val TAG = "ContextualSentinelManager"
    }
}
