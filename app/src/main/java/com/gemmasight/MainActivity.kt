package com.gemmasight

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.gemmasight.core.CameraManager
import com.gemmasight.databinding.ActivityMainBinding
import com.gemmasight.inference.GemmaInferenceManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gemmaManager: GemmaInferenceManager
    private lateinit var cameraManager: CameraManager

    private var isInferenceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gemmaManager = GemmaInferenceManager(this)

        if (allPermissionsGranted()) {
            startSystem()
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS
            )
        }

        // Listen for partial results from Gemma 4
        lifecycleScope.launch {
            gemmaManager.partialResults.collectLatest { result ->
                binding.inferenceOutput.text = result
            }
        }
    }

    private fun startSystem() {
        // In a real scenario, the model path would be downloaded or located in internal storage
        val modelPath = "/data/local/tmp/gemma4_e4b.task"
        
        lifecycleScope.launch {
            try {
                // gemmaManager.initialize(modelPath) // Commented out until model file is actually provided
                binding.inferenceOutput.text = "Model file not found. Place Gemma 4 .task at $modelPath to begin."
            } catch (e: Exception) {
                Log.e(TAG, "Initialization failed", e)
                binding.inferenceOutput.text = "Error: ${e.message}"
            }
        }

        cameraManager = CameraManager(this, this) { bitmap ->
            runInference(bitmap)
        }
        cameraManager.startCamera()
        spatialManager.startSensing()
        arOverlayManager.initializeSession()
    }

    override fun onResume() {
        super.onResume()
        if (allPermissionsGranted()) {
            arOverlayManager.resume()
        }
    }

    override fun onPause() {
        super.onPause()
        arOverlayManager.pause()
    }

    private fun runInference(bitmap: Bitmap) {
        if (isInferenceRunning) return

        lifecycleScope.launch {
            isInferenceRunning = true
            try {
                val spatialContext = spatialManager.getSpatialPromptContext()
                val prompt = "Current Context: $spatialContext. Describe this scene and identify any hazards for my path."
                // val response = gemmaManager.generateResponse(prompt, bitmap)
                // Log.d(TAG, "Inference Response: $response")
            } catch (e: Exception) {
                Log.e(TAG, "Inference failed", e)
            } finally {
                // Limit inference to ~1 FPS to preserve battery and thermals
                kotlinx.coroutines.delay(1000)
                isInferenceRunning = false
            }
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startSystem()
            } else {
                Toast.makeText(this, "Permissions not granted.", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraManager.stopCamera()
        spatialManager.stopSensing()
        arOverlayManager.close()
        gemmaManager.close()
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
}
rivate const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}
