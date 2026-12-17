package com.icuai.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.icuai.app.navigation.IcuaiRoutes

/**
 * Centralized screen route definitions for Phase 2 navigation.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen(IcuaiRoutes.SPLASH)
    data object Login : Screen(IcuaiRoutes.LOGIN)
    data object Register : Screen(IcuaiRoutes.REGISTER)
    data object ForgotPassword : Screen(IcuaiRoutes.FORGOT_PASSWORD)
    data object Dashboard : Screen(IcuaiRoutes.DASHBOARD)
    data object Patients : Screen(IcuaiRoutes.PATIENTS)
    data object AddPatient : Screen("add_patient")
    data object PatientDetails : Screen(IcuaiRoutes.PATIENT_DETAILS) {
        const val ARG_PATIENT_ID = "patientId"
        fun createRoute(patientId: String): String = IcuaiRoutes.patientDetails(patientId)
    }
    data object DoseCalculator : Screen(IcuaiRoutes.CALCULATOR)
    data object DrugInteraction : Screen(IcuaiRoutes.INTERACTIONS)
    data object AIAssistant : Screen(IcuaiRoutes.ASSISTANT)
    data object DrugDatabase : Screen(IcuaiRoutes.DRUG_DATABASE)
    data object DrugDetails : Screen("drug_details/{drugId}") {
        const val ARG_DRUG_ID = "drugId"
        fun createRoute(drugId: String): String = "drug_details/$drugId"
    }
    data object History : Screen(IcuaiRoutes.HISTORY)
    data object Profile : Screen(IcuaiRoutes.PROFILE)
    data object Settings : Screen(IcuaiRoutes.SETTINGS)
}

/**
 * The five top-level destinations shown in the Material 3 bottom navigation bar.
 */
enum class BottomNavDestination(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        screen = Screen.Dashboard,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    PATIENTS(
        screen = Screen.Patients,
        label = "Patients",
        selectedIcon = Icons.Rounded.People,
        unselectedIcon = Icons.Outlined.People
    ),
    CALCULATOR(
        screen = Screen.DoseCalculator,
        label = "Calculator",
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    ),
    AI_ASSISTANT(
        screen = Screen.AIAssistant,
        label = "AI Assistant",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    PROFILE(
        screen = Screen.Profile,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    );

    companion object {
        val routes: Set<String> = entries.map { it.screen.route }.toSet()
    }
}
