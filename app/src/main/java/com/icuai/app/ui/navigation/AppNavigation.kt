package com.icuai.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.icuai.app.data.ai.AIRepository
import com.icuai.app.data.ai.GeminiAIService
import com.icuai.app.data.models.DrugPreview
import com.icuai.app.data.models.SyntheticPatient
import com.icuai.app.data.repository.AuthSessionState
import com.icuai.app.ui.components.ICUAIBottomNavigation
import com.icuai.app.ui.screens.AIAssistantScreen
import com.icuai.app.ui.screens.AddPatientScreen
import com.icuai.app.ui.screens.DashboardScreen
import com.icuai.app.ui.screens.DoseCalculatorScreen
import com.icuai.app.ui.screens.DrugDatabaseScreen
import com.icuai.app.ui.screens.DrugDetailsScreen
import com.icuai.app.ui.screens.DrugInteractionScreen
import com.icuai.app.ui.screens.HistoryScreen
import com.icuai.app.ui.screens.PatientDetailsScreen
import com.icuai.app.ui.screens.PatientsScreen
import com.icuai.app.ui.screens.ProfileScreen
import com.icuai.app.ui.screens.SettingsScreen
import com.icuai.app.ui.screens.SplashScreen
import com.icuai.app.ui.viewmodel.AIAssistantUiState
import com.icuai.app.ui.viewmodel.AIAssistantViewModel
import com.icuai.app.ui.viewmodel.AuthViewModel
import com.icuai.app.ui.viewmodel.PatientViewModel

