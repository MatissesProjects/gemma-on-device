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
import com.gemmasight.core.AcousticBeaconManager
import com.gemmasight.core.CameraManager
import com.gemmasight.core.ContextualSentinelManager
import com.gemmasight.core.NavigationManager
import com.gemmasight.core.RepairAssistantManager
import com.gemmasight.core.SocialLensManager
import com.gemmasight.core.TtsManager
import com.gemmasight.core.VoiceCommandManager
import com.gemmasight.databinding.ActivityMainBinding
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.InMemoryVectorStore
import com.gemmasight.memory.MemoryManager
import com.gemmasight.memory.MemoryRepository
import com.gemmasight.spatial.ArOverlayManager
import com.gemmasight.spatial.SpatialManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gemmaManager: GemmaInferenceManager
    private lateinit var cameraManager: CameraManager
    private lateinit var spatialManager: SpatialManager
    private lateinit var arOverlayManager: ArOverlayManager
    
    // Track Managers
    private lateinit var memoryManager: MemoryManager
    private lateinit var memoryRepository: MemoryRepository
    private lateinit var socialLensManager: SocialLensManager
    private lateinit var repairAssistantManager: RepairAssistantManager
    private lateinit var sentinelManager: ContextualSentinelManager
    private lateinit var beaconManager: AcousticBeaconManager
    private lateinit var navigationManager: NavigationManager
    private lateinit var ttsManager: TtsManager
    private lateinit var voiceCommandManager: VoiceCommandManager

    private var isInferenceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gemmaManager = GemmaInferenceManager(this)
        spatialManager = SpatialManager(this)
        arOverlayManager = ArOverlayManager(this)
        
        // Initialize Memory & Tracks
        memoryManager = MemoryManager(this)
        memoryManager.initialize()
        
        val vectorStore = memoryManager.vectorStore ?: InMemoryVectorStore()
        memoryRepository = MemoryRepository(gemmaManager, vectorStore)
        
        socialLensManager = SocialLensManager(gemmaManager, vectorStore)
        ttsManager = TtsManager(this)
        repairAssistantManager = RepairAssistantManager(gemmaManager, arOverlayManager, ttsManager)
        sentinelManager = ContextualSentinelManager(this, gemmaManager)
        beaconManager = AcousticBeaconManager(this)
        navigationManager = NavigationManager(beaconManager)
        voiceCommandManager = VoiceCommandManager(this)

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

        // Listen for Social Cues
        lifecycleScope.launch {
            socialLensManager.socialCues.collectLatest { cue ->
                Log.d(TAG, cue)
                // In a real UI, we'd have a dedicated overlay for social cues
            }
        }

        // Listen for Sentinel Alerts
        lifecycleScope.launch {
            sentinelManager.safetyAlerts.collectLatest { alert ->
                binding.inferenceOutput.text = alert
                ttsManager.speak(alert)
            }
        }

        // Listen for Audio Anomalies for Track 5 (Repair) and Track 7 (Sentinel)
        lifecycleScope.launch {
            sentinelManager.audioAnomalies.collectLatest { amplitude ->
                cameraManager.getLatestBitmap()?.let { bitmap ->
                    if (repairAssistantManager.currentTask.value != null) {
                        Log.d(TAG, "Repair Diagnostic: High sound level detected ($amplitude)")
                        repairAssistantManager.analyzeScene(bitmap, "High noise/mechanical sound detected")
                    } else {
                        Log.d(TAG, "Sentinel Verification: High sound level detected ($amplitude)")
                        sentinelManager.verifyWithVision(bitmap, "Loud sound detected")
                    }
                }
            }
        }

        // Listen for Voice Commands
        lifecycleScope.launch {
            voiceCommandManager.commands.collectLatest { command ->
                handleVoiceCommand(command)
            }
        }
    }

    private fun handleVoiceCommand(command: String) {
        when {
            command == "NEXT_STEP" -> {
                lifecycleScope.launch {
                    cameraManager.getLatestBitmap()?.let {
                        repairAssistantManager.analyzeScene(it)
                    }
                }
            }
            command == "REPEAT_STEP" -> {
                repairAssistantManager.repeatLastInstruction()
            }
            command.startsWith("FIND:") -> {
                val target = command.substringAfter("FIND:")
                binding.inferenceOutput.text = "Searching for: $target"
                ttsManager.speak("Searching for $target")
                navigationManager.setTarget(target)
            }
            command.startsWith("REMEMBER:") -> {
                val detail = command.substringAfter("REMEMBER:")
                lifecycleScope.launch {
                    cameraManager.getLatestBitmap()?.let {
                        socialLensManager.logSocialInteraction(detail, it)
                        ttsManager.speak("Social memory updated.")
                    }
                }
            }
        }
    }

    private fun startSystem() {
        // In a real scenario, the model path would be downloaded or located in internal storage
        val modelPath = "/data/local/tmp/gemma4_e4b.task"
        
        lifecycleScope.launch {
            try {
                gemmaManager.initialize(modelPath)
                binding.inferenceOutput.text = "Gemma 4 Initialized. Listening for cues..."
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
        sentinelManager.startSentinel()
        voiceCommandManager.startListening()
    }

    override fun onResume() {
        super.onResume()
        if (allPermissionsGranted()) {
            arOverlayManager.resume()
            sentinelManager.startSentinel()
            voiceCommandManager.startListening()
        }
    }

    override fun onPause() {
        super.onPause()
        arOverlayManager.pause()
        sentinelManager.stopSentinel()
        voiceCommandManager.stopListening()
    }

    private fun runInference(bitmap: Bitmap) {
        if (isInferenceRunning) return

        lifecycleScope.launch {
            isInferenceRunning = true
            try {
                val spatialContext = spatialManager.getSpatialPromptContext()
                val prompt = "Current Context: $spatialContext. Describe this scene and identify any hazards for my path."
                
                // Track 1: General Scene Understanding
                val response = gemmaManager.generateResponse(prompt, bitmap)
                Log.d(TAG, "Inference Response: $response")

                // Track 8: Social Recall (if person detected)
                socialLensManager.recognizeAndRecall(bitmap)

                // Track 5: Repair Guidance (if active)
                if (repairAssistantManager.currentTask.value != null) {
                    repairAssistantManager.analyzeScene(bitmap)
                }

                // Track 6: Navigation (if active)
                if (navigationManager.targetObject.value != null) {
                    navigationManager.processInferenceResult(response)
                }

                // Track 4: Periodic Memory Snapshot
                if (System.currentTimeMillis() % 60000 < 2000) { // roughly every minute
                    memoryRepository.recordMemory("Semantic snapshot at ${System.currentTimeMillis()}", bitmap)
                }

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
        sentinelManager.stopSentinel()
        memoryManager.close()
        ttsManager.release()
        beaconManager.release()
        voiceCommandManager.destroy()
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.RECORD_AUDIO
        )
    }
}
