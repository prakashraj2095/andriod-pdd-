package com.icuai.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.icuai.app.ui.components.EmptyState
import com.icuai.app.ui.components.ICUAIAppBar
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.StatusIndicator
import com.icuai.app.ui.components.StatusTone
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing

private data class CalculationHistoryPreview(
    val id: String,
    val patientId: String,
    val medicationName: String,
    val timestampLabel: String,
    val statusLabel: String,
    val requiresVerification: Boolean
)

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = remember { emptyList<CalculationHistoryPreview>() }

    var selectedEntry by remember { mutableStateOf<CalculationHistoryPreview?>(null) }

    selectedEntry?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedEntry = null },
            title = { Text(text = item.medicationName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)) {
                    StatusIndicator(
                        label = "Traceable Audit Preview (Phase 11)",
                        tone = if (item.requiresVerification) StatusTone.Warning else StatusTone.Success
                    )
                    Text(
                        text = "Patient Record: ${item.patientId}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Timestamp: ${item.timestampLabel}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Status: ${item.statusLabel}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Full calculation inputs, deterministic formula breakdown, protocol version, and audit log metadata will load from Firestore calculationRecords in Phases 8–11.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedEntry = null }) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ICUAIAppBar(
            title = "Calculation History",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = IcuaiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)
        ) {
            if (entries.isEmpty()) {
                item {
                    ResponsiveContentBox {
                        EmptyState(
                            icon = Icons.Outlined.History,
                            title = "No Calculation History",
                            description = "Completed dose calculations will appear here."
                        )
                    }
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    ResponsiveContentBox {
                        CalculationHistoryCard(
                            entry = entry,
                            onViewDetails = { selectedEntry = entry }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculationHistoryCard(
    entry: CalculationHistoryPreview,
    onViewDetails: () -> Unit
) {
    val extended = ICUAITheme.colors
    val badgeBg = if (entry.requiresVerification) extended.warningContainer else extended.successContainer
    val badgeFg = if (entry.requiresVerification) extended.onWarningContainer else extended.onSuccessContainer

    Card(
        onClick = onViewDetails,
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
                        text = entry.patientId,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.medicationName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = entry.timestampLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = entry.statusLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(IcuaiSpacing.md))
            HorizontalDivider(thickness = 1.dp, color = extended.border)
            Spacer(modifier = Modifier.height(IcuaiSpacing.sm))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewDetails)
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
