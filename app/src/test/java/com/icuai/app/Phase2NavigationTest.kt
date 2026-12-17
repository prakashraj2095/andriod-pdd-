package com.icuai.app

import androidx.compose.ui.graphics.Color
import com.icuai.app.ui.navigation.BottomNavDestination
import com.icuai.app.ui.navigation.Screen
import com.icuai.app.ui.theme.IcuaiBackground
import com.icuai.app.ui.theme.IcuaiBorder
import com.icuai.app.ui.theme.IcuaiError
import com.icuai.app.ui.theme.IcuaiPrimary
import com.icuai.app.ui.theme.IcuaiSecondary
import com.icuai.app.ui.theme.IcuaiSuccess
import com.icuai.app.ui.theme.IcuaiSurface
import com.icuai.app.ui.theme.IcuaiTextPrimary
import com.icuai.app.ui.theme.IcuaiTextSecondary
import com.icuai.app.ui.theme.IcuaiWarning
import org.junit.Assert.assertEquals
import org.junit.Test

class Phase2NavigationTest {

    @Test
    fun bottomNavDestinations_matchFiveRequiredTabs() {
        val labels = BottomNavDestination.entries.map { it.label }
        assertEquals(
            listOf("Home", "Patients", "Calculator", "AI Assistant", "Profile"),
            labels
        )
        assertEquals(5, BottomNavDestination.routes.size)
    }

    @Test
    fun patientDetailsRoute_buildsWithPatientId() {
        assertEquals(
            "patient_details/DEMO-ICU-001",
            Screen.PatientDetails.createRoute("DEMO-ICU-001")
        )
    }

    @Test
    fun clinicalColorPalette_matchesSpecification() {
        assertEquals(Color(0xFF173B67), IcuaiPrimary)
        assertEquals(Color(0xFF287C91), IcuaiSecondary)
        assertEquals(Color(0xFFF5F8FC), IcuaiBackground)
        assertEquals(Color(0xFFFFFFFF), IcuaiSurface)
        assertEquals(Color(0xFF172B43), IcuaiTextPrimary)
        assertEquals(Color(0xFF718096), IcuaiTextSecondary)
        assertEquals(Color(0xFF23865B), IcuaiSuccess)
        assertEquals(Color(0xFFD9942B), IcuaiWarning)
        assertEquals(Color(0xFFC74747), IcuaiError)
        assertEquals(Color(0xFFE2E8F0), IcuaiBorder)
    }
}
