package com.icuai.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.icuai.app.data.models.PatientAcuity
import com.icuai.app.data.models.SyntheticPatient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class AddPatientUiState(
    val patientId: String = "ICU-2026-001",
    val name: String = "",
    val ageInput: String = "",
    val sex: String = "Male",
    val weightInput: String = "",
    val heightInput: String = "",
    val clinicalNotes: String = "",
    val patientIdError: String? = null,
    val nameError: String? = null,
    val ageError: String? = null,
    val weightError: String? = null,
    val heightError: String? = null
)

/**
 * Holds patient records and Add Patient form state.
 */
class PatientViewModel : ViewModel() {

    private val _patients = MutableStateFlow<List<SyntheticPatient>>(emptyList())
    val patients: StateFlow<List<SyntheticPatient>> = _patients.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _addForm = MutableStateFlow(AddPatientUiState())
    val addForm: StateFlow<AddPatientUiState> = _addForm.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun getPatientById(patientId: String): SyntheticPatient? {
        return _patients.value.firstOrNull { it.id == patientId }
    }

    fun prepareNewPatientForm() {
        val nextNumber = _patients.value.size + 1
        val suggestedId = String.format(Locale.US, "ICU-2026-%03d", nextNumber)
        _addForm.value = AddPatientUiState(patientId = suggestedId)
    }

    fun onPatientIdChanged(value: String) {
        _addForm.update { it.copy(patientId = value, patientIdError = null) }
    }

    fun onNameChanged(value: String) {
        _addForm.update { it.copy(name = value, nameError = null) }
    }

    fun onAgeChanged(value: String) {
        _addForm.update { it.copy(ageInput = value, ageError = null) }
    }

    fun onSexChanged(value: String) {
        _addForm.update { it.copy(sex = value) }
    }

    fun onWeightChanged(value: String) {
        _addForm.update { it.copy(weightInput = value, weightError = null) }
    }

    fun onHeightChanged(value: String) {
        _addForm.update { it.copy(heightInput = value, heightError = null) }
    }

    fun onClinicalNotesChanged(value: String) {
        _addForm.update { it.copy(clinicalNotes = value) }
    }

    /**
     * Validates inputs and saves a patient record.
     * Returns the saved patient ID when valid, or null if validation errors exist.
     */
    fun saveSyntheticPatient(): String? {
        val form = _addForm.value
        val trimmedId = form.patientId.trim()
        val trimmedName = form.name.trim()
        val parsedAge = form.ageInput.trim().toIntOrNull()
        val parsedWeight = form.weightInput.trim().toDoubleOrNull()
        val parsedHeight = form.heightInput.trim().toDoubleOrNull()

        val idError = when {
            trimmedId.isEmpty() -> "Patient ID is required."
            _patients.value.any { it.id.equals(trimmedId, ignoreCase = true) } ->
                "Patient ID already exists."
            else -> null
        }
        val nameError = if (trimmedName.length < 2) "Patient name or identifier is required." else null
        val ageError = if (parsedAge == null || parsedAge !in 1..120) "Valid age (1-120)." else null
        val weightError = if (parsedWeight == null || parsedWeight <= 0.0 || parsedWeight > 400.0) {
            "Valid weight (kg)."
        } else {
            null
        }
        val heightError = if (parsedHeight == null || parsedHeight <= 30.0 || parsedHeight > 260.0) {
            "Valid height (cm)."
        } else {
            null
        }

        if (idError != null || nameError != null || ageError != null || weightError != null || heightError != null) {
            _addForm.update {
                it.copy(
                    patientIdError = idError,
                    nameError = nameError,
                    ageError = ageError,
                    weightError = weightError,
                    heightError = heightError
                )
            }
            return null
        }

        val bedIndex = _patients.value.size + 1
        val newPatient = SyntheticPatient(
            id = trimmedId,
            name = trimmedName,
            ageYears = parsedAge!!,
            sex = form.sex,
            weightKg = parsedWeight!!,
            heightCm = parsedHeight!!,
            bedLabel = String.format(Locale.US, "ICU Bed %02d", bedIndex),
            acuity = PatientAcuity.MONITOR,
            clinicalNotes = form.clinicalNotes.trim().ifBlank {
                "No clinical notes added."
            }
        )

        _patients.update { listOf(newPatient) + it }
        prepareNewPatientForm()
        return newPatient.id
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PatientViewModel() as T
            }
        }
    }
}