private val AUTH_ROUTES = setOf(
    Screen.Login.route,
    Screen.Register.route,
    Screen.ForgotPassword.route
)

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    isFirebaseConfigured: Boolean,
    modifier: Modifier = Modifier,
    aiRepository: AIRepository? = null,
    geminiAIService: GeminiAIService? = null,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route,
    splashDurationMs: Long = 2600L,
    patientViewModel: PatientViewModel = viewModel(factory = PatientViewModel.Factory)
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val aiAssistantViewModel: AIAssistantViewModel? = if (aiRepository != null) {
        viewModel(
            factory = AIAssistantViewModel.factory(
                aiRepository = aiRepository,
                authRepository = (context.applicationContext as? com.icuai.app.IcuaiApplication)?.appContainer?.authRepository
                    ?: return
            )
        )
    } else {
        null
    }
    var hasApiKey by androidx.compose.runtime.remember(geminiAIService) {
        mutableStateOf(geminiAIService?.hasApiKey() == true)
    }
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isSplash = currentRoute == Screen.Splash.route
    val showBottomBar = currentRoute in BottomNavDestination.routes &&
        sessionState is AuthSessionState.Authenticated

    var splashFinished by rememberSaveable(startDestination) {
        mutableStateOf(startDestination != Screen.Splash.route)
    }

    // Reactive auth-state gating: never enter Dashboard while Checking or Unauthenticated.
    LaunchedEffect(splashFinished, sessionState, currentRoute) {
        if (!splashFinished) return@LaunchedEffect

        when (sessionState) {
            AuthSessionState.Checking -> Unit
            AuthSessionState.Unauthenticated -> {
                if (currentRoute != null && currentRoute !in AUTH_ROUTES) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            is AuthSessionState.Authenticated -> {
                if (currentRoute == Screen.Splash.route || currentRoute in AUTH_ROUTES) {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    val navigateToTopLevel: (Screen) -> Unit = { target ->
        if (currentRoute != target.route) {
            navController.navigate(target.route) {
                popUpTo(Screen.Dashboard.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (showBottomBar || isSplash) {
            WindowInsets(0, 0, 0, 0)
        } else {
            WindowInsets.navigationBars
        },
        bottomBar = {
            if (showBottomBar) {
                ICUAIBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { destination -> navigateToTopLevel(destination.screen) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            composable(Screen.Splash.route) {
                val buttonLabel = if (sessionState is AuthSessionState.Authenticated) {
                    "Continue to Dashboard"
                } else {
                    "Continue to Sign In"
                }
                SplashScreen(
                    splashDurationMs = splashDurationMs,
                    buttonLabel = buttonLabel,
                    isLightThemeAfterSplash = !isDarkTheme,
                    onSplashFinished = { splashFinished = true }
                )
            }

            authGraph(
                navController = navController,
                authViewModel = authViewModel
            )

            composable(Screen.Dashboard.route) {
                val authenticated = sessionState as? AuthSessionState.Authenticated
                val displayName = authenticated?.profile?.displayName
                    ?: authenticated?.email?.substringBefore("@")
                    ?: "Doctor"
                val patients by patientViewModel.patients.collectAsStateWithLifecycle()

                DashboardScreen(
                    userName = displayName,
                    patients = patients,
                    onNavigateToCalculator = { navigateToTopLevel(Screen.DoseCalculator) },
                    onNavigateToInteractions = { navController.navigate(Screen.DrugInteraction.route) },
                    onNavigateToAssistant = { navigateToTopLevel(Screen.AIAssistant) },
                    onNavigateToDrugDatabase = { navController.navigate(Screen.DrugDatabase.route) },
                    onNavigateToPatients = { navigateToTopLevel(Screen.Patients) },
                    onAddPatientClick = {
                        patientViewModel.prepareNewPatientForm()
                        navController.navigate(Screen.AddPatient.route)
                    },
                    onOpenPatientDetails = { patientId ->
                        navController.navigate(Screen.PatientDetails.createRoute(patientId))
                    },
                    onNavigateToHistory = { navController.navigate(Screen.History.route) },
                    onNavigateToProfile = { navigateToTopLevel(Screen.Profile) }
                )
            }

            composable(Screen.Patients.route) {
                val patients by patientViewModel.patients.collectAsStateWithLifecycle()
                val searchQuery by patientViewModel.searchQuery.collectAsStateWithLifecycle()
                PatientsScreen(
                    patients = patients,
                    searchQuery = searchQuery,
                    onSearchQueryChange = patientViewModel::onSearchQueryChanged,
                    onAddPatientClick = {
                        patientViewModel.prepareNewPatientForm()
                        navController.navigate(Screen.AddPatient.route)
                    },
                    onOpenPatientDetails = { patientId ->
                        navController.navigate(Screen.PatientDetails.createRoute(patientId))
                    }
                )
            }

            composable(Screen.AddPatient.route) {
                val formState by patientViewModel.addForm.collectAsStateWithLifecycle()
                AddPatientScreen(
                    uiState = formState,
                    onPatientIdChange = patientViewModel::onPatientIdChanged,
                    onNameChange = patientViewModel::onNameChanged,
                    onAgeChange = patientViewModel::onAgeChanged,
                    onSexChange = patientViewModel::onSexChanged,
                    onWeightChange = patientViewModel::onWeightChanged,
                    onHeightChange = patientViewModel::onHeightChanged,
                    onClinicalNotesChange = patientViewModel::onClinicalNotesChanged,
                    onSaveClick = {
                        val savedId = patientViewModel.saveSyntheticPatient()
                        if (savedId != null) {
                            navController.popBackStack()
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.PatientDetails.route,
                arguments = listOf(
                    navArgument(Screen.PatientDetails.ARG_PATIENT_ID) {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val patientId = backStackEntry.arguments
                    ?.getString(Screen.PatientDetails.ARG_PATIENT_ID)
                    .orEmpty()
                val patient = patientViewModel.getPatientById(patientId)
                if (patient != null) {
                    PatientDetailsScreen(
                        patient = patient,
                        onBackClick = { navController.popBackStack() },
                        onCalculateDoseClick = { navigateToTopLevel(Screen.DoseCalculator) },
                        onCheckInteractionsClick = { navController.navigate(Screen.DrugInteraction.route) },
                        onViewAllHistoryClick = { navController.navigate(Screen.History.route) }
                    )
                } else {
                    androidx.compose.runtime.LaunchedEffect(patientId) {
                        navController.popBackStack()
                    }
                }
            }

            composable(Screen.DoseCalculator.route) {
                val patients by patientViewModel.patients.collectAsStateWithLifecycle()
                DoseCalculatorScreen(
                    patients = patients,
                    onHistoryClick = { navController.navigate(Screen.History.route) }
                )
            }

            composable(Screen.DrugInteraction.route) {
                DrugInteractionScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.AIAssistant.route) {
                val aiUiState = aiAssistantViewModel?.uiState?.collectAsStateWithLifecycle()?.value
                    ?: AIAssistantUiState()
                AIAssistantScreen(
                    uiState = aiUiState,
                    hasApiKey = hasApiKey,
                    onPromptTextChange = { aiAssistantViewModel?.onPromptTextChanged(it) },
                    onSelectSuggestedPrompt = { aiAssistantViewModel?.selectSuggestedPrompt(it) },
                    onSubmitPrompt = { aiAssistantViewModel?.submitPrompt() },
                    onClearHistoryClick = { aiAssistantViewModel?.showClearConfirmationDialog() },
                    onConfirmClearHistory = { aiAssistantViewModel?.confirmClearHistory() },
                    onDismissClearDialog = { aiAssistantViewModel?.dismissClearConfirmationDialog() },
                    onCopyMessage = { msg -> aiAssistantViewModel?.copyMessageToClipboard(context, msg) },
                    onSaveApiKey = { key ->
                        geminiAIService?.setApiKey(key)
                        hasApiKey = geminiAIService?.hasApiKey() == true
                    },
                    onClearApiKey = {
                        geminiAIService?.clearApiKey()
                        hasApiKey = geminiAIService?.hasApiKey() == true
                    }
                )
            }

            composable(Screen.DrugDatabase.route) {
                DrugDatabaseScreen(
                    onBackClick = { navController.popBackStack() },
                    onOpenDrugDetails = { drugId ->
                        navController.navigate(Screen.DrugDetails.createRoute(drugId))
                    }
                )
            }

            composable(
                route = Screen.DrugDetails.route,
                arguments = listOf(
                    navArgument(Screen.DrugDetails.ARG_DRUG_ID) {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val drugId = backStackEntry.arguments
                    ?.getString(Screen.DrugDetails.ARG_DRUG_ID)
                    .orEmpty()
                val drug = DrugPreview.findById(drugId)
                if (drug != null) {
                    DrugDetailsScreen(
                        drug = drug,
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    androidx.compose.runtime.LaunchedEffect(drugId) {
                        navController.popBackStack()
                    }
                }
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                val authenticated = sessionState as? AuthSessionState.Authenticated
                ProfileScreen(
                    userProfile = authenticated?.profile,
                    userEmail = authenticated?.email.orEmpty(),
                    isProfileIncomplete = authenticated?.isProfileIncomplete == true,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) },
                    onOpenHistory = { navController.navigate(Screen.History.route) },
                    onLogout = { authViewModel.logout() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    isFirebaseConfigured = isFirebaseConfigured,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
