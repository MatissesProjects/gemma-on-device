package com.gemmasight.inference

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext

/**
 * GemmaInferenceManager handles the lifecycle and execution of Gemini Nano v2 (Gemma 4).
 * Optimized for Pixel 9 Pro XL using the stable ML Kit GenAI Prompt API (1.0.0-beta2).
 */
open class GemmaInferenceManager(private val context: Context?) {

    private var generativeModel: GenerativeModel? = null
    private var modelReady = false
    private val _partialResults = MutableSharedFlow<String>(replay = 0)
    val partialResults: Flow<String> = _partialResults
    
    // Local Image Embedder for fast vectorization and KNN
    private var embedderManager: ImageEmbedderManager? = null

    /**
     * Checks if the inference engine is initialized and the model is ready.
     */
    fun isReady(): Boolean = modelReady && generativeModel != null

    /**
     * Initializes the GenerativeModel via ML Kit GenAI.
     * Checks model status and triggers download if necessary.
     */
    open suspend fun initialize(modelPath: String? = null) = withContext(Dispatchers.IO) {
        Log.d(TAG, "Initializing Gemini Nano v2 via ML Kit GenAI (1.0.0-beta2)...")
        
        // Initialize the local embedder (MobileNetV3)
        context?.let {
            embedderManager = ImageEmbedderManager(it)
            embedderManager?.initialize()
        }
        
        try {
            // In 2026, ML Kit GenAI interfaces directly with AICore
            generativeModel = Generation.getClient()
            
            val status = generativeModel?.checkStatus()
            Log.d(TAG, "Model Status: $status")
            
            when (status) {
                FeatureStatus.AVAILABLE -> {
                    modelReady = true
                    Log.d(TAG, "Gemini Nano v2 is READY.")
                }
                FeatureStatus.DOWNLOADABLE -> {
                    Log.d(TAG, "Model needs download. Starting...")
                    generativeModel?.download()?.collect { downloadStatus ->
                        when (downloadStatus) {
                            is DownloadStatus.DownloadStarted -> Log.d(TAG, "Download started")
                            is DownloadStatus.DownloadProgress -> {
                                Log.d(TAG, "Downloaded: ${downloadStatus.totalBytesDownloaded} bytes")
                            }
                            DownloadStatus.DownloadCompleted -> {
                                Log.d(TAG, "Download complete!")
                                modelReady = true
                            }
                            is DownloadStatus.DownloadFailed -> {
                                Log.e(TAG, "Download failed", downloadStatus.e)
                            }
                        }
                    }
                }
                FeatureStatus.DOWNLOADING -> {
                    Log.d(TAG, "Model is currently downloading...")
                    modelReady = false
                }
                else -> {
                    Log.w(TAG, "Model status: $status. Gemini Nano may not be supported or AICore is disabled.")
                    modelReady = false
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ML Kit GenerativeModel", e)
            throw e
        }
    }

    /**
     * Generates a multimodal response based on text and an optional image.
     * Leverages the Pixel 9 Tensor G4 TPU.
     */
    open suspend fun generateResponse(prompt: String, image: Bitmap? = null): String = withContext(Dispatchers.Default) {
        val model = generativeModel ?: throw IllegalStateException("Inference engine not initialized")
        if (!modelReady) return@withContext "Gemini Nano is preparing... (Check AICore settings)"
        
        return@withContext try {
            val textPart = TextPart(prompt)
            val request = if (image != null) {
                // MULTIMODAL PATH
                val imagePart = ImagePart(image)
                GenerateContentRequest.Builder(imagePart, textPart).build()
            } else {
                // TEXT ONLY PATH
                GenerateContentRequest.Builder(textPart).build()
            }

            val response = model.generateContent(request)
            response.candidates.firstOrNull()?.text ?: "No response generated"
        } catch (e: Exception) {
            Log.e(TAG, "Inference execution failed", e)
            "Error: ${e.message}"
        }
    }

    /**
     * Generates a semantic embedding for an image.
     */
    open suspend fun generateEmbedding(text: String? = null, image: Bitmap? = null): FloatArray = withContext(Dispatchers.Default) {
        if (image != null) {
            return@withContext embedderManager?.getEmbedding(image) ?: FloatArray(128) { 0f }
        }
        return@withContext FloatArray(128) { 0f }
    }

    /**
     * Closes the inference engine and releases resources.
     */
    fun close() {
        Log.d(TAG, "Closing ML Kit Inference engine...")
        generativeModel = null
        embedderManager?.close()
        modelReady = false
    }

    companion object {
        private const val TAG = "GemmaInferenceManager"
    }
}
