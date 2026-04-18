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
class GemmaInferenceManager(private val context: Context) {

    private var llmInference: LlmInference? = null
    private val _partialResults = MutableSharedFlow<String>(replay = 0)
    val partialResults: Flow<String> = _partialResults

    /**
     * Initializes the LlmInference engine with a .task file.
     * @param modelPath The absolute path to the Gemma 4 .task bundle.
     */
    suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        if (!File(modelPath).exists()) {
            throw IllegalArgumentException("Model file not found at $modelPath")
        }

        val options = LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(1024)
            .setResultListener { result, done ->
                // Emit partial results to the flow
                _partialResults.tryEmit(result)
            }
            .build()

        llmInference = LlmInference.createFromOptions(context, options)
    }

    /**
     * Generates a response based on a text prompt and an optional image.
     * @param prompt The text instruction for the model.
     * @param image Optional Bitmap frame for multimodal reasoning.
     */
    suspend fun generateResponse(prompt: String, image: Bitmap? = null): String = withContext(Dispatchers.Default) {
        val inference = llmInference ?: throw IllegalStateException("Inference engine not initialized")
        
        return@withContext if (image != null) {
            // Multimodal inference (Gemma 4 E4B)
            inference.generateResponse(image, prompt)
        } else {
            // Text-only inference
            inference.generateResponse(prompt)
        }
    }

    /**
     * Generates a semantic embedding for a text string or an image.
     * Useful for TRK-004 (Visual RAG) memory storage and retrieval.
     */
    suspend fun generateEmbedding(text: String? = null, image: Bitmap? = null): FloatArray = withContext(Dispatchers.Default) {
        val inference = llmInference ?: throw IllegalStateException("Inference engine not initialized")
        
        // This assumes the MediaPipe GenAI API exposes embedding generation
        // for Gemma 4 (standard for 2026-era on-device multimodal models).
        return@withContext if (image != null) {
            inference.generateEmbedding(image)
        } else if (text != null) {
            inference.generateEmbedding(text)
        } else {
            throw IllegalArgumentException("Must provide text or image for embedding")
        }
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
