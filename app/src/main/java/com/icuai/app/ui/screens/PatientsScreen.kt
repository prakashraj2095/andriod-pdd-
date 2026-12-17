package com.icuai.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.icuai.app.data.models.PatientAcuity
import com.icuai.app.data.models.SyntheticPatient
import com.icuai.app.ui.components.EmptyState
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.SearchBar
import com.icuai.app.ui.components.StatusIndicator
import com.icuai.app.ui.components.StatusTone
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiPrimary
import com.icuai.app.ui.theme.IcuaiSpacing

@Composable
fun PatientsScreen(
    patients: List<SyntheticPatient>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddPatientClick: () -> Unit,
    onOpenPatientDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredPatients = if (searchQuery.isBlank()) {
        patients
    } else {
        val q = searchQuery.trim()
        patients.filter {
            it.id.contains(q, ignoreCase = true) || it.name.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(vertical = IcuaiSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)
    ) {
        item {
            ResponsiveContentBox {
                Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Patient Workspace",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
                        Button(
                            onClick = onAddPatientClick,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add patient",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    SearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Search by Patient ID or identifier..."
                    )
                }
            }
        }

        if (filteredPatients.isEmpty()) {
            item {
                ResponsiveContentBox {
                    EmptyState(
                        icon = Icons.Outlined.PeopleOutline,
                        title = if (searchQuery.isBlank()) "No Patients Added Yet" else "No Matching Patients",
                        description = if (searchQuery.isBlank()) {
                            "Add a patient record to begin."
                        } else {
                            "Try clearing your search or add a new patient."
                        },
                        actionLabel = "Add patient",
                        onActionClick = onAddPatientClick
                    )
                }
            }
        } else {
            items(filteredPatients, key = { it.id }) { patient ->
                ResponsiveContentBox {
                    PatientWorkspaceListCard(
                        patient = patient,
                        onClick = { onOpenPatientDetails(patient.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PatientWorkspaceListCard(
    patient: SyntheticPatient,
    onClick: () -> Unit
) {
    val extended = ICUAITheme.colors
    val tone = when (patient.acuity) {
        PatientAcuity.CRITICAL -> StatusTone.Error
        PatientAcuity.MONITOR -> StatusTone.Warning
        PatientAcuity.STABLE -> StatusTone.Success
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extended.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(IcuaiSpacing.cardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patient.id,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = patient.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
                StatusIndicator(label = patient.acuity.label, tone = tone)
            }

            Spacer(modifier = Modifier.height(IcuaiSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)
            ) {
                PatientMetricMiniTile(
                    label = "Age",
                    value = "${patient.ageYears} yrs",
                    modifier = Modifier.weight(1f)
                )
                PatientMetricMiniTile(
                    label = "Weight",
                    value = "${patient.weightFormatted} kg",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(IcuaiSpacing.md))
            HorizontalDivider(thickness = 1.dp, color = extended.border)
            Spacer(modifier = Modifier.height(IcuaiSpacing.sm))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View details",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PatientMetricMiniTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = IcuaiSpacing.md, vertical = 10.dp)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
