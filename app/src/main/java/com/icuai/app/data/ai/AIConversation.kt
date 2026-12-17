package com.icuai.app.data.ai

import java.util.UUID

/**
 * Data model for an ICUAI AI Assistant conversation session.
 */
data class AIConversation(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "local_user",
    val title: String = "Clinical Assistant Chat",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val messages: List<AIMessage> = emptyList()
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        FIELD_ID to id,
        FIELD_USER_ID to userId,
        FIELD_TITLE to title,
        FIELD_CREATED_AT to createdAt,
        FIELD_UPDATED_AT to updatedAt
    )

    companion object {
        const val FIELD_ID = "id"
        const val FIELD_USER_ID = "userId"
        const val FIELD_TITLE = "title"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_UPDATED_AT = "updatedAt"

        fun fromFirestoreMap(map: Map<String, Any?>, messages: List<AIMessage> = emptyList()): AIConversation? {
            val id = map[FIELD_ID] as? String ?: return null
            val userId = map[FIELD_USER_ID] as? String ?: "local_user"
            val title = map[FIELD_TITLE] as? String ?: "Clinical Assistant Chat"
            val createdAt = (map[FIELD_CREATED_AT] as? Number)?.toLong() ?: System.currentTimeMillis()
            val updatedAt = (map[FIELD_UPDATED_AT] as? Number)?.toLong() ?: System.currentTimeMillis()

            return AIConversation(
                id = id,
                userId = userId,
                title = title,
                createdAt = createdAt,
                updatedAt = updatedAt,
                messages = messages
            )
        }
    }
}
