package com.icuai.app.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue

enum class UserRole(val value: String) {
    STUDENT("STUDENT"),
    DOCTOR("DOCTOR"),
    ADMIN("ADMIN");

    companion object {
        fun fromString(raw: String?): UserRole =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class UserStatus(val value: String) {
    ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE"),
    PENDING("PENDING");

    companion object {
        fun fromString(raw: String?): UserStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

/**
 * Shared Firestore profile model for `users/{uid}`.
 * Passwords are never stored in Firestore; Firebase Authentication handles credentials.
 */
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: UserRole = UserRole.STUDENT,
    val status: UserStatus = UserStatus.ACTIVE,
    val createdAtMillis: Long? = null,
    val updatedAtMillis: Long? = null
) {
    companion object {
        const val FIELD_UID = "uid"
        const val FIELD_DISPLAY_NAME = "displayName"
        const val FIELD_EMAIL = "email"
        const val FIELD_ROLE = "role"
        const val FIELD_STATUS = "status"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_UPDATED_AT = "updatedAt"

        /**
         * Builds the initial Firestore map for self-registration.
         * Always enforces role = STUDENT and status = ACTIVE regardless of client UI state.
         */
        fun newStudentRegistrationMap(
            uid: String,
            displayName: String,
            email: String
        ): Map<String, Any> = mapOf(
            FIELD_UID to uid,
            FIELD_DISPLAY_NAME to displayName.trim(),
            FIELD_EMAIL to email.trim(),
            FIELD_ROLE to UserRole.STUDENT.value,
            FIELD_STATUS to UserStatus.ACTIVE.value,
            FIELD_CREATED_AT to FieldValue.serverTimestamp(),
            FIELD_UPDATED_AT to FieldValue.serverTimestamp()
        )

        fun fromDocument(
            snapshot: DocumentSnapshot,
            fallbackEmail: String = "",
            fallbackName: String = ""
        ): Pair<UserProfile, Boolean> {
            val rawUid = snapshot.getString(FIELD_UID).orEmpty().ifBlank { snapshot.id }
            val rawName = snapshot.getString(FIELD_DISPLAY_NAME).orEmpty()
            val rawEmail = snapshot.getString(FIELD_EMAIL).orEmpty()
            val rawRole = snapshot.getString(FIELD_ROLE)
            val rawStatus = snapshot.getString(FIELD_STATUS)
            val createdAt = (snapshot.get(FIELD_CREATED_AT) as? Timestamp)?.toDate()?.time
            val updatedAt = (snapshot.get(FIELD_UPDATED_AT) as? Timestamp)?.toDate()?.time

            val isIncomplete = !snapshot.exists() ||
                rawName.isBlank() ||
                rawEmail.isBlank() ||
                rawRole.isNullOrBlank() ||
                rawStatus.isNullOrBlank()

            val resolvedEmail = rawEmail.ifBlank { fallbackEmail }
            val resolvedName = rawName.ifBlank {
                fallbackName.ifBlank {
                    resolvedEmail.substringBefore("@").ifBlank { "Student User" }
                }
            }

            val profile = UserProfile(
                uid = rawUid,
                displayName = resolvedName,
                email = resolvedEmail,
                role = UserRole.fromString(rawRole),
                status = UserStatus.fromString(rawStatus),
                createdAtMillis = createdAt,
                updatedAtMillis = updatedAt
            )
            return profile to isIncomplete
        }
    }
}
