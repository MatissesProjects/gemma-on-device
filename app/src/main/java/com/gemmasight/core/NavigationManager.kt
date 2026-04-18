package com.gemmasight.core

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

/**
 * NavigationManager handles TRK-006 (AcousticBeacon).
 * It coordinates finding a target object and triggering spatial audio pings.
 */
class NavigationManager(
    private val beaconManager: AcousticBeaconManager
) {

    private val _targetObject = MutableStateFlow<String?>(null)
    val targetObject: StateFlow<String?> = _targetObject

    private val _isTargetFound = MutableStateFlow<Boolean>(false)
    val isTargetFound: StateFlow<Boolean> = _isTargetFound

    /**
     * Sets the navigation target (e.g., "Exit", "Chair").
     */
    fun setTarget(target: String) {
        _targetObject.value = target
        _isTargetFound.value = false
        Log.d(TAG, "Navigation target set to: $target")
    }

    /**
     * Processes the inference result to update navigation state and trigger pings.
     * Expected JSON format from Gemma 4: {"objects": [{"label": "...", "azimuth": 0.0, "distance": 0.0}, ...]}
     */
    fun processInferenceResult(jsonResponse: String) {
        val target = _targetObject.value ?: return

        try {
            val start = jsonResponse.indexOf("{")
            val end = jsonResponse.lastIndexOf("}")
            if (start == -1 || end == -1) return
            
            val jsonStr = jsonResponse.substring(start, end + 1)
            val json = JSONObject(jsonStr)
            val objects = json.optJSONArray("objects") ?: return

            var foundInCurrentFrame = false
            for (i in 0 until objects.length()) {
                val obj = objects.getJSONObject(i)
                val label = obj.optString("label")
                
                if (label.contains(target, ignoreCase = true)) {
                    val azimuth = obj.optDouble("azimuth", 0.0).toFloat()
                    val distance = obj.optDouble("distance", 0.0).toFloat()
                    
                    beaconManager.playBeacon(azimuth, distance, "target")
                    foundInCurrentFrame = true
                    break
                }
            }
            
            _isTargetFound.value = foundInCurrentFrame
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse navigation data", e)
        }
    }

    /**
     * Clears the current navigation target.
     */
    fun clearTarget() {
        _targetObject.value = null
        _isTargetFound.value = false
    }

    companion object {
        private const val TAG = "NavigationManager"
    }
}
