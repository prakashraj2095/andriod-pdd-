package com.icuai.app.data.ai

import java.util.UUID

enum class AISender {
    USER,
    ASSISTANT
}

enum class AIMessageStatus {
    SENDING,
    SENT,
    ERROR
}

/**
 * Data model for an individual message exchanged in the ICUAI AI Assistant chat.
 */
data class AIMessage(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String = "default",
    val sender: AISender,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: AIMessageStatus = AIMessageStatus.SENT,
    val modelName: String? = null,
    val contextType: String? = null
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        FIELD_ID to id,
        FIELD_CONVERSATION_ID to conversationId,
        FIELD_SENDER to sender.name,
        FIELD_CONTENT to content,
        FIELD_TIMESTAMP to timestamp,
        FIELD_STATUS to status.name,
        FIELD_MODEL_NAME to modelName,
        FIELD_CONTEXT_TYPE to contextType
    )

    companion object {
        const val FIELD_ID = "id"
        const val FIELD_CONVERSATION_ID = "conversationId"
        const val FIELD_SENDER = "sender"
        const val FIELD_CONTENT = "content"
        const val FIELD_TIMESTAMP = "timestamp"
        const val FIELD_STATUS = "status"
        const val FIELD_MODEL_NAME = "modelName"
        const val FIELD_CONTEXT_TYPE = "contextType"

        fun fromFirestoreMap(map: Map<String, Any?>): AIMessage? {
            val id = map[FIELD_ID] as? String ?: return null
            val conversationId = map[FIELD_CONVERSATION_ID] as? String ?: "default"
            val senderStr = map[FIELD_SENDER] as? String ?: AISender.USER.name
            val sender = runCatching { AISender.valueOf(senderStr) }.getOrDefault(AISender.USER)
            val content = map[FIELD_CONTENT] as? String ?: ""
            val timestamp = (map[FIELD_TIMESTAMP] as? Number)?.toLong() ?: System.currentTimeMillis()
            val statusStr = map[FIELD_STATUS] as? String ?: AIMessageStatus.SENT.name
            val status = runCatching { AIMessageStatus.valueOf(statusStr) }.getOrDefault(AIMessageStatus.SENT)
            val modelName = map[FIELD_MODEL_NAME] as? String
            val contextType = map[FIELD_CONTEXT_TYPE] as? String

            return AIMessage(
                id = id,
                conversationId = conversationId,
                sender = sender,
                content = content,
                timestamp = timestamp,
                status = status,
                modelName = modelName,
                contextType = contextType
            )
        }
    }
}
