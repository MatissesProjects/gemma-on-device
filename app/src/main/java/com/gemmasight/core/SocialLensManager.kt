package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.IVectorStore
import com.gemmasight.memory.MemoryEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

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

    /**
     * Recognizes a person in the current frame and recalls their social context.
     * @param frame The camera frame.
     */
    suspend fun recognizeAndRecall(frame: Bitmap) {
        val prompt = "Identify the person in this scene. If known, provide their name and a summary of our last conversation from our local context."
        
        try {
            // First, we generate an embedding for the face to search our local memory
            val faceEmbedding = gemmaManager.generateEmbedding(image = frame)
            val memories = vectorStore.search(faceEmbedding, limit = 1)
            
            if (memories.isNotEmpty()) {
                val context = memories[0].caption ?: "Unknown context"
                _socialCues.emit("SOCIAL CUE: Found match. Context: $context")
            } else {
                _socialCues.emit("SOCIAL CUE: New person detected.")
            }
        } catch (e: Exception) {
            _socialCues.emit("SOCIAL CUE: Error recognizing person.")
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
