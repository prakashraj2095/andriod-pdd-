package com.example.pddandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icuai.app.IcuaiApplication
import com.icuai.app.ui.navigation.AppNavigation
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as IcuaiApplication).appContainer
        val firebaseConfigured = appContainer.firebaseConfig.isConfigured

        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.factory(appContainer.authRepository)
            )

            ICUAITheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    authViewModel = authViewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { isDarkTheme = it },
                    isFirebaseConfigured = firebaseConfigured,
                    aiRepository = appContainer.aiRepository,
                    geminiAIService = appContainer.geminiAIService
                )
            }
        }
    }
}