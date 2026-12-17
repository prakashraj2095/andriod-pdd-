package com.icuai.app

import com.icuai.app.ui.viewmodel.PatientViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PatientWorkspaceTest {

    @Test
    fun initialPatients_areEmpty() {
        val vm = PatientViewModel()
        assertEquals(0, vm.patients.value.size)
    }

    @Test
    fun saveSyntheticPatient_validatesAndAddsNewRecord() {
        val vm = PatientViewModel()
        val initialCount = vm.patients.value.size

        // Missing fields should fail validation
        vm.prepareNewPatientForm()
        assertNull(vm.saveSyntheticPatient())
        assertNotNull(vm.addForm.value.nameError)

        // Valid inputs should save and prepend new patient
        vm.onPatientIdChanged("ICU-2026-099")
        vm.onNameChanged("Patient E")
        vm.onAgeChanged("58")
        vm.onSexChanged("Female")
        vm.onWeightChanged("72.5")
        vm.onHeightChanged("170")
        vm.onClinicalNotesChanged("Renal monitoring note.")

        val savedId = vm.saveSyntheticPatient()
        assertEquals("ICU-2026-099", savedId)
        assertEquals(initialCount + 1, vm.patients.value.size)

        val saved = vm.getPatientById("ICU-2026-099")
        assertNotNull(saved)
        assertEquals("Female", saved!!.sex)
        assertEquals("25.1", saved.bmiFormatted)
    }

    @Test
    fun searchQuery_updatesStateAndHandlesEmptyInput() {
        val vm = PatientViewModel()
        assertEquals("", vm.searchQuery.value)

        vm.onSearchQueryChanged("ICU-2026")
        assertEquals("ICU-2026", vm.searchQuery.value)

        vm.onSearchQueryChanged("")
        assertEquals("", vm.searchQuery.value)
    }

    @Test
    fun saveSyntheticPatient_rejectsInvalidBoundsAndDuplicateIds() {
        val vm = PatientViewModel()
        vm.prepareNewPatientForm()
        vm.onPatientIdChanged("ICU-2026-010")
        vm.onNameChanged("Patient Test")
        vm.onAgeChanged("150")
        vm.onWeightChanged("-5")
        vm.onHeightChanged("10")

        assertNull(vm.saveSyntheticPatient())
        assertNotNull(vm.addForm.value.ageError)
        assertNotNull(vm.addForm.value.weightError)
        assertNotNull(vm.addForm.value.heightError)

        // Save valid patient, then verify duplicate ID is rejected
        vm.onAgeChanged("45")
        vm.onWeightChanged("70")
        vm.onHeightChanged("170")
        assertEquals("ICU-2026-010", vm.saveSyntheticPatient())

        vm.onPatientIdChanged("icu-2026-010")
        vm.onNameChanged("Duplicate Patient")
        vm.onAgeChanged("45")
        vm.onWeightChanged("70")
        vm.onHeightChanged("170")
        assertNull(vm.saveSyntheticPatient())
        assertNotNull(vm.addForm.value.patientIdError)
    }
}
