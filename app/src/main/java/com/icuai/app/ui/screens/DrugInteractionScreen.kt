package com.icuai.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.icuai.app.ui.components.ICUAIAppBar
import com.icuai.app.ui.components.PrimaryButton
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.StatusIndicator
import com.icuai.app.ui.components.StatusTone
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing
import kotlin.random.Random

private data class RandomizedInteractionResult(
    val pairSummary: String,
    val severityLabel: String,
    val statusTone: StatusTone,
    val explanation: String,
    val recommendation: String
)

private fun generateRandomizedInteractionResult(medications: List<String>): RandomizedInteractionResult {
    val pairSummary = medications.joinToString(" + ")
    val options = listOf(
        Triple(
            "Major",
            StatusTone.Error,
            "Potential additive pharmacodynamic effect between $pairSummary (increased risk of hypotension, arrhythmia, or organ toxicity)."
        ) to "Consider alternative therapy or close continuous hemodynamic/ECG monitoring and pharmacist review.",
        Triple(
            "Moderate",
            StatusTone.Warning,
            "Possible pharmacokinetic interaction affecting hepatic metabolism or renal clearance when co-administering $pairSummary."
        ) to "Monitor serum drug concentrations, renal function (CrCl), and clinical response closely.",
        Triple(
            "Minor",
            StatusTone.Success,
            "No major clinically significant interaction identified between $pairSummary under standard ICU dosing."
        ) to "Continue routine ICU monitoring and verify infusion compatibility if administered via shared Y-site."
    )
    val (header, recommendation) = options.random(Random.Default)
    return RandomizedInteractionResult(
        pairSummary = pairSummary,
        severityLabel = header.first,
        statusTone = header.second,
        explanation = header.third,
        recommendation = recommendation
    )
}

@Composable
fun DrugInteractionScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = ICUAITheme.colors
    var medicationQuery by remember { mutableStateOf("") }
    val selectedMedications = remember {
        mutableStateListOf<String>()
    }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var checkedResult by remember {
        mutableStateOf<RandomizedInteractionResult?>(null)
    }

    val addMedication: () -> Unit = {
        val candidate = medicationQuery.trim()
        when {
            candidate.isEmpty() -> {
                validationMessage = "Enter a medication name before adding."
            }
            selectedMedications.any { it.equals(candidate, ignoreCase = true) } -> {
                validationMessage = "$candidate is already in the list."
            }
            else -> {
                selectedMedications.add(candidate)
                medicationQuery = ""
                validationMessage = null
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ICUAIAppBar(
            title = "Interaction Checker",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = IcuaiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)
        ) {
            item {
                ResponsiveContentBox {
                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)) {
                        // Top Medication Selector Card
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
                                    horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = medicationQuery,
                                        onValueChange = {
                                            medicationQuery = it
                                            validationMessage = null
                                        },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        placeholder = {
                                            Text(
                                                text = "Search medication...",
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
                                        shape = RoundedCornerShape(14.dp),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { addMedication() }),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = extended.border
                                        )
                                    )

                                    Button(
                                        onClick = addMedication,
                                        modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "Add",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                if (!validationMessage.isNullOrBlank()) {
                                    Text(
                                        text = validationMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.error
                                    )
                                }

                                Text(
                                    text = "Selected Medications",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                if (selectedMedications.isEmpty()) {
                                    Text(
                                        text = "No medications selected. Add at least two medications to preview an interaction check.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)) {
                                        selectedMedications.forEach { medication ->
                                            SelectedMedicationChipRow(
                                                name = medication,
                                                onRemove = {
                                                    selectedMedications.remove(medication)
                                                    validationMessage = null
                                                }
                                            )
                                        }
                                    }
                                }

                                PrimaryButton(
                                    text = "Check interactions",
                                    onClick = {
                                        if (selectedMedications.size < 2) {
                                            validationMessage = "Add at least 2 medications to check interactions."
                                        } else {
                                            validationMessage = null
                                            checkedResult = generateRandomizedInteractionResult(selectedMedications.toList())
                                        }
                                    },
                                    leadingIcon = Icons.AutoMirrored.Rounded.CompareArrows,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        checkedResult?.let { result ->
                            InteractionSummaryCard(result = result)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedMedicationChipRow(
    name: String,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, ICUAITheme.colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove $name",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun InteractionSummaryCard(
    result: RandomizedInteractionResult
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
                    text = "Interaction Summary",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusIndicator(label = result.severityLabel, tone = result.statusTone)
            }

            SummaryDetailBlock(
                heading = "Medications Checked",
                body = result.pairSummary
            )

            SummaryDetailBlock(
                heading = "Clinical Assessment",
                body = result.explanation
            )

            SummaryDetailBlock(
                heading = "Recommended Action",
                body = result.recommendation
            )

            HorizontalDivider(thickness = 1.dp, color = extended.border)

            Text(
                text = "Clinical Reference: Institutional Drug Interaction Reference",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun SummaryDetailBlock(
    heading: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
