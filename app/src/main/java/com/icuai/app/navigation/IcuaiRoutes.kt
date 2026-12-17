package com.icuai.app.navigation

/**
 * Centralized navigation routes for all 15 ICUAI screens.
 */
object IcuaiRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val DASHBOARD = "dashboard"
    const val PATIENTS = "patients"
    const val PATIENT_DETAILS = "patient_details/{patientId}"
    const val CALCULATOR = "calculator"
    const val INTERACTIONS = "interactions"
    const val ASSISTANT = "assistant"
    const val DRUG_DATABASE = "drug_database"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"

    fun patientDetails(patientId: String): String = "patient_details/$patientId"

    val ALL_ROUTES: List<String> = listOf(
        SPLASH,
        LOGIN,
        REGISTER,
        FORGOT_PASSWORD,
        DASHBOARD,
        PATIENTS,
        PATIENT_DETAILS,
        CALCULATOR,
        INTERACTIONS,
        ASSISTANT,
        DRUG_DATABASE,
        HISTORY,
        PROFILE,
        SETTINGS,
        ADMIN
    )
}
