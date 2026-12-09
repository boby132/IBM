package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BmiCategory
import com.example.model.ClinicalStandard
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BmiArcGauge(
    bmi: Double,
    category: BmiCategory,
    standard: ClinicalStandard,
    modifier: Modifier = Modifier
) {
    val minBmi = 12.0
    val maxBmi = 45.0
    val normalizedTarget = ((bmi - minBmi) / (maxBmi - minBmi)).toFloat().coerceIn(0f, 1f)

    val animatedFraction by animateFloatAsState(
        targetValue = normalizedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bmiGaugeFraction"
    )
    val animatedAccent by animateColorAsState(
        targetValue = category.accentColor,
        label = "bmiAccentColor"
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val trackBgColor = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)

    // Thresholds mapped onto [12.0 .. 45.0]
    val boundaries = listOf(
        12.0,
        18.5,
        standard.upperHealthy,
        standard.overweightMax,
        standard.obese1Max,
        standard.obese2Max,
        45.0
    )
    val colors = listOf(
        BmiCategory.UNDERWEIGHT.accentColor,
        BmiCategory.HEALTHY.accentColor,
        BmiCategory.OVERWEIGHT.accentColor,
        BmiCategory.OBESE_CLASS_1.accentColor,
        BmiCategory.OBESE_CLASS_2.accentColor,
        BmiCategory.OBESE_CLASS_3.accentColor
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                val strokeWidth = 18.dp.toPx()
                val diameter = minOf(size.width, size.height * 1.82f) - strokeWidth
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset(
                    x = (size.width - diameter) / 2f,
                    y = size.height - diameter / 2f - 10.dp.toPx()
                )
                val center = Offset(
                    x = topLeft.x + diameter / 2f,
                    y = topLeft.y + diameter / 2f
                )
                val radius = diameter / 2f

                // Subtle background track
                drawArc(
                    color = trackBgColor.copy(alpha = 0.35f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth + 6.dp.toPx(), cap = StrokeCap.Round)
                )

                // Segmented clinical spectrum
                val gapDegrees = 2.0f
                for (i in colors.indices) {
                    val startVal = boundaries[i]
                    val endVal = boundaries[i + 1]
                    val fStart = ((startVal - minBmi) / (maxBmi - minBmi)).toFloat().coerceIn(0f, 1f)
                    val fEnd = ((endVal - minBmi) / (maxBmi - minBmi)).toFloat().coerceIn(0f, 1f)
                    val segStartAngle = 180f + fStart * 180f + (if (i == 0) 0f else gapDegrees / 2f)
                    val segSweep = ((fEnd - fStart) * 180f) - (if (i == 0 || i == colors.lastIndex) gapDegrees / 2f else gapDegrees)

                    if (segSweep > 0.5f) {
                        drawArc(
                            color = colors[i],
                            startAngle = segStartAngle,
                            sweepAngle = segSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                }

                // Inner subtle boundary ticks
                for (idx in 1 until boundaries.lastIndex) {
                    val frac = ((boundaries[idx] - minBmi) / (maxBmi - minBmi)).toFloat()
                    val angleRad = ((180f + frac * 180f) * PI / 180.0)
                    val innerR = radius - strokeWidth * 0.85f
                    val outerR = radius - strokeWidth * 0.58f
                    drawLine(
                        color = tickColor,
                        start = Offset(
                            x = center.x + (innerR * cos(angleRad)).toFloat(),
                            y = center.y + (innerR * sin(angleRad)).toFloat()
                        ),
                        end = Offset(
                            x = center.x + (outerR * cos(angleRad)).toFloat(),
                            y = center.y + (outerR * sin(angleRad)).toFloat()
                        ),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Active indicator marker on arc
                val markerAngleRad = ((180f + animatedFraction * 180f) * PI / 180.0)
                val markerCenter = Offset(
                    x = center.x + (radius * cos(markerAngleRad)).toFloat(),
                    y = center.y + (radius * sin(markerAngleRad)).toFloat()
                )
                drawCircle(
                    color = surfaceColor,
                    radius = 12.dp.toPx(),
                    center = markerCenter
                )
                drawCircle(
                    color = animatedAccent,
                    radius = 8.dp.toPx(),
                    center = markerCenter
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", bmi),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "kg/m²",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = animatedAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = animatedAccent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "12",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "18.5",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(Locale.US, "%.0f", standard.upperHealthy),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(Locale.US, "%.0f", standard.overweightMax),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "45+",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RiskSpectrumComparisonChart(
    selectedCategory: BmiCategory,
    currentUserCategory: BmiCategory,
    scores: List<Pair<BmiCategory, Float>>,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
        ) {
            val count = scores.size.coerceAtLeast(1)
            val gap = 10.dp.toPx()
            val barWidth = (size.width - gap * (count - 1)) / count
            val maxBarHeight = size.height - 14.dp.toPx()

            scores.forEachIndexed { index, (cat, score) ->
                val x = index * (barWidth + gap)
                val barHeight = (maxBarHeight * score.coerceIn(0.1f, 1f))
                val y = size.height - barHeight
                val isSelected = cat == selectedCategory
                val isCurrent = cat == currentUserCategory

                // Track backdrop
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.45f),
                    topLeft = Offset(x, 10.dp.toPx()),
                    size = Size(barWidth, size.height - 10.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )

                // Risk bar
                drawRoundRect(
                    color = if (isSelected) cat.accentColor else cat.accentColor.copy(alpha = 0.45f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )

                // Indicator dot for user's current calculated BMI case
                if (isCurrent) {
                    drawCircle(
                        color = onSurface,
                        radius = 4.dp.toPx(),
                        center = Offset(x + barWidth / 2f, 4.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            scores.forEach { (cat, _) ->
                Text(
                    text = cat.shortCode,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (cat == selectedCategory) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (cat == selectedCategory) cat.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
