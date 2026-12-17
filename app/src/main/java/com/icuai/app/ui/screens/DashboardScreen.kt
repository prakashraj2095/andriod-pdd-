package com.icuai.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.icuai.app.data.models.PatientAcuity
import com.icuai.app.data.models.SyntheticPatient
import com.icuai.app.ui.components.DashboardCard
import com.icuai.app.ui.components.IcuaiSplashEmblem
import com.icuai.app.ui.components.ProfileAvatar
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.SectionHeader
import com.icuai.app.ui.components.StatusIndicator
import com.icuai.app.ui.components.StatusTone
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiPrimary
import com.icuai.app.ui.theme.IcuaiSpacing

private data class ClinicalToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color,
    val onClick: () -> Unit
)

private data class RecentActivityPreviewItem(
    val title: String,
    val subtitle: String
)

@Composable
fun DashboardScreen(
    onNavigateToCalculator: () -> Unit,
    onNavigateToInteractions: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    onNavigateToDrugDatabase: () -> Unit,
    onNavigateToPatients: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    patients: List<SyntheticPatient> = emptyList(),
    onAddPatientClick: () -> Unit = onNavigateToPatients,
    onOpenPatientDetails: (String) -> Unit = { onNavigateToPatients() },
    userName: String = "Doctor"
) {
    val tools = listOf(
        ClinicalToolItem(
            title = "Dose Calculator",
            description = "Protocol-based medication calculations.",
            icon = Icons.Outlined.Calculate,
            accentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            onClick = onNavigateToCalculator
        ),
        ClinicalToolItem(
            title = "Drug Interaction Checker",
            description = "Identify potential drug interactions.",
            icon = Icons.AutoMirrored.Rounded.CompareArrows,
            accentColor = MaterialTheme.colorScheme.secondary,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
            onClick = onNavigateToInteractions
        ),
        ClinicalToolItem(
            title = "AI Clinical Assistant",
            description = "Understand clinical information.",
            icon = Icons.Outlined.Psychology,
            accentColor = MaterialTheme.colorScheme.secondary,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
            onClick = onNavigateToAssistant
        ),
        ClinicalToolItem(
            title = "Drug Database",
            description = "Explore drug information.",
            icon = Icons.Outlined.MedicalInformation,
            accentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            onClick = onNavigateToDrugDatabase
        )
    )

    val recentItems = emptyList<RecentActivityPreviewItem>()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(vertical = IcuaiSpacing.lg)
    ) {
        item {
            ResponsiveContentBox {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.sectionSpacing)
                ) {
                    DashboardTopHeader(
                        userName = userName,
                        onNotificationsClick = onNavigateToHistory,
                        onProfileClick = onNavigateToProfile
                    )

                    CompanionHeroBanner()

                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                        SectionHeader(title = "Clinical Tools")
                        AdaptiveClinicalToolsGrid(tools = tools)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                        SectionHeader(
                            title = "Patient Workspace",
                            actionLabel = "View all",
                            onActionClick = onNavigateToPatients
                        )
                        val featuredPatient = patients.firstOrNull()
                        if (featuredPatient != null) {
                            DashboardPatientCard(
                                patient = featuredPatient,
                                onClick = { onOpenPatientDetails(featuredPatient.id) }
                            )
                        } else {
                            EmptyPatientWorkspaceCard(onClick = onAddPatientClick)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                        SectionHeader(title = "Quick Access")
                        QuickAccessRow(
                            onAddPatientClick = onAddPatientClick,
                            onHistoryClick = onNavigateToHistory,
                            onDrugLookupClick = onNavigateToDrugDatabase
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.md)) {
                        SectionHeader(
                            title = "Recent Activity",
                            actionLabel = "History",
                            onActionClick = onNavigateToHistory
                        )
                        RecentActivityListCard(
                            items = recentItems,
                            onItemClick = onNavigateToHistory
                        )
                    }

                    ClinicalSafetyBanner()
                }
            }
        }
    }
}

@Composable
private fun DashboardTopHeader(
    userName: String,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val initials = userName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "DR" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(IcuaiPrimary),
            contentAlignment = Alignment.Center
        ) {
            IcuaiSplashEmblem(size = 44.dp)
        }
        Spacer(modifier = Modifier.width(IcuaiSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ICUAI",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = "Good morning, $userName",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onNotificationsClick) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = ICUAITheme.colors.error,
                        contentColor = Color.White
                    ) {
                        Text(text = "3")
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications and recent activity",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        Spacer(modifier = Modifier.width(IcuaiSpacing.xs))
        ProfileAvatar(
            initials = initials,
            size = 40.dp,
            contentDescription = "Open profile",
            onClick = onProfileClick
        )
    }
}

