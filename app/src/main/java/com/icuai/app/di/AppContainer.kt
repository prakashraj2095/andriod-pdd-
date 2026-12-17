package com.icuai.app.di

import android.content.Context
import com.example.pddandroid.BuildConfig
import com.icuai.app.data.ai.AIRepository
import com.icuai.app.data.ai.AIRepositoryImpl
import com.icuai.app.data.ai.GeminiAIService
import com.icuai.app.data.remote.FirebaseConfig
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthRepositoryImpl

/**
 * Lightweight manual dependency injection container for ICUAI.
 * Holds shared singletons (Firebase, repositories, and AI services).
 */
class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext

    val firebaseConfig: FirebaseConfig = FirebaseConfig(
        context = applicationContext,
        isDebugBuild = BuildConfig.DEBUG
    ).apply {
        initializeIfConfigured()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(firebaseConfig = firebaseConfig)
    }

    val geminiAIService: GeminiAIService by lazy {
        GeminiAIService(
            context = applicationContext,
            isFirebaseConfigured = firebaseConfig.isConfigured
        )
    }

    val aiRepository: AIRepository by lazy {
        AIRepositoryImpl(
            geminiAIService = geminiAIService,
            firebaseConfig = firebaseConfig,
            authRepository = authRepository
        )
    }
}
