package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.IVectorStore
import com.gemmasight.memory.MemoryEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * SocialLensManager handles TRK-008 (Multimodal Social Memory).
 * It identifies faces, recalls past interaction context, and summarizes conversations.
 */
class SocialLensManager(
    private val gemmaManager: GemmaInferenceManager,
    private val vectorStore: IVectorStore
) {

    private val _socialCues = MutableSharedFlow<String>(replay = 0)
    val socialCues: SharedFlow<String> = _socialCues

    private val _activeSocialContext = MutableStateFlow<String?>(null)
    val activeSocialContext: StateFlow<String?> = _activeSocialContext

    /**
     * Recognizes a person in the current frame and recalls their social context.
     * @param frame The camera frame.
     */
    suspend fun recognizeAndRecall(frame: Bitmap) {
        try {
            // In a full implementation, we'd use a Face Detection Task to crop the face
            // For now, we use the whole frame to generate a representative embedding
            val faceEmbedding = gemmaManager.generateEmbedding(image = frame)
            val memories = vectorStore.search(faceEmbedding, limit = 1)
            
            if (memories.isNotEmpty()) {
                val memory = memories[0]
                val context = memory.caption ?: "Unknown context"
                
                // Refine the memory recall using Gemma 4
                val prompt = "Based on this memory: '$context', describe this person to me briefly."
                val refinedSummary = gemmaManager.generateResponse(prompt)
                
                _activeSocialContext.value = refinedSummary
                _socialCues.emit("SOCIAL RECALL: $refinedSummary")
            } else {
                _activeSocialContext.value = null
                _socialCues.emit("SOCIAL CUE: New face detected.")
            }
        } catch (e: Exception) {
            _socialCues.emit("SOCIAL CUE: Recognition failed.")
        }
    }

    /**
     * Summarizes the "gist" of a conversation and stores it in the local memory.
     * @param conversationText The transcribed conversation.
     * @param personImage The original image of the person for future embedding search.
     */
    suspend fun logSocialInteraction(conversationText: String, personImage: Bitmap) {
        val prompt = "Summarize this conversation in one short sentence for my social memory: $conversationText"
        val summary = gemmaManager.generateResponse(prompt)
        val embedding = gemmaManager.generateEmbedding(image = personImage)
        
        val socialMemory = MemoryEntity(
            caption = "Person: $summary",
            embedding = embedding,
            timestamp = System.currentTimeMillis()
        )
        
        vectorStore.store(socialMemory)
    }

    companion object {
        private const val TAG = "SocialLensManager"
    }
}
