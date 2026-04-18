package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.spatial.ArOverlayManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * RepairAssistantManager manages the state and logic for TRK-005 (GuidedHand).
 * It coordinates vision, AR, and reasoning for interactive repair tasks.
 */
class RepairAssistantManager(
    private val gemmaManager: GemmaInferenceManager,
    private val arOverlayManager: ArOverlayManager
) {

    // Task State
    private val _currentTask = MutableStateFlow<String?>(null)
    val currentTask: StateFlow<String?> = _currentTask

    private val _nextStep = MutableStateFlow<String>("Scan the object to begin repair guidance.")
    val nextStep: StateFlow<String> = _nextStep

    /**
     * Analyzes the current scene and acoustic context to determine the next repair step.
     * @param frame The camera frame.
     * @param audioData Optional metadata from the acoustic diagnostic layer.
     */
    suspend fun analyzeScene(frame: Bitmap, audioData: String? = null) {
        val prompt = buildRepairPrompt(audioData)
        
        val response = gemmaManager.generateResponse(prompt, frame)
        parseInferenceResult(response)
    }

    private fun buildRepairPrompt(audioData: String?): String {
        return """
            You are a Master Repair Assistant. 
            Acoustic Context: ${audioData ?: "Normal background sound"}.
            Task: ${_currentTask.value ?: "Identify the object and its state"}.
            Instructions:
            1. Describe the current state of the repair.
            2. Identify any visible hazards or acoustic anomalies.
            3. Provide the single next physical step.
            4. Specify (X, Y) pixel coordinates for any parts that need AR highlighting.
            Format response as JSON: {"status": "...", "hazard": "...", "next_step": "...", "anchor_x": 0.0, "anchor_y": 0.0}
        """.trimIndent()
    }

    private fun parseInferenceResult(jsonResponse: String) {
        // In a real implementation, use a JSON parser like Gson or Kotlin Serialization
        // For now, we update the state and place an anchor if coordinates exist
        _nextStep.value = "AI Response: $jsonResponse"
        
        // Example: if coordinates were parsed
        // arOverlayManager.anchorAtScreenPoint(x, y)
    }

    /**
     * Sets the current active repair task (e.g., "Change oil," "Fix faucet").
     */
    fun setTask(task: String) {
        _currentTask.value = task
        _nextStep.value = "Starting task: $task. Please point camera at the target."
    }

    companion object {
        private const val TAG = "RepairAssistantManager"
    }
}
