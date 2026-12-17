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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.icuai.app.data.models.DrugPreview
import com.icuai.app.ui.components.EmptyState
import com.icuai.app.ui.components.ICUAIAppBar
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.SearchBar
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing

@Composable
fun DrugDatabaseScreen(
    onBackClick: () -> Unit,
    onOpenDrugDetails: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val extended = ICUAITheme.colors
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "Vasopressors", "Antimicrobials", "Sedatives")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    val catalog = remember { emptyList<DrugPreview>() }

    val filteredDrugs = catalog.filter { item ->
        val matchesCategory = selectedCategory == "All" || item.categoryFilter == selectedCategory
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            item.genericName.contains(q, ignoreCase = true) ||
            item.drugClass.contains(q, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ICUAIAppBar(
            title = "Drug Database",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = IcuaiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)
        ) {
            item {
                ResponsiveContentBox {
                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search drug name or class..."
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)
                        ) {
                            items(categories) { category ->
                                val selected = selectedCategory == category
                                Surface(
                                    onClick = { selectedCategory = category },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = if (selected) null else BorderStroke(1.dp, extended.border)
                                ) {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            Color.White
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp,
                                            vertical = 9.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredDrugs.isEmpty()) {
                item {
                    ResponsiveContentBox {
                        EmptyState(
                            icon = Icons.AutoMirrored.Outlined.MenuBook,
                            title = if (catalog.isEmpty()) "No Drugs Loaded" else "No Matching Drugs Found",
                            description = if (catalog.isEmpty()) {
                                "Reviewed formulary monographs will appear here once loaded."
                            } else {
                                "Clear your search or switch category filters."
                            }
                        )
                    }
                }
            } else {
                items(filteredDrugs, key = { it.id }) { drug ->
                    ResponsiveContentBox {
                        DrugDatabasePreviewCard(
                            drug = drug,
                            onViewDetails = { onOpenDrugDetails(drug.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrugDatabasePreviewCard(
    drug: DrugPreview,
    onViewDetails: () -> Unit
) {
    val extended = ICUAITheme.colors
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
                        text = drug.genericName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = drug.drugClass,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = drug.formulation,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
