package com.gemmasight.inference

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import java.io.File

/**
 * GemmaInferenceManager handles the lifecycle and execution of the Gemma 4 E4B model.
 * It uses the MediaPipe GenAI Tasks API for high-performance on-device inference.
 */
open class GemmaInferenceManager(private val context: Context?) {

    private var llmInference: LlmInference? = null
    private val _partialResults = MutableSharedFlow<String>(replay = 0)
    val partialResults: Flow<String> = _partialResults

    /**
     * Initializes the LlmInference engine with a .task file.
     * @param modelPath The absolute path to the Gemma 4 .task bundle.
     */
    open suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        if (!File(modelPath).exists()) {
            throw IllegalArgumentException("Model file not found at $modelPath")
        }

        val options = LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(1024)
            .build()

        llmInference = LlmInference.createFromOptions(context!!, options)
    }

    /**
     * Generates a response based on a text prompt.
     * Note: Current MediaPipe GenAI version is text-to-text. 
     * Multimodal support for Gemma 4 is handled via specialized processing in the future.
     * @param prompt The text instruction for the model.
     * @param image Optional Bitmap frame (currently ignored in this API version).
     */
    open suspend fun generateResponse(prompt: String, image: Bitmap? = null): String = withContext(Dispatchers.Default) {
        val inference = llmInference ?: throw IllegalStateException("Inference engine not initialized")
        
        // MediaPipe Tasks GenAI 0.10.x uses generateResponse(String)
        return@withContext inference.generateResponse(prompt)
    }

    /**
     * Generates a semantic embedding for a text string or an image.
     */
    open suspend fun generateEmbedding(text: String? = null, image: Bitmap? = null): FloatArray = withContext(Dispatchers.Default) {
        // Stubbing embedding generation as MediaPipe GenAI Tasks 
        // currently focuses on LLM inference. Vectorization is typically 
        // a separate task or model (e.g., Task.TEXT_EMBEDDER).
        return@withContext FloatArray(768) { 0f }
    }

    /**
     * Closes the inference engine and releases resources.
     */
    fun close() {
        llmInference?.close()
        llmInference = null
    }

    companion object {
        private const val TAG = "GemmaInferenceManager"
    }
}
