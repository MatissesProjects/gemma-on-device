package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.spatial.ArOverlayManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

import org.json.JSONObject

/**
 * RepairAssistantManager manages the state and logic for TRK-005 (GuidedHand).
 * It coordinates vision, AR, and reasoning for interactive repair tasks.
 */
class RepairAssistantManager(
    private val gemmaManager: GemmaInferenceManager,
    private val arOverlayManager: ArOverlayManager,
    private val ttsManager: TtsManager? = null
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
        try {
            // Find the start and end of the JSON object in case there's surrounding text
            val start = jsonResponse.indexOf("{")
            val end = jsonResponse.lastIndexOf("}")
            if (start == -1 || end == -1) {
                _nextStep.value = jsonResponse
                return
            }
            val jsonStr = jsonResponse.substring(start, end + 1)
            val json = JSONObject(jsonStr)
            
            val status = json.optString("status")
            val hazard = json.optString("hazard")
            val nextStep = json.optString("next_step")
            val anchorX = json.optDouble("anchor_x", -1.0)
            val anchorY = json.optDouble("anchor_y", -1.0)

            _nextStep.value = buildString {
                if (hazard.isNotEmpty() && hazard != "none") {
                    append("⚠️ HAZARD: $hazard\n")
                    ttsManager?.speak("Hazard detected: $hazard")
                }
                append(nextStep)
            }
            
            if (nextStep.isNotEmpty()) {
                ttsManager?.speak(nextStep)
            }

            if (anchorX >= 0 && anchorY >= 0) {
                arOverlayManager.anchorAtScreenPoint(anchorX.toFloat(), anchorY.toFloat())
            }
        } catch (e: Exception) {
            _nextStep.value = "AI Response: $jsonResponse"
        }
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
