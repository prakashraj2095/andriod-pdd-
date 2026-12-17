package com.icuai.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.icuai.app.data.models.DrugPreview
import com.icuai.app.ui.components.ICUAIAppBar
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing

private data class DrugMonographSection(
    val title: String,
    val body: String,
    val isAccentLink: Boolean = false
)

@Composable
fun DrugDetailsScreen(
    drug: DrugPreview,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = ICUAITheme.colors
    val sections = listOf(
        DrugMonographSection(
            title = "Indications",
            body = "Structured clinical indications placeholder appears here from approved formulary data."
        ),
        DrugMonographSection(
            title = "Contraindications",
            body = "Structured contraindications placeholder appears here."
        ),
        DrugMonographSection(
            title = "Precautions",
            body = "Monitoring and administration precautions placeholder appears here."
        ),
        DrugMonographSection(
            title = "Adverse Effects",
            body = "Structured adverse effects summary placeholder appears here."
        ),
        DrugMonographSection(
            title = "Drug Interactions",
            body = "Known interaction categories placeholder appears here."
        ),
        DrugMonographSection(
            title = "Clinical References",
            body = "Institutional ICU Drug Monograph Reference",
            isAccentLink = true
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ICUAIAppBar(
            title = "Drug Details",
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
                        // Hero Navy Header Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF1E3A63),
                                            Color(0xFF172E52)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = drug.classBannerLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = drug.genericName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Available Formulations: ${drug.formulationBannerDetail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        // Grouped Structured Monograph Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, extended.border),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                sections.forEachIndexed { index, section ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(IcuaiSpacing.cardPadding),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = section.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = section.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (section.isAccentLink) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    if (index < sections.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = extended.border
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
