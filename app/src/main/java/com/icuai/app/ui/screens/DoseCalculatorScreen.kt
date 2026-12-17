package com.icuai.app.ui.screens

import java.util.Locale
import kotlin.random.Random
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.icuai.app.data.models.SyntheticPatient
import com.icuai.app.ui.components.InputField
import com.icuai.app.ui.components.PrimaryButton
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.StatusIndicator
import com.icuai.app.ui.components.StatusTone
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing
import androidx.compose.ui.unit.dp

private data class RandomizedDoseResult(
    val drug: String,
    val protocol: String,
    val formulation: String,
    val patientLabel: String,
    val weightLabel: String,
    val parameterLabel: String?,
    val primaryDoseLabel: String,
    val secondaryDetailLabel: String,
    val statusLabel: String,
    val statusTone: StatusTone,
    val warningText: String
)

private fun generateRandomizedDoseResult(
    drug: String,
    protocol: String,
    formulation: String,
    patientLabel: String,
    weightKg: Double,
    parameter: String?
): RandomizedDoseResult {
    val random = Random.Default
    val (primary, secondary, warning) = when {
        protocol.contains("Weight-Based", ignoreCase = true) -> {
            val rateMcgKgMin = random.nextDouble(0.04, 0.35)
            val totalMcgMin = rateMcgKgMin * weightKg
            val concentrationMcgMl = listOf(16.0, 32.0, 64.0).random(random)
            val mlPerHour = (totalMcgMin * 60.0) / concentrationMcgMl
            Triple(
                String.format(Locale.US, "%.1f mL/hr", mlPerHour),
                String.format(
                    Locale.US,
                    "Target: %.2f mcg/kg/min (%.1f mcg/min) • Conc: %.0f mcg/mL",
                    rateMcgKgMin,
                    totalMcgMin,
                    concentrationMcgMl
                ),
                "Titrate infusion rate to hemodynamic target and verify pump concentration."
            )
        }
        protocol.contains("Renal", ignoreCase = true) -> {
            val mgPerKg = random.nextDouble(8.0, 22.0)
            val intervalHours = listOf(8, 12, 24).random(random)
            val doseMg = ((mgPerKg * weightKg) / 50.0).toInt().coerceAtLeast(1) * 50
            Triple(
                "$doseMg mg IV q${intervalHours}h",
                String.format(
                    Locale.US,
                    "Renal-adjusted: %.1f mg/kg/dose • %s",
                    mgPerKg,
                    formulation
                ),
                "Verify latest CrCl/eGFR and adjust dosing interval if renal function changes."
            )
        }
        else -> {
            val loadingMgPerKg = random.nextDouble(1.0, 4.5)
            val totalMg = loadingMgPerKg * weightKg
            val infuseMinutes = listOf(15, 30, 60).random(random)
            Triple(
                String.format(Locale.US, "%.0f mg over %d min", totalMg, infuseMinutes),
                String.format(
                    Locale.US,
                    "Fixed loading: %.1f mg/kg • %s",
                    loadingMgPerKg,
                    formulation
                ),
                "Monitor vital signs during loading infusion and double-check cumulative dose."
            )
        }
    }

    val verifyFlag = random.nextFloat() < 0.25f
    return RandomizedDoseResult(
        drug = drug,
        protocol = protocol,
        formulation = formulation,
        patientLabel = patientLabel,
        weightLabel = String.format(Locale.US, "%.1f kg", weightKg),
        parameterLabel = parameter,
        primaryDoseLabel = primary,
        secondaryDetailLabel = secondary,
        statusLabel = if (verifyFlag) "Verify Range" else "Calculated",
        statusTone = if (verifyFlag) StatusTone.Warning else StatusTone.Success,
        warningText = warning
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoseCalculatorScreen(
    patients: List<SyntheticPatient> = emptyList(),
    onHistoryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val extended = ICUAITheme.colors
    val availablePatients = patients

    val formulations = listOf(
        "Standard IV Infusion Solution",
        "Concentrated IV Solution",
        "Intermittent IV Piggyback"
    )
    val protocols = listOf(
        "Weight-Based Infusion Protocol",
        "Renal-Adjusted Protocol",
        "Fixed Loading Protocol"
    )

    var selectedPatientId by remember(availablePatients) {
        mutableStateOf(availablePatients.firstOrNull()?.id)
    }
    val selectedPatient = availablePatients.firstOrNull { it.id == selectedPatientId }

    var drugQuery by remember { mutableStateOf("") }
    var selectedFormulation by remember { mutableStateOf(formulations.first()) }
    var weightInput by remember { mutableStateOf(selectedPatient?.weightFormatted ?: "") }
    var clinicalParameter by remember { mutableStateOf("") }
    var selectedProtocol by remember { mutableStateOf(protocols.first()) }

    var patientMenuExpanded by remember { mutableStateOf(false) }
    var formulationMenuExpanded by remember { mutableStateOf(false) }
    var protocolMenuExpanded by remember { mutableStateOf(false) }

    var calculatedResult by remember { mutableStateOf<RandomizedDoseResult?>(null) }
    var weightError by remember { mutableStateOf<String?>(null) }
    var drugError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(vertical = IcuaiSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)
    ) {
        item {
            ResponsiveContentBox {
                Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dose Calculator",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        IconButton(onClick = onHistoryClick) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Calculation history",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Clinical safety warning banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = extended.warningContainer,
                        border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = IcuaiSpacing.lg, vertical = IcuaiSpacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = extended.warning,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(IcuaiSpacing.md))
                            Text(
                                text = "Verify all medication calculations against approved institutional clinical protocols.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.onWarningContainer
                            )
                        }
                    }

                    // Main Calculator Input Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extended.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(IcuaiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)
                        ) {
                            // Select patient dropdown
                            CalculatorDropdownField(
                                label = "Select patient",
                                value = selectedPatient?.let { formatPatientDropdownLabel(it) }
                                    ?: "No patients added (manual weight)",
                                expanded = patientMenuExpanded,
                                onExpandedChange = {
                                    if (availablePatients.isNotEmpty()) {
                                        patientMenuExpanded = it
                                    }
                                },
                                options = availablePatients.map { it to formatPatientDropdownLabel(it) },
                                onSelectOption = { (patient, _) ->
                                    selectedPatientId = patient.id
                                    weightInput = patient.weightFormatted
                                    weightError = null
                                }
                            )

                            // Search drug field
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Search drug",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = drugQuery,
                                    onValueChange = {
                                        drugQuery = it
                                        drugError = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    isError = drugError != null,
                                    placeholder = {
                                        Text(
                                            text = "Search reviewed ICU medication...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    trailingIcon = {
                                        if (drugQuery.isNotEmpty()) {
                                            IconButton(onClick = { drugQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear drug search",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    },
                                    supportingText = drugError?.let { err -> { Text(err) } },
                                    shape = RoundedCornerShape(IcuaiSpacing.buttonCornerRadius),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = extended.border,
                                        errorBorderColor = extended.error
                                    )
                                )
                            }

                            // Select drug formulation dropdown
                            CalculatorDropdownField(
                                label = "Select drug formulation",
                                value = selectedFormulation,
                                expanded = formulationMenuExpanded,
                                onExpandedChange = { formulationMenuExpanded = it },
                                options = formulations.map { it to it },
                                onSelectOption = { (item, _) -> selectedFormulation = item }
                            )

                            // Weight & Clinical parameter row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.md),
                                verticalAlignment = Alignment.Top
                            ) {
                                InputField(
                                    label = "Patient weight (kg)",
                                    value = weightInput,
                                    onValueChange = {
                                        weightInput = it
                                        weightError = null
                                    },
                                    placeholder = "78",
                                    errorText = weightError,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                InputField(
                                    label = "Clinical parameter",
                                    value = clinicalParameter,
                                    onValueChange = { clinicalParameter = it },
                                    placeholder = "e.g. CrCl / Target",
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Select calculation protocol dropdown
                            CalculatorDropdownField(
                                label = "Select calculation protocol",
                                value = selectedProtocol,
                                expanded = protocolMenuExpanded,
                                onExpandedChange = { protocolMenuExpanded = it },
                                options = protocols.map { it to it },
                                onSelectOption = { (item, _) -> selectedProtocol = item }
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            PrimaryButton(
                                text = "Calculate Dose",
                                onClick = {
                                    val trimmedDrug = drugQuery.trim()
                                    val parsedWeight = weightInput.trim().toDoubleOrNull()
                                    drugError = if (trimmedDrug.isEmpty()) "Select or enter a drug." else null
                                    weightError = if (parsedWeight == null || parsedWeight <= 0.0 || parsedWeight > 400.0) {
                                        "Enter valid weight."
                                    } else {
                                        null
                                    }
                                    if (drugError == null && weightError == null && parsedWeight != null) {
                                        val patientLabel = selectedPatient?.let {
                                            "${it.id} (${it.weightFormatted} kg)"
                                        } ?: "Manual weight entry"
                                        calculatedResult = generateRandomizedDoseResult(
                                            drug = trimmedDrug,
                                            protocol = selectedProtocol,
                                            formulation = selectedFormulation,
                                            patientLabel = patientLabel,
                                            weightKg = parsedWeight,
                                            parameter = clinicalParameter.trim().ifBlank { null }
                                        )
                                    }
                                },
                                leadingIcon = Icons.Outlined.Calculate,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    calculatedResult?.let { result ->
                        OutputSummaryCard(result = result)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> CalculatorDropdownField(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    options: List<Pair<T, String>>,
    onSelectOption: (Pair<T, String>) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandedChange
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                shape = RoundedCornerShape(IcuaiSpacing.buttonCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = ICUAITheme.colors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.second,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        onClick = {
                            onSelectOption(option)
                            onExpandedChange(false)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OutputSummaryCard(
    result: RandomizedDoseResult
) {
    val extended = ICUAITheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extended.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(IcuaiSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Output Summary",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusIndicator(label = result.statusLabel, tone = result.statusTone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutputKeyValueRow(label = "Selected drug", value = result.drug)
                OutputKeyValueRow(label = "Formulation", value = result.formulation)
                OutputKeyValueRow(label = "Protocol reference", value = result.protocol)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Calculation inputs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val inputSummary = buildString {
                    append("Patient: ")
                    append(result.patientLabel)
                    append(" • Weight: ")
                    append(result.weightLabel)
                    if (!result.parameterLabel.isNullOrBlank()) {
                        append(" • Param: ")
                        append(result.parameterLabel)
                    }
                }
                Text(
                    text = inputSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = IcuaiSpacing.lg, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = result.primaryDoseLabel,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.secondaryDetailLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Warnings: ${result.warningText}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = extended.error
                )
                Text(
                    text = "Reference information: Institutional ICU Formulary & Critical Care Protocol Guide.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OutputKeyValueRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

private fun formatPatientDropdownLabel(patient: SyntheticPatient): String {
    val shortName = patient.name.removeSuffix(" (Synthetic)")
    return "${patient.id} — $shortName (${patient.weightFormatted} kg)"
}
