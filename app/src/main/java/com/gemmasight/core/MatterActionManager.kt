package com.gemmasight.core

import android.content.Context
import android.util.Log
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.spatial.ArOverlayManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * MatterActionManager handles TRK-009 (Vision-to-Action / VLA Smart Bridge).
 * it uses Gemma 4 to translate visual intent into physical Matter/IoT commands.
 */
class MatterActionManager(
    private val context: Context,
    private val gemmaManager: GemmaInferenceManager,
    private val arOverlayManager: ArOverlayManager
) {

    private val _actionStatus = MutableStateFlow<String>("Ready for Vision-to-Action commands.")
    val actionStatus: StateFlow<String> = _actionStatus

    /**
     * Executes a physical action based on what the user is looking at.
     * @param targetImage The camera frame containing the smart device.
     * @param voiceCommand The user's verbal intent (e.g., "Turn this off").
     */
    suspend fun executeAction(targetImage: android.graphics.Bitmap, voiceCommand: String) {
        val prompt = """
            You are a Vision-to-Action (VLA) controller.
            User Intent: $voiceCommand
            Context: Look at the image and identify the smart device. 
            Instruction: Determine the correct Matter command (e.g., CLUSTER_TOGGLE, SET_LEVEL).
            Format response as JSON: {"device_type": "...", "command": "...", "value": 0}
        """.trimIndent()

        try {
            val vlaResponse = gemmaManager.generateResponse(prompt, targetImage)
            processVlaResponse(vlaResponse)
        } catch (e: Exception) {
            Log.e(TAG, "VLA execution failed", e)
            _actionStatus.emit("Error: Could not determine action.")
        }
    }

    private fun processVlaResponse(json: String) {
        // In production, this would use the Matter SDK (e.g., CHIP-tool/SDK)
        // to send the actual BLE/IP command to the identified device.
        _actionStatus.value = "EXECUTING: $json"
        
        // Example: if it's a light, show an AR "Success" checkmark on the device
        // arOverlayManager.anchorAtScreenPoint(...) 
    }

    companion object {
        private const val TAG = "MatterActionManager"
    }
}
