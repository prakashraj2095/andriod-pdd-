package com.icuai.app.data.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface defining operations for managing ICUAI AI Assistant conversations
 * and integrating with Gemini AI services and Firestore user history.
 */
interface AIRepository {
    val currentConversation: StateFlow<AIConversation>
    val isConfigured: Boolean

    suspend fun sendMessageStream(prompt: String, contextType: String? = null): Flow<AIMessage>
    suspend fun sendMessage(prompt: String, contextType: String? = null): AIMessage
    suspend fun retryLastMessage(): Flow<AIMessage>
    suspend fun startNewConversation(): AIConversation
    suspend fun clearCurrentConversation()
    suspend fun loadUserConversations(): List<AIConversation>
}