@Composable
private fun CompanionHeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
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
        Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Clinical Decision Support",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Your Critical Care Companion",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "Access clinical tools, drug information and intelligent assistance.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f)
            )
        }
    }
}

@Composable
private fun AdaptiveClinicalToolsGrid(tools: List<ClinicalToolItem>) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 720.dp && fontScale < 1.3f -> 4
            maxWidth >= 320.dp && fontScale < 1.4f -> 2
            else -> 1
        }
        val rows = tools.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.itemSpacing)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.itemSpacing)
                ) {
                    rowItems.forEach { item ->
                        DashboardCard(
                            title = item.title,
                            description = item.description,
                            icon = item.icon,
                            accentColor = item.accentColor,
                            accentContainerColor = item.containerColor,
                            onClick = item.onClick,
                            showArrow = false,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardPatientCard(
    patient: SyntheticPatient,
    onClick: () -> Unit
) {
    val extended = ICUAITheme.colors
    val tone = when (patient.acuity) {
        PatientAcuity.CRITICAL -> StatusTone.Error
        PatientAcuity.MONITOR -> StatusTone.Warning
        PatientAcuity.STABLE -> StatusTone.Success
    }
    val iconBg = when (patient.acuity) {
        PatientAcuity.CRITICAL -> extended.errorContainer
        PatientAcuity.MONITOR -> extended.warningContainer
        PatientAcuity.STABLE -> extended.successContainer
    }
    val iconTint = when (patient.acuity) {
        PatientAcuity.CRITICAL -> extended.error
        PatientAcuity.MONITOR -> extended.warning
        PatientAcuity.STABLE -> extended.success
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IcuaiSpacing.cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extended.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(IcuaiSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(IcuaiSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${patient.id} • ${patient.ageYears}y • ${patient.weightFormatted} kg",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(IcuaiSpacing.sm))
            StatusIndicator(
                label = patient.acuity.label,
                tone = tone
            )
        }
    }
}

@Composable
private fun EmptyPatientWorkspaceCard(onClick: () -> Unit) {
    val extended = ICUAITheme.colors
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IcuaiSpacing.cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extended.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(IcuaiSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(IcuaiSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "No patients added yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tap to add a patient record to the workspace.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickAccessRow(
    onAddPatientClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onDrugLookupClick: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        if (maxWidth < 310.dp || fontScale >= 1.45f) {
            Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)) {
                QuickAccessTile(
                    label = "Add Patient",
                    icon = Icons.Outlined.PersonAdd,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onAddPatientClick,
                    modifier = Modifier.fillMaxWidth()
                )
                QuickAccessTile(
                    label = "History",
                    icon = Icons.Outlined.History,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onHistoryClick,
                    modifier = Modifier.fillMaxWidth()
                )
                QuickAccessTile(
                    label = "Drug Lookup",
                    icon = Icons.Rounded.Search,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onDrugLookupClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(IcuaiSpacing.sm)
            ) {
                QuickAccessTile(
                    label = "Add Patient",
                    icon = Icons.Outlined.PersonAdd,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onAddPatientClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                QuickAccessTile(
                    label = "History",
                    icon = Icons.Outlined.History,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onHistoryClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                QuickAccessTile(
                    label = "Drug Lookup",
                    icon = Icons.Rounded.Search,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onDrugLookupClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ICUAITheme.colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = IcuaiSpacing.sm, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentActivityListCard(
    items: List<RecentActivityPreviewItem>,
    onItemClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IcuaiSpacing.cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ICUAITheme.colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (items.isEmpty()) {
                Text(
                    text = "No recent activity yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = IcuaiSpacing.cardPadding, vertical = 16.dp)
                )
            } else {
                items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onItemClick)
                        .padding(horizontal = IcuaiSpacing.cardPadding, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = IcuaiSpacing.cardPadding),
                        thickness = 1.dp,
                        color = ICUAITheme.colors.border
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun ClinicalSafetyBanner() {
    val extended = ICUAITheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IcuaiSpacing.cornerRadius),
        colors = CardDefaults.cardColors(containerColor = extended.warningContainer),
        border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(IcuaiSpacing.cardPadding),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = extended.warning,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(IcuaiSpacing.md))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Clinical Safety Notice: ")
                    }
                    append("Verify all clinical decisions against approved institutional protocols.")
                },
                style = MaterialTheme.typography.bodySmall,
                color = extended.onWarningContainer
            )
        }
    }
}
