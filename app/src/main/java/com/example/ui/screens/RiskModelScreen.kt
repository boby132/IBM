package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BmiCaseRiskProfile
import com.example.model.BmiCategory
import com.example.ui.components.RiskModelDetailSection
import com.example.ui.components.RiskSpectrumComparisonChart
import com.example.viewmodel.BmiUiState

@Composable
fun RiskModelScreen(
    uiState: BmiUiState,
    onSelectCategory: (BmiCategory) -> Unit,
    onNavigateBack: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onNavigateBack)

    val currentUserCategory = uiState.assessment.riskProfile.category
    val selectedProfile = uiState.allProfiles.firstOrNull {
        it.category == uiState.selectedModelCategory
    } ?: uiState.assessment.riskProfile
    val isCurrentCase = selectedProfile.category == currentUserCategory

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            // Canonical List-Detail layout on tablets / foldables
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RiskModelHeader()
                    RiskSpectrumCard(
                        uiState = uiState,
                        selectedCategory = selectedProfile.category,
                        currentUserCategory = currentUserCategory
                    )
                    uiState.allProfiles.forEach { profile ->
                        CaseSelectorListCard(
                            profile = profile,
                            isSelected = profile.category == selectedProfile.category,
                            isCurrentUser = profile.category == currentUserCategory,
                            onClick = { onSelectCategory(profile.category) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RiskModelDetailSection(
                        profile = selectedProfile,
                        isCurrentCase = isCurrentCase,
                        thresholdNote = if (isCurrentCase) uiState.assessment.thresholdNote else null
                    )
                    ClinicalDisclaimer()
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RiskModelHeader()
                    RiskSpectrumCard(
                        uiState = uiState,
                        selectedCategory = selectedProfile.category,
                        currentUserCategory = currentUserCategory
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(uiState.allProfiles, key = { it.category.name }) { profile ->
                            CaseSelectorChipCard(
                                profile = profile,
                                isSelected = profile.category == selectedProfile.category,
                                isCurrentUser = profile.category == currentUserCategory,
                                onClick = { onSelectCategory(profile.category) }
                            )
                        }
                    }

                    RiskModelDetailSection(
                        profile = selectedProfile,
                        isCurrentCase = isCurrentCase,
                        thresholdNote = if (isCurrentCase) uiState.assessment.thresholdNote else null
                    )
                    ClinicalDisclaimer()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun RiskModelHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.label_all_cases_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.label_all_cases_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RiskSpectrumCard(
    uiState: BmiUiState,
    selectedCategory: BmiCategory,
    currentUserCategory: BmiCategory
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Risk Trajectory Curve (${uiState.clinicalStandard.label})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "• = You",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            RiskSpectrumComparisonChart(
                selectedCategory = selectedCategory,
                currentUserCategory = currentUserCategory,
                scores = uiState.allProfiles.map { it.category to it.overallRiskScore }
            )
        }
    }
}

@Composable
private fun CaseSelectorChipCard(
    profile: BmiCaseRiskProfile,
    isSelected: Boolean,
    isCurrentUser: Boolean,
    onClick: () -> Unit
) {
    val accent = profile.category.accentColor
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("case_card_${profile.category.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = profile.category.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                )
                if (isCurrentUser) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "YOU",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = profile.rangeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CaseSelectorListCard(
    profile: BmiCaseRiskProfile,
    isSelected: Boolean,
    isCurrentUser: Boolean,
    onClick: () -> Unit
) {
    val accent = profile.category.accentColor
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) accent.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("case_card_${profile.category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = profile.category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                    )
                    if (isCurrentUser) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "YOU",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${profile.rangeLabel} • ${profile.overallRiskLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${(profile.overallRiskScore * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}
