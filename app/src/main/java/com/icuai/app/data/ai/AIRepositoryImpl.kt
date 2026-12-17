package com.icuai.app.data.ai

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.icuai.app.data.models.FirestoreCollections
import com.icuai.app.data.remote.FirebaseConfig
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthSessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repository implementation managing AI Assistant conversations, Gemini API interactions,
 * and optional Firestore user history synchronization.
 */
class AIRepositoryImpl(
    private val geminiAIService: GeminiAIService,
    private val firebaseConfig: FirebaseConfig,
    private val authRepository: AuthRepository
) : AIRepository {

    private val _currentConversation = MutableStateFlow(AIConversation())
    override val currentConversation: StateFlow<AIConversation> = _currentConversation.asStateFlow()

    override val isConfigured: Boolean
        get() = geminiAIService.hasApiKey() || firebaseConfig.isConfigured

    private val currentUserId: String?
        get() = (authRepository.sessionState.value as? AuthSessionState.Authenticated)?.uid

    private val firestore: FirebaseFirestore?
        get() = firebaseConfig.firestoreOrNull()

    override suspend fun sendMessageStream(
        prompt: String,
        contextType: String?
    ): Flow<AIMessage> = flow {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return@flow

        val conv = _currentConversation.value
        val userMsgId = UUID.randomUUID().toString()
        val userMsg = AIMessage(
            id = userMsgId,
            conversationId = conv.id,
            sender = AISender.USER,
            content = trimmed,
            timestamp = System.currentTimeMillis(),
            status = AIMessageStatus.SENT,
            contextType = contextType
        )

        val assistantMsgId = UUID.randomUUID().toString()
        val initialAssistantMsg = AIMessage(
            id = assistantMsgId,
            conversationId = conv.id,
            sender = AISender.ASSISTANT,
            content = "",
            timestamp = System.currentTimeMillis(),
            status = AIMessageStatus.SENDING,
            modelName = geminiAIService.modelName,
            contextType = contextType
        )

        // Add user message & pending assistant message to state
        val updatedMessages = conv.messages.toMutableList().apply {
            add(userMsg)
            add(initialAssistantMsg)
        }
        _currentConversation.value = conv.copy(
            updatedAt = System.currentTimeMillis(),
            messages = updatedMessages
        )

        saveMessageToFirestore(userMsg)

        // Stream Gemini response
        geminiAIService.sendMessageStream(trimmed, conv.messages).collect { chunkText ->
            val streamedMsg = initialAssistantMsg.copy(
                content = chunkText,
                status = AIMessageStatus.SENT
            )

            // Update in-memory state
            val currentList = _currentConversation.value.messages.toMutableList()
            val index = currentList.indexOfFirst { it.id == assistantMsgId }
            if (index != -1) {
                currentList[index] = streamedMsg
                _currentConversation.value = _currentConversation.value.copy(
                    updatedAt = System.currentTimeMillis(),
                    messages = currentList
                )
            }
            emit(streamedMsg)
        }

        // Save final assistant message
        val finalAssistantMsg = _currentConversation.value.messages.firstOrNull { it.id == assistantMsgId }
        if (finalAssistantMsg != null) {
            saveMessageToFirestore(finalAssistantMsg)
            saveConversationHeader(_currentConversation.value)
        }
    }

    override suspend fun sendMessage(
        prompt: String,
        contextType: String?
    ): AIMessage {
        var lastEmitted: AIMessage? = null
        sendMessageStream(prompt, contextType).collect { lastEmitted = it }
        return lastEmitted ?: AIMessage(
            sender = AISender.ASSISTANT,
            content = "No response received.",
            status = AIMessageStatus.ERROR
        )
    }

    override suspend fun retryLastMessage(): Flow<AIMessage> = flow {
        val conv = _currentConversation.value
        val lastUserMessage = conv.messages.lastOrNull { it.sender == AISender.USER }
            ?: return@flow

        // Remove last assistant error message if present
        val cleanedList = conv.messages.filterNot {
            it.sender == AISender.ASSISTANT && it.status == AIMessageStatus.ERROR
        }
        _currentConversation.value = conv.copy(messages = cleanedList)

        sendMessageStream(lastUserMessage.content, lastUserMessage.contextType).collect {
            emit(it)
        }
    }

    override suspend fun startNewConversation(): AIConversation {
        val uid = currentUserId ?: "local_user"
        val newConv = AIConversation(
            id = UUID.randomUUID().toString(),
            userId = uid,
            title = "Clinical Assistant Chat",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            messages = emptyList()
        )
        _currentConversation.value = newConv
        return newConv
    }

    override suspend fun clearCurrentConversation() {
        val convId = _currentConversation.value.id
        _currentConversation.value = _currentConversation.value.copy(messages = emptyList())
        val uid = currentUserId
        val fs = firestore
        if (uid != null && fs != null) {
            runCatching {
                val messagesRef = fs.collection(FirestoreCollections.USERS)
                    .document(uid)
                    .collection("aiConversations")
                    .document(convId)
                    .collection("messages")

                val snapshot = messagesRef.get().await()
                for (doc in snapshot.documents) {
                    doc.reference.delete()
                }
            }
        }
    }

    override suspend fun loadUserConversations(): List<AIConversation> {
        val uid = currentUserId ?: return listOf(_currentConversation.value)
        val fs = firestore ?: return listOf(_currentConversation.value)

        return runCatching {
            val snapshot = fs.collection(FirestoreCollections.USERS)
                .document(uid)
                .collection("aiConversations")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val convMap = doc.data ?: return@mapNotNull null
                AIConversation.fromFirestoreMap(convMap)
            }
        }.getOrDefault(listOf(_currentConversation.value))
    }

    private suspend fun saveMessageToFirestore(message: AIMessage) {
        val uid = currentUserId ?: return
        val fs = firestore ?: return

        runCatching {
            fs.collection(FirestoreCollections.USERS)
                .document(uid)
                .collection("aiConversations")
                .document(message.conversationId)
                .collection("messages")
                .document(message.id)
                .set(message.toFirestoreMap())
                .await()
        }
    }

    private suspend fun saveConversationHeader(conversation: AIConversation) {
        val uid = currentUserId ?: return
        val fs = firestore ?: return

        runCatching {
            fs.collection(FirestoreCollections.USERS)
                .document(uid)
                .collection("aiConversations")
                .document(conversation.id)
                .set(conversation.toFirestoreMap())
                .await()
        }
    }
}
