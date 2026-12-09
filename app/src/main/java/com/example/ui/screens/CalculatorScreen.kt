package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BmiRiskEngine
import com.example.model.ClinicalStandard
import com.example.model.UnitSystem
import com.example.ui.components.BmiArcGauge
import com.example.ui.components.RiskModelDetailSection
import com.example.viewmodel.BmiUiState
import java.util.Locale
import kotlin.math.abs

@Composable
fun CalculatorScreen(
    uiState: BmiUiState,
    onUnitSystemChange: (UnitSystem) -> Unit,
    onClinicalStandardChange: (ClinicalStandard) -> Unit,
    onHeightSliderChange: (Float) -> Unit,
    onWeightSliderChange: (Float) -> Unit,
    onMetricHeightChange: (String) -> Unit,
    onMetricWeightChange: (String) -> Unit,
    onFeetChange: (String) -> Unit,
    onInchesChange: (String) -> Unit,
    onImperialWeightChange: (String) -> Unit,
    onResetDefaults: () -> Unit,
    onExploreAllCases: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeaderBar(
                        standard = uiState.clinicalStandard,
                        onStandardChange = onClinicalStandardChange,
                        onResetDefaults = onResetDefaults
                    )
                    ResultHeroCard(uiState = uiState)
                    MeasurementsInputCard(
                        uiState = uiState,
                        onUnitSystemChange = onUnitSystemChange,
                        onHeightSliderChange = onHeightSliderChange,
                        onWeightSliderChange = onWeightSliderChange,
                        onMetricHeightChange = onMetricHeightChange,
                        onMetricWeightChange = onMetricWeightChange,
                        onFeetChange = onFeetChange,
                        onInchesChange = onInchesChange,
                        onImperialWeightChange = onImperialWeightChange
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RiskModelDetailSection(
                        profile = uiState.assessment.riskProfile,
                        isCurrentCase = true,
                        thresholdNote = uiState.assessment.thresholdNote
                    )
                    ExploreRiskModelButton(onClick = onExploreAllCases)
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
                    HeaderBar(
                        standard = uiState.clinicalStandard,
                        onStandardChange = onClinicalStandardChange,
                        onResetDefaults = onResetDefaults
                    )
                    ResultHeroCard(uiState = uiState)
                    MeasurementsInputCard(
                        uiState = uiState,
                        onUnitSystemChange = onUnitSystemChange,
                        onHeightSliderChange = onHeightSliderChange,
                        onWeightSliderChange = onWeightSliderChange,
                        onMetricHeightChange = onMetricHeightChange,
                        onMetricWeightChange = onMetricWeightChange,
                        onFeetChange = onFeetChange,
                        onInchesChange = onInchesChange,
                        onImperialWeightChange = onImperialWeightChange
                    )
                    RiskModelDetailSection(
                        profile = uiState.assessment.riskProfile,
                        isCurrentCase = true,
                        thresholdNote = uiState.assessment.thresholdNote
                    )
                    ExploreRiskModelButton(onClick = onExploreAllCases)
                    ClinicalDisclaimer()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun HeaderBar(
    standard: ClinicalStandard,
    onStandardChange: (ClinicalStandard) -> Unit,
    onResetDefaults: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val nextStandard = if (standard == ClinicalStandard.WHO_GLOBAL) {
                ClinicalStandard.WHO_ASIA_PACIFIC
            } else {
                ClinicalStandard.WHO_GLOBAL
            }
            Surface(
                onClick = { onStandardChange(nextStandard) },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("standard_toggle_button")
            ) {
                Text(
                    text = standard.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            IconButton(
                onClick = onResetDefaults,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.label_reset_defaults),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResultHeroCard(uiState: BmiUiState) {
    val assessment = uiState.assessment
    val accent = assessment.riskProfile.category.accentColor
    val surface = MaterialTheme.colorScheme.surface

    val healthyMinDisplay = if (uiState.unitSystem == UnitSystem.METRIC) {
        String.format(Locale.US, "%.1f", assessment.healthyMinKg)
    } else {
        String.format(Locale.US, "%.1f", BmiRiskEngine.kgToLbs(assessment.healthyMinKg))
    }
    val healthyMaxDisplay = if (uiState.unitSystem == UnitSystem.METRIC) {
        String.format(Locale.US, "%.1f kg", assessment.healthyMaxKg)
    } else {
        String.format(Locale.US, "%.1f lbs", BmiRiskEngine.kgToLbs(assessment.healthyMaxKg))
    }

    val deltaText = when {
        abs(assessment.weightDeltaToHealthyKg) < 0.1 -> "Inside healthy range"
        assessment.weightDeltaToHealthyKg > 0 -> {
            val amount = if (uiState.unitSystem == UnitSystem.METRIC) {
                "${String.format(Locale.US, "%.1f", assessment.weightDeltaToHealthyKg)} kg"
            } else {
                "${String.format(Locale.US, "%.1f", BmiRiskEngine.kgToLbs(assessment.weightDeltaToHealthyKg))} lbs"
            }
            "+$amount to reach healthy range"
        }
        else -> {
            val loss = abs(assessment.weightDeltaToHealthyKg)
            val amount = if (uiState.unitSystem == UnitSystem.METRIC) {
                "${String.format(Locale.US, "%.1f", loss)} kg"
            } else {
                "${String.format(Locale.US, "%.1f", BmiRiskEngine.kgToLbs(loss))} lbs"
            }
            "-$amount to reach healthy range"
        }
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.08f),
                            surface
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_bmi_result),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                BmiArcGauge(
                    bmi = assessment.bmi,
                    category = assessment.riskProfile.category,
                    standard = uiState.clinicalStandard
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = stringResource(R.string.label_healthy_range),
                        value = "$healthyMinDisplay – $healthyMaxDisplay",
                        subtitle = deltaText,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = stringResource(R.string.label_bmi_prime),
                        value = String.format(Locale.US, "%.2f", assessment.bmiPrime),
                        subtitle = assessment.riskProfile.overallRiskLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MeasurementsInputCard(
    uiState: BmiUiState,
    onUnitSystemChange: (UnitSystem) -> Unit,
    onHeightSliderChange: (Float) -> Unit,
    onWeightSliderChange: (Float) -> Unit,
    onMetricHeightChange: (String) -> Unit,
    onMetricWeightChange: (String) -> Unit,
    onFeetChange: (String) -> Unit,
    onInchesChange: (String) -> Unit,
    onImperialWeightChange: (String) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_measurements),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = uiState.unitSystem == UnitSystem.METRIC,
                    onClick = { onUnitSystemChange(UnitSystem.METRIC) },
                    label = { Text(stringResource(R.string.unit_metric)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("unit_metric_chip")
                )
                FilterChip(
                    selected = uiState.unitSystem == UnitSystem.IMPERIAL,
                    onClick = { onUnitSystemChange(UnitSystem.IMPERIAL) },
                    label = { Text(stringResource(R.string.unit_imperial)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("unit_imperial_chip")
                )
            }

            AnimatedContent(
                targetState = uiState.unitSystem,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "unitInputsTransition"
            ) { system ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // HEIGHT BLOCK
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_height),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (system == UnitSystem.METRIC) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StepperIconButton(
                                    icon = Icons.Rounded.Remove,
                                    contentDescription = "Decrease height",
                                    onClick = { onHeightSliderChange((uiState.heightCm - 1.0).toFloat()) },
                                    testTag = "height_decrement"
                                )
                                OutlinedTextField(
                                    value = uiState.heightCmInput,
                                    onValueChange = onMetricHeightChange,
                                    suffix = { Text(stringResource(R.string.label_cm)) },
                                    singleLine = true,
                                    isError = uiState.heightError != null,
                                    supportingText = uiState.heightError?.let { err -> { Text(err) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("height_input")
                                )
                                StepperIconButton(
                                    icon = Icons.Rounded.Add,
                                    contentDescription = "Increase height",
                                    onClick = { onHeightSliderChange((uiState.heightCm + 1.0).toFloat()) },
                                    testTag = "height_increment"
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                OutlinedTextField(
                                    value = uiState.feetInput,
                                    onValueChange = onFeetChange,
                                    suffix = { Text(stringResource(R.string.label_feet)) },
                                    singleLine = true,
                                    isError = uiState.heightError != null,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("feet_input")
                                )
                                OutlinedTextField(
                                    value = uiState.inchesInput,
                                    onValueChange = onInchesChange,
                                    suffix = { Text(stringResource(R.string.label_inches)) },
                                    singleLine = true,
                                    isError = uiState.heightError != null,
                                    supportingText = uiState.heightError?.let { err -> { Text(err) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inches_input")
                                )
                            }
                        }

                        Slider(
                            value = uiState.heightCm.toFloat().coerceIn(100f, 230f),
                            onValueChange = onHeightSliderChange,
                            valueRange = 100f..230f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("height_slider")
                        )
                    }

                    // WEIGHT BLOCK
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonitorWeight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_weight),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StepperIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease weight",
                                onClick = { onWeightSliderChange((uiState.weightKg - 0.5).toFloat()) },
                                testTag = "weight_decrement"
                            )
                            if (system == UnitSystem.METRIC) {
                                OutlinedTextField(
                                    value = uiState.weightKgInput,
                                    onValueChange = onMetricWeightChange,
                                    suffix = { Text(stringResource(R.string.label_kg)) },
                                    singleLine = true,
                                    isError = uiState.weightError != null,
                                    supportingText = uiState.weightError?.let { err -> { Text(err) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("weight_input")
                                )
                            } else {
                                OutlinedTextField(
                                    value = uiState.weightLbsInput,
                                    onValueChange = onImperialWeightChange,
                                    suffix = { Text(stringResource(R.string.label_lbs)) },
                                    singleLine = true,
                                    isError = uiState.weightError != null,
                                    supportingText = uiState.weightError?.let { err -> { Text(err) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("weight_input")
                                )
                            }
                            StepperIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase weight",
                                onClick = { onWeightSliderChange((uiState.weightKg + 0.5).toFloat()) },
                                testTag = "weight_increment"
                            )
                        }

                        Slider(
                            value = uiState.weightKg.toFloat().coerceIn(30f, 220f),
                            onValueChange = onWeightSliderChange,
                            valueRange = 30f..220f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.secondary,
                                activeTrackColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weight_slider")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

@Composable
private fun ExploreRiskModelButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("explore_risk_model_button")
    ) {
        Text(
            text = "Compare All 6 Cases in Risk Model",
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ClinicalDisclaimer(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Text(
            text = stringResource(R.string.disclaimer_clinical),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp)
        )
    }
}
