package com.gemmasight.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import java.util.Locale

/**
 * VoiceCommandManager handles TRK-005/006 hands-free interactions.
 * It listens for specific keywords to trigger repair steps or navigation.
 */
class VoiceCommandManager(private val context: Context) : RecognitionListener {

    private val speechRecognizer: SpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
    private val recognizerIntent: Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }

    private val _commands = MutableSharedFlow<String>(replay = 0)
    val commands: SharedFlow<String> = _commands

    private var isListening = false

    init {
        speechRecognizer.setRecognitionListener(this)
    }

    fun startListening() {
        if (!isListening) {
            speechRecognizer.startListening(recognizerIntent)
            isListening = true
        }
    }

    fun stopListening() {
        speechRecognizer.stopListening()
        isListening = false
    }

    override fun onReadyForSpeech(params: Bundle?) {
        Log.d(TAG, "Ready for speech")
    }

    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    
    override fun onEndOfSpeech() {
        isListening = false
    }

    override fun onError(error: Int) {
        val message = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            else -> "Speech recognition error: $error"
        }
        Log.e(TAG, message)
        isListening = false
        // Restart listening if it's a persistent mode
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        matches?.firstOrNull()?.let { text ->
            Log.d(TAG, "Recognized: $text")
            processCommand(text)
        }
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        matches?.firstOrNull()?.let { _ ->
            // Could be used for low-latency triggers
        }
    }

    override fun onEvent(eventType: Int, params: Bundle?) {}

    private fun processCommand(text: String) {
        val command = text.lowercase()
        // Simple keyword matching for the prototype
        when {
            command.contains("next step") || command.contains("next") -> {
                _commands.tryEmit("NEXT_STEP")
            }
            command.contains("repeat") -> {
                _commands.tryEmit("REPEAT_STEP")
            }
            command.contains("find") -> {
                val target = command.substringAfter("find").trim()
                if (target.isNotEmpty()) {
                    _commands.tryEmit("FIND:$target")
                }
            }
        }
        // Automatically restart listening for continuous interaction
        startListening()
    }

    fun destroy() {
        speechRecognizer.destroy()
    }

    companion object {
        private const val TAG = "VoiceCommandManager"
    }
}
