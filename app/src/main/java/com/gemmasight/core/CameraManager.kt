package com.gemmasight.core

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * CameraManager handles the CameraX lifecycle and provides a stream of frames.
 * Optimized for Pixel 9 Pro XL to prevent GC thrashing and freezes.
 */
class CameraManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val surfaceProvider: Preview.SurfaceProvider,
    private val onFrameAvailable: (ImageProxy) -> Unit
) {

    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var imageAnalysis: ImageAnalysis? = null
    
    // Reuse a single bitmap buffer to prevent GC spikes
    private var reusableBitmap: Bitmap? = null

    /**
     * Starts the camera and binds it to the lifecycle.
     */
    fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(surfaceProvider)
            }

            // Image Analysis: Stable resolution for AI
            imageAnalysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(640, 480))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()

            imageAnalysis?.setAnalyzer(cameraExecutor) { imageProxy ->
                onFrameAvailable(imageProxy)
            }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner, cameraSelector, preview, imageAnalysis
                )
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(context))
    }

    /**
     * Converts ImageProxy to a reusable Bitmap.
     * Thread-safe and GC-friendly.
     */
    @Synchronized
    fun convertToBitmap(imageProxy: ImageProxy): Bitmap? {
        return try {
            val plane = imageProxy.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * imageProxy.width
            
            val targetWidth = imageProxy.width + rowPadding / pixelStride
            val targetHeight = imageProxy.height

            // Initialize or reuse the bitmap
            if (reusableBitmap == null || reusableBitmap?.width != targetWidth || reusableBitmap?.height != targetHeight) {
                reusableBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            }
            
            reusableBitmap?.copyPixelsFromBuffer(buffer)
            reusableBitmap
        } catch (e: Exception) {
            Log.e(TAG, "Bitmap conversion failed", e)
            null
        }
    }

    fun stopCamera() {
        cameraExecutor.shutdown()
        reusableBitmap?.recycle()
        reusableBitmap = null
    }

    /**
     * Creates a thread-safe copy of the current reusable bitmap.
     */
    fun getStableCopy(): Bitmap? {
        return synchronized(this) {
            reusableBitmap?.copy(reusableBitmap?.config ?: Bitmap.Config.ARGB_8888, false)
        }
    }

    companion object {
        private const val TAG = "CameraManager"
    }
}
