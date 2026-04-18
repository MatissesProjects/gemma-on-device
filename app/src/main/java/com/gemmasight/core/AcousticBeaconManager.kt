package com.gemmasight.core

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlin.math.PI
import kotlin.math.sin

/**
 * AcousticBeaconManager handles TRK-006 (Spatial Audio Navigation).
 * It converts 3D object coordinates into spatial audio "pings."
 */
class AcousticBeaconManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    
    // Simple oscillator for generating pings (Placeholder for HRTF/Spatial library)
    private var isPlaying = false

    /**
     * Plays a spatial "Ping" for a specific target.
     * @param azimuth The horizontal angle (-180 to 180).
     * @param distance The distance to the object (influences volume/frequency).
     * @param objectType The semantic label (influences tone).
     */
    fun playBeacon(azimuth: Float, distance: Float, objectType: String) {
        val frequency = when(objectType) {
            "Doorway" -> 880.0 // Higher pitch for targets
            "Obstacle" -> 440.0 // Standard pitch
            "Hazard" -> 220.0 // Low, urgent pitch
            else -> 660.0
        }
        
        val volume = (1.0f - (distance / 10.0f)).coerceIn(0.1f, 1.0f)
        
        // In a real implementation, we use HRTF (Head-Related Transfer Function)
        // to pan the audio based on 'azimuth'.
        val pan = (azimuth / 180.0f).coerceIn(-1.0f, 1.0f)
        
        generateTone(frequency, 200, volume, pan)
    }

    /**
     * Generates a simple sine wave tone with panning.
     */
    private fun generateTone(freqHz: Double, durationMs: Int, volume: Float, pan: Float) {
        val sampleRate = 44100
        val numSamples = durationMs * sampleRate / 1000
        val sample = DoubleArray(numSamples)
        val generatedSnd = ShortArray(2 * numSamples)

        for (i in 0 until numSamples) {
            sample[i] = sin(2 * PI * i / (sampleRate / freqHz))
        }

        var idx = 0
        for (dVal in sample) {
            // Scale to maximum amplitude
            val valShort = (dVal * 32767 * volume).toInt().toShort()
            
            // Simple Linear Panning
            val leftVol = (1.0f - pan).coerceIn(0f, 1f)
            val rightVol = (1.0f + pan).coerceIn(0f, 1f)
            
            generatedSnd[idx++] = (valShort * leftVol).toInt().toShort() // Left Channel
            generatedSnd[idx++] = (valShort * rightVol).toInt().toShort() // Right Channel
        }

        val audioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT,
            generatedSnd.size * 2,
            AudioTrack.MODE_STATIC
        )
        
        audioTrack.write(generatedSnd, 0, generatedSnd.size)
        audioTrack.play()
        
        // Clean up after play
        // In production, use a persistent AudioTrack or SoundPool for efficiency
    }

    companion object {
        private const val TAG = "AcousticBeaconManager"
    }
}
