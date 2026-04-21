package com.gemmasight.inference

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.imageembedder.ImageEmbedder
import com.google.mediapipe.tasks.vision.imageembedder.ImageEmbedder.ImageEmbedderOptions
import java.io.File
import kotlin.math.sqrt

/**
 * ImageEmbedderManager handles lightweight local image vectorization.
 * Used for TRK-004 (Long-term Contextual Memory) and TRK-008 (Social Recall).
 * On Pixel 9, this uses XNNPACK/GPU for fast feature extraction.
 */
class ImageEmbedderManager(private val context: Context) {

    private var imageEmbedder: ImageEmbedder? = null

    /**
     * Initializes the embedder with a local MobileNetV3 model.
     */
    fun initialize() {
        val modelPath = "${context.filesDir.absolutePath}/models/embedder.tflite"
        if (!File(modelPath).exists()) {
            Log.e(TAG, "Embedder model not found at $modelPath")
            return
        }

        try {
            val baseOptionsBuilder = BaseOptions.builder()
                .setModelAssetPath(modelPath)
                .setDelegate(Delegate.CPU)
            
            val optionsBuilder = ImageEmbedderOptions.builder()
                .setBaseOptions(baseOptionsBuilder.build())
                .setRunningMode(RunningMode.IMAGE)
                .setL2Normalize(true)
                .setQuantize(false)

            imageEmbedder = ImageEmbedder.createFromOptions(context, optionsBuilder.build())
            Log.d(TAG, "ImageEmbedder initialized successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ImageEmbedder", e)
        }
    }

    /**
     * Generates a feature vector for a given bitmap.
     * Sub-10ms on Pixel 9.
     */
    @Synchronized
    fun getEmbedding(bitmap: Bitmap): FloatArray? {
        val embedder = imageEmbedder ?: return null
        
        return try {
            val mpImage = BitmapImageBuilder(bitmap).build()
            val result = embedder.embed(mpImage)
            result.embeddingResult().embeddings()[0].floatEmbedding()
        } catch (e: Exception) {
            Log.e(TAG, "Embedding generation failed", e)
            null
        }
    }

    /**
     * Calculates cosine similarity between two embeddings manually.
     * MediaPipe SDK 0.10.x expects specific internal types for its helper.
     */
    fun calculateSimilarity(emb1: FloatArray, emb2: FloatArray): Double {
        if (emb1.size != emb2.size) return 0.0
        var dotProduct = 0.0
        var normA = 0.0
        var normB = 0.0
        for (i in emb1.indices) {
            dotProduct += (emb1[i] * emb2[i]).toDouble()
            normA += (emb1[i] * emb1[i]).toDouble()
            normB += (emb2[i] * emb2[i]).toDouble()
        }
        return dotProduct / (sqrt(normA) * sqrt(normB))
    }

    fun close() {
        imageEmbedder?.close()
    }

    companion object {
        private const val TAG = "ImageEmbedderManager"
    }
}
