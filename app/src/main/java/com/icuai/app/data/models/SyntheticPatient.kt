package com.icuai.app.data.models

import java.util.Locale
import kotlin.math.pow

enum class PatientAcuity(val label: String) {
    CRITICAL("Critical"),
    MONITOR("Monitor"),
    STABLE("Stable")
}

data class PatientMedicationItem(
    val name: String,
    val subtitle: String,
    val statusLabel: String,
    val isActive: Boolean
)

data class PatientCalculationPreview(
    val protocolName: String,
    val timestampLabel: String,
    val statusLabel: String
)

/**
 * Patient record for the ICUAI workspace.
 */
data class SyntheticPatient(
    val id: String,
    val name: String,
    val ageYears: Int,
    val sex: String,
    val weightKg: Double,
    val heightCm: Double,
    val bedLabel: String,
    val acuity: PatientAcuity,
    val clinicalNotes: String,
    val medications: List<PatientMedicationItem> = emptyList(),
    val calculationPreviews: List<PatientCalculationPreview> = emptyList()
) {
    val bmiValue: Double
        get() {
            val heightMeters = heightCm / 100.0
            return if (heightMeters > 0.0) weightKg / heightMeters.pow(2) else 0.0
        }

    val bmiFormatted: String
        get() = String.format(Locale.US, "%.1f", bmiValue)

    val weightFormatted: String
        get() = formatMetric(weightKg)

    val heightFormatted: String
        get() = formatMetric(heightCm)

    private fun formatMetric(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }
}
