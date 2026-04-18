package com.gemmasight.core

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import com.gemmasight.R

/**
 * AcousticBeaconManager handles TRK-006 (Spatial Audio Navigation).
 * It converts 3D object coordinates into spatial audio "pings" using SoundPool for low latency.
 */
open class AcousticBeaconManager(private val context: Context?) {

    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()
    private var isInitialized = false

    init {
        context?.let {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build()

            // In a real app, these would be raw resources
            // soundMap["target"] = soundPool?.load(it, R.raw.beacon_ping, 1) ?: 0
            // soundMap["obstacle"] = soundPool?.load(it, R.raw.obstacle_hum, 1) ?: 0
            
            isInitialized = true
        }
    }

    /**
     * Plays a spatial "Ping" for a specific target.
     * @param azimuth The horizontal angle (-180 to 180).
     * @param distance The distance to the object (influences volume).
     * @param objectType The semantic label (influences tone).
     */
    fun playBeacon(azimuth: Float, distance: Float, objectType: String) {
        if (!isInitialized || soundPool == null) return

        val volume = (1.0f - (distance / 10.0f)).coerceIn(0.1f, 1.0f)
        
        // Simple Linear Panning: left is -1.0, right is 1.0
        val pan = (azimuth / 180.0f).coerceIn(-1.0f, 1.0f)
        val leftVolume = (volume * (1.0f - pan)).coerceIn(0.0f, 1.0f)
        val rightVolume = (volume * (1.0f + pan)).coerceIn(0.0f, 1.0f)

        val soundId = soundMap[objectType] ?: soundMap["target"] ?: 0
        if (soundId != 0) {
            soundPool?.play(soundId, leftVolume, rightVolume, 1, 0, 1.0f)
        } else {
            // Fallback to log if sound not loaded (since we don't have real raw files yet)
            Log.d(TAG, "Playing beacon: $objectType at azimuth $azimuth, vol $volume")
        }
    }

    /**
     * Releases resources.
     */
    fun release() {
        soundPool?.release()
        soundPool = null
        isInitialized = false
    }

    companion object {
        private const val TAG = "AcousticBeaconManager"
    }
}
