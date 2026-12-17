package com.icuai.app.data.models

/**
 * Shared Firestore collection names used across the ICUAI Android client
 * and future ICUAI web client.
 */
object FirestoreCollections {
    const val USERS = "users"
    const val ORGANIZATIONS = "organizations"
    const val PATIENTS = "patients"
    const val DRUGS = "drugs"
    const val DRUG_FORMULATIONS = "drugFormulations"
    const val DOSE_PROTOCOLS = "doseProtocols"
    const val INTERACTION_RULES = "interactionRules"
    const val CALCULATION_RECORDS = "calculationRecords"
    const val AI_EXPLANATIONS = "aiExplanations"
    const val CLINICAL_REFERENCES = "clinicalReferences"
    const val AUDIT_LOGS = "auditLogs"

    val ALL_COLLECTIONS: List<String> = listOf(
        USERS,
        ORGANIZATIONS,
        PATIENTS,
        DRUGS,
        DRUG_FORMULATIONS,
        DOSE_PROTOCOLS,
        INTERACTION_RULES,
        CALCULATION_RECORDS,
        AI_EXPLANATIONS,
        CLINICAL_REFERENCES,
        AUDIT_LOGS
    )
}
