package com.gemmasight

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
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
import com.gemmasight.inference.ObjectDetectorManager
import com.gemmasight.memory.InMemoryVectorStore
import com.gemmasight.memory.MemoryEntity
import com.gemmasight.memory.MemoryManager
import com.gemmasight.memory.MemoryRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import android.content.res.Configuration

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gemmaManager: GemmaInferenceManager
    private lateinit var detectorManager: ObjectDetectorManager
    private lateinit var cameraManager: CameraManager
    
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

    private val visionMutex = Mutex()
    
    @Volatile
    private var isVisionBusy = false
    
    private var lastFullReasoningTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gemmaManager = GemmaInferenceManager(this)
        detectorManager = ObjectDetectorManager(this)
        
        // Initialize Memory & Tracks
        memoryManager = MemoryManager(this)
        memoryManager.initialize()
        
        val vectorStore = memoryManager.vectorStore ?: InMemoryVectorStore()
        memoryRepository = MemoryRepository(gemmaManager, vectorStore)
        
        socialLensManager = SocialLensManager(gemmaManager, vectorStore)
        ttsManager = TtsManager(this)
        repairAssistantManager = RepairAssistantManager(gemmaManager, null, ttsManager)
        sentinelManager = ContextualSentinelManager(this, gemmaManager)
        beaconManager = AcousticBeaconManager(this)
        navigationManager = NavigationManager(beaconManager)
        
        voiceCommandManager = VoiceCommandManager(
            this,
            onReady = { sentinelManager.stopSentinel() },
            onDone = { sentinelManager.startSentinel() }
        )

        if (allPermissionsGranted()) {
            startSystem()
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS
            )
        }

        lifecycleScope.launch {
            gemmaManager.partialResults.collectLatest { result ->
                binding.inferenceOutput.text = result
            }
        }

        lifecycleScope.launch {
            voiceCommandManager.commands.collectLatest { command ->
                handleVoiceCommand(command)
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d(TAG, "Orientation changed: ${newConfig.orientation}")
    }

    private fun handleVoiceCommand(command: String) {
        when {
            command == "NEXT_STEP" -> {
                lifecycleScope.launch {
                    cameraManager.getStableCopy()?.let {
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
            command == "DESCRIBE_FRONT" -> {
                lifecycleScope.launch {
                    cameraManager.getStableCopy()?.let { frame ->
                        binding.inferenceOutput.text = "Gemma 4 is analyzing the scene..."
                        val response = gemmaManager.generateResponse("List every single physical object you see in this frame, even small ones. Be extremely thorough.", frame)
                        ttsManager.speak(response)
                        withContext(Dispatchers.Main) {
                            binding.inferenceOutput.text = response
                        }
                    }
                }
            }
        }
    }

    private fun startSystem() {
        lifecycleScope.launch {
            try {
                gemmaManager.initialize()
                detectorManager.initialize()
                binding.inferenceOutput.text = "GemmaSight Core Active (Multimodal Gemma 4)."
            } catch (e: Exception) {
                Log.e(TAG, "Initialization failed", e)
                binding.inferenceOutput.text = "Inference Error: ${e.message}"
            }
        }

        cameraManager = CameraManager(this, this, binding.viewFinder.surfaceProvider) { imageProxy ->
            if (!isVisionBusy && visionMutex.tryLock()) {
                val bitmap = cameraManager.convertToBitmap(imageProxy)
                if (bitmap != null) {
                    processVisionFrame(bitmap)
                } else {
                    visionMutex.unlock()
                }
            }
            imageProxy.close()
        }
        cameraManager.startCamera()
        sentinelManager.startSentinel()
        voiceCommandManager.startListening()
    }

    private fun processVisionFrame(bitmap: Bitmap) {
        isVisionBusy = true
        
        val stableBitmap = bitmap.copy(bitmap.config ?: Bitmap.Config.ARGB_8888, false)

        lifecycleScope.launch(Dispatchers.Default) {
            try {
                // 1. FAST PATH: Object Detection
                val detectionResult = detectorManager.detect(stableBitmap)
                withContext(Dispatchers.Main) {
                    binding.overlayView.updateResults(detectionResult, stableBitmap.width, stableBitmap.height)
                }

                // 2. REASONING PATH: Every 8 seconds
                val now = System.currentTimeMillis()
                if (now - lastFullReasoningTime > 8000) {
                    lastFullReasoningTime = now
                    
                    val reasoning = gemmaManager.generateResponse("Summarize the scene concisely.", stableBitmap)
                    withContext(Dispatchers.Main) {
                        binding.inferenceOutput.text = reasoning
                    }
                }

                // 3. SOCIAL RECALL
                socialLensManager.recognizeAndRecall(stableBitmap)

            } catch (e: Exception) {
                Log.e(TAG, "Vision processing failed", e)
            } finally {
                kotlinx.coroutines.delay(650)
                isVisionBusy = false
                visionMutex.unlock()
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
        if (::cameraManager.isInitialized) cameraManager.stopCamera()
        if (::gemmaManager.isInitialized) gemmaManager.close()
        if (::detectorManager.isInitialized) detectorManager.close()
        if (::sentinelManager.isInitialized) sentinelManager.stopSentinel()
        if (::memoryManager.isInitialized) memoryManager.close()
        if (::ttsManager.isInitialized) ttsManager.release()
        if (::beaconManager.isInitialized) beaconManager.release()
        if (::voiceCommandManager.isInitialized) voiceCommandManager.destroy()
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }
}
