package com.gemmasight.inference

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector.ObjectDetectorOptions
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetectorResult
import java.io.File

/**
 * ObjectDetectorManager handles real-time object detection and bounding boxes.
 * Upgraded to EfficientDet-Lite2 for high-precision detection on Pixel 9.
 */
class ObjectDetectorManager(private val context: Context) {

    private var objectDetector: ObjectDetector? = null

    /**
     * Initializes the detector with a high-accuracy EfficientDet-Lite2 model.
     */
    fun initialize() {
        val modelPath = "${context.filesDir.absolutePath}/models/detector.tflite"
        if (!File(modelPath).exists()) {
            Log.e(TAG, "Detector model not found at $modelPath")
            return
        }

        try {
            val baseOptionsBuilder = BaseOptions.builder()
                .setModelAssetPath(modelPath)
                .setDelegate(Delegate.GPU) // Leverage Tensor G4 GPU
            
            val optionsBuilder = ObjectDetectorOptions.builder()
                .setBaseOptions(baseOptionsBuilder.build())
                .setScoreThreshold(0.25f) // Lowered to catch more subtle objects
                .setMaxResults(20) // Increased to see the full breadth of the scene
                .setRunningMode(RunningMode.IMAGE)

            objectDetector = ObjectDetector.createFromOptions(context, optionsBuilder.build())
            Log.d(TAG, "ObjectDetector (EfficientDet-Lite2) initialized with expanded limits.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ObjectDetector", e)
            // Fallback to CPU if GPU fails
            try {
                val baseOptionsBuilder = BaseOptions.builder()
                    .setModelAssetPath(modelPath)
                    .setDelegate(Delegate.CPU)
                val optionsBuilder = ObjectDetectorOptions.builder()
                    .setBaseOptions(baseOptionsBuilder.build())
                    .setScoreThreshold(0.25f)
                    .setMaxResults(20)
                    .setRunningMode(RunningMode.IMAGE)
                objectDetector = ObjectDetector.createFromOptions(context, optionsBuilder.build())
            } catch (e2: Exception) {
                Log.e(TAG, "ObjectDetector fallback failed", e2)
            }
        }
    }

    /**
     * Detects objects in a Bitmap.
     */
    fun detect(bitmap: Bitmap): ObjectDetectorResult? {
        val detector = objectDetector ?: return null
        
        return try {
            val mpImage = BitmapImageBuilder(bitmap).build()
            val result = detector.detect(mpImage)
            
            // Log detections for debugging
            result.detections().forEach { detection ->
                val label = detection.categories().firstOrNull()?.categoryName() ?: "Unknown"
                val score = detection.categories().firstOrNull()?.score() ?: 0f
                Log.d(TAG, "Detected: $label ($score)")
            }
            
            result
        } catch (e: Exception) {
            Log.e(TAG, "Detection failed", e)
            null
        }
    }

    fun close() {
        objectDetector?.close()
    }

    companion object {
        private const val TAG = "ObjectDetectorManager"
    }
}
