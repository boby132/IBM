package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.RiskModelScreen
import com.example.ui.theme.VitalBmiTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.BmiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitalBmiTheme {
                VitalBmiApp()
            }
        }
    }
}

@Composable
fun VitalBmiApp(
    viewModel: BmiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = uiState.selectedDestination == AppDestination.CALCULATOR,
                            onClick = { viewModel.selectDestination(AppDestination.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedDestination == AppDestination.CALCULATOR) {
                                        Icons.Rounded.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_calculator)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_calculator)) },
                            modifier = Modifier.testTag("nav_calculator")
                        )
                        NavigationBarItem(
                            selected = uiState.selectedDestination == AppDestination.RISK_MODEL,
                            onClick = { viewModel.selectDestination(AppDestination.RISK_MODEL) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedDestination == AppDestination.RISK_MODEL) {
                                        Icons.Rounded.Analytics
                                    } else {
                                        Icons.Outlined.Analytics
                                    },
                                    contentDescription = stringResource(R.string.nav_risk_model)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_risk_model)) },
                            modifier = Modifier.testTag("nav_risk_model")
                        )
                    }
                }
            }
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            val screenPadding = if (useRail) {
                PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                )
            } else {
                innerPadding
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                            start = innerPadding.calculateStartPadding(layoutDirection)
                        )
                    ) {
                        NavigationRailItem(
                            selected = uiState.selectedDestination == AppDestination.CALCULATOR,
                            onClick = { viewModel.selectDestination(AppDestination.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedDestination == AppDestination.CALCULATOR) {
                                        Icons.Rounded.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_calculator)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_calculator)) },
                            modifier = Modifier.testTag("nav_calculator")
                        )
                        NavigationRailItem(
                            selected = uiState.selectedDestination == AppDestination.RISK_MODEL,
                            onClick = { viewModel.selectDestination(AppDestination.RISK_MODEL) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedDestination == AppDestination.RISK_MODEL) {
                                        Icons.Rounded.Analytics
                                    } else {
                                        Icons.Outlined.Analytics
                                    },
                                    contentDescription = stringResource(R.string.nav_risk_model)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_risk_model)) },
                            modifier = Modifier.testTag("nav_risk_model")
                        )
                    }
                }

                when (uiState.selectedDestination) {
                    AppDestination.CALCULATOR -> CalculatorScreen(
                        uiState = uiState,
                        onUnitSystemChange = viewModel::setUnitSystem,
                        onClinicalStandardChange = viewModel::setClinicalStandard,
                        onHeightSliderChange = viewModel::onHeightSliderChange,
                        onWeightSliderChange = viewModel::onWeightSliderChange,
                        onMetricHeightChange = viewModel::onMetricHeightTextChange,
                        onMetricWeightChange = viewModel::onMetricWeightTextChange,
                        onFeetChange = viewModel::onFeetTextChange,
                        onInchesChange = viewModel::onInchesTextChange,
                        onImperialWeightChange = viewModel::onImperialWeightTextChange,
                        onResetDefaults = viewModel::resetDefaults,
                        onExploreAllCases = { viewModel.selectDestination(AppDestination.RISK_MODEL) },
                        contentPadding = screenPadding
                    )

                    AppDestination.RISK_MODEL -> RiskModelScreen(
                        uiState = uiState,
                        onSelectCategory = viewModel::selectModelCategory,
                        onNavigateBack = { viewModel.selectDestination(AppDestination.CALCULATOR) },
                        contentPadding = screenPadding
                    )
                }
            }
        }
    }
}
