package com.icuai.app

import com.icuai.app.data.models.FirestoreCollections
import com.icuai.app.data.remote.FirebaseConfig
import com.icuai.app.navigation.IcuaiRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1SetupTest {

    @Test
    fun firestoreCollections_containsAllElevenSharedCollections() {
        val expected = setOf(
            "users",
            "organizations",
            "patients",
            "drugs",
            "drugFormulations",
            "doseProtocols",
            "interactionRules",
            "calculationRecords",
            "aiExplanations",
            "clinicalReferences",
            "auditLogs"
        )
        assertEquals(11, FirestoreCollections.ALL_COLLECTIONS.size)
        assertEquals(expected, FirestoreCollections.ALL_COLLECTIONS.toSet())
    }

    @Test
    fun icuaiRoutes_containsAllFifteenScreens() {
        assertEquals(15, IcuaiRoutes.ALL_ROUTES.size)
        assertEquals(15, IcuaiRoutes.ALL_ROUTES.toSet().size)
        assertTrue(IcuaiRoutes.ALL_ROUTES.contains(IcuaiRoutes.DASHBOARD))
        assertEquals("patient_details/p-101", IcuaiRoutes.patientDetails("p-101"))
    }

    @Test
    fun firebaseConfig_usesExpectedProjectName() {
        assertEquals("ICUAI", FirebaseConfig.PROJECT_NAME)
    }
}
