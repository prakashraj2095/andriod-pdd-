package com.icuai.app.data.repository

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.icuai.app.data.models.FirestoreCollections
import com.icuai.app.data.models.UserProfile
import com.icuai.app.data.models.UserRole
import com.icuai.app.data.models.UserStatus
import com.icuai.app.data.remote.FirebaseConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Firebase Authentication and Cloud Firestore user profile repository.
 */
class AuthRepositoryImpl(
    private val firebaseConfig: FirebaseConfig,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : AuthRepository {

    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Checking)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    override val isFirebaseConfigured: Boolean
        get() = firebaseConfig.isConfigured

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user == null) {
            _sessionState.value = AuthSessionState.Unauthenticated
        } else {
            scope.launch {
                loadAuthenticatedSession(user)
            }
        }
    }

    init {
        val auth = firebaseConfig.authOrNull()
        if (auth == null) {
            _sessionState.value = AuthSessionState.Unauthenticated
        } else {
            auth.addAuthStateListener(authStateListener)
            val currentUser = auth.currentUser
            if (currentUser == null) {
                _sessionState.value = AuthSessionState.Unauthenticated
            } else {
                scope.launch {
                    loadAuthenticatedSession(currentUser)
                }
            }
        }
    }

    override suspend fun login(email: String, password: String): AuthResult<UserProfile?> {
        val auth = firebaseConfig.authOrNull()
            ?: return AuthResult.Error(FIREBASE_MISSING_MESSAGE, "firebase-not-configured")

        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user
                ?: return AuthResult.Error("Authentication succeeded but no user session was returned.")
            val (profile, isIncomplete) = fetchUserProfileSafe(user)
            _sessionState.value = AuthSessionState.Authenticated(
                uid = user.uid,
                email = user.email.orEmpty(),
                profile = profile,
                isProfileIncomplete = isIncomplete
            )
            AuthResult.Success(profile)
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e), (e as? FirebaseAuthException)?.errorCode)
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        val auth = firebaseConfig.authOrNull()
            ?: return AuthResult.Error(FIREBASE_MISSING_MESSAGE, "firebase-not-configured")
        val firestore = firebaseConfig.firestoreOrNull()
            ?: return AuthResult.Error(FIREBASE_MISSING_MESSAGE, "firebase-not-configured")

        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()

        return try {
            val authResult = auth.createUserWithEmailAndPassword(trimmedEmail, password).await()
            val firebaseUser = authResult.user
                ?: return AuthResult.Error("Account creation failed to return a valid user.")

            runCatching {
                val profileUpdate = userProfileChangeRequest {
                    displayName = trimmedName
                }
                firebaseUser.updateProfile(profileUpdate).await()
            }

            val profileData = UserProfile.newStudentRegistrationMap(
                uid = firebaseUser.uid,
                displayName = trimmedName,
                email = trimmedEmail
            )

            val profileCreated = writeProfileDocument(firestore, firebaseUser.uid, profileData)
            val profile = UserProfile(
                uid = firebaseUser.uid,
                displayName = trimmedName,
                email = trimmedEmail,
                role = UserRole.STUDENT,
                status = UserStatus.ACTIVE
            )

            _sessionState.value = AuthSessionState.Authenticated(
                uid = firebaseUser.uid,
                email = trimmedEmail,
                profile = profile,
                isProfileIncomplete = !profileCreated
            )
            AuthResult.Success(profile)
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e), (e as? FirebaseAuthException)?.errorCode)
        }
    }

    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> {
        val auth = firebaseConfig.authOrNull()
            ?: return AuthResult.Error(FIREBASE_MISSING_MESSAGE, "firebase-not-configured")

        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(mapFirebaseError(e), (e as? FirebaseAuthException)?.errorCode)
        }
    }

    override suspend fun refreshUserProfile(): AuthResult<UserProfile?> {
        val user = firebaseConfig.authOrNull()?.currentUser
            ?: return AuthResult.Error("No signed-in user.")

        val (profile, isIncomplete) = fetchUserProfileSafe(user)
        _sessionState.value = AuthSessionState.Authenticated(
            uid = user.uid,
            email = user.email.orEmpty(),
            profile = profile,
            isProfileIncomplete = isIncomplete
        )
        return AuthResult.Success(profile)
    }

    override suspend fun logout() {
        firebaseConfig.authOrNull()?.signOut()
        _sessionState.value = AuthSessionState.Unauthenticated
    }

    private suspend fun loadAuthenticatedSession(user: FirebaseUser) {
        val (profile, isIncomplete) = fetchUserProfileSafe(user)
        _sessionState.value = AuthSessionState.Authenticated(
            uid = user.uid,
            email = user.email.orEmpty(),
            profile = profile,
            isProfileIncomplete = isIncomplete
        )
    }

    private suspend fun fetchUserProfileSafe(user: FirebaseUser): Pair<UserProfile?, Boolean> {
        val firestore = firebaseConfig.firestoreOrNull()
            ?: return fallbackProfile(user) to true

        return try {
            val snapshot = firestore
                .collection(FirestoreCollections.USERS)
                .document(user.uid)
                .get()
                .await()

            UserProfile.fromDocument(
                snapshot = snapshot,
                fallbackEmail = user.email.orEmpty(),
                fallbackName = user.displayName.orEmpty()
            )
        } catch (_: Exception) {
            fallbackProfile(user) to true
        }
    }

    private suspend fun writeProfileDocument(
        firestore: FirebaseFirestore,
        uid: String,
        data: Map<String, Any>
    ): Boolean = try {
        firestore.collection(FirestoreCollections.USERS)
            .document(uid)
            .set(data)
            .await()
        true
    } catch (_: Exception) {
        false
    }

    private fun fallbackProfile(user: FirebaseUser): UserProfile {
        val email = user.email.orEmpty()
        val name = user.displayName.orEmpty()
            .ifBlank { email.substringBefore("@").ifBlank { "Student User" } }
        return UserProfile(
            uid = user.uid,
            displayName = name,
            email = email,
            role = UserRole.STUDENT,
            status = UserStatus.ACTIVE
        )
    }

    private fun mapFirebaseError(error: Exception): String = when (error) {
        is FirebaseAuthWeakPasswordException ->
            "Password is too weak. Use at least 8 characters with uppercase, lowercase, and a number."
        is FirebaseAuthInvalidCredentialsException ->
            "Invalid email address or password. Please check your credentials and try again."
        is FirebaseAuthInvalidUserException ->
            "No active account found for this email address."
        is FirebaseAuthUserCollisionException ->
            "An account with this email address already exists."
        is FirebaseTooManyRequestsException ->
            "Too many attempts. Please wait a moment before trying again."
        is FirebaseNetworkException ->
            "Network connection unavailable. Check your internet connection and retry."
        is FirebaseFirestoreException ->
            "Unable to reach user profile storage (${error.code.name})."
        is FirebaseException ->
            error.localizedMessage ?: "Authentication request failed. Please try again."
        else ->
            error.localizedMessage ?: "An unexpected error occurred."
    }

    companion object {
        private const val FIREBASE_MISSING_MESSAGE =
            "Firebase is not configured yet. Add app/google-services.json from Firebase Console and enable Email/Password sign-in."
    }
}
