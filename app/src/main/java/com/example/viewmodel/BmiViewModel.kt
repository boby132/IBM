package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.BmiAssessment
import com.example.model.BmiCaseRiskProfile
import com.example.model.BmiCategory
import com.example.model.BmiRiskEngine
import com.example.model.ClinicalStandard
import com.example.model.UnitSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import kotlin.math.roundToInt

enum class AppDestination {
    CALCULATOR,
    RISK_MODEL
}

data class BmiUiState(
    val selectedDestination: AppDestination = AppDestination.CALCULATOR,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val clinicalStandard: ClinicalStandard = ClinicalStandard.WHO_GLOBAL,
    // Canonical metric values driving calculation
    val heightCm: Double = 175.0,
    val weightKg: Double = 72.0,
    // Editable text fields so user can type or drag sliders smoothly
    val heightCmInput: String = "175",
    val weightKgInput: String = "72.0",
    val feetInput: String = "5",
    val inchesInput: String = "8.9",
    val weightLbsInput: String = "158.7",
    // Validation errors (null when valid)
    val heightError: String? = null,
    val weightError: String? = null,
    // Live assessment & all 6 case profiles
    val assessment: BmiAssessment = BmiRiskEngine.evaluate(175.0, 72.0, ClinicalStandard.WHO_GLOBAL),
    val allProfiles: List<BmiCaseRiskProfile> = BmiRiskEngine.getAllProfiles(ClinicalStandard.WHO_GLOBAL),
    val selectedModelCategory: BmiCategory = BmiCategory.HEALTHY
)

class BmiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BmiUiState())
    val uiState: StateFlow<BmiUiState> = _uiState.asStateFlow()

    fun selectDestination(destination: AppDestination) {
        _uiState.update { state ->
            state.copy(
                selectedDestination = destination,
                selectedModelCategory = if (destination == AppDestination.RISK_MODEL) {
                    state.assessment.riskProfile.category
                } else {
                    state.selectedModelCategory
                }
            )
        }
    }

    fun selectModelCategory(category: BmiCategory) {
        _uiState.update { it.copy(selectedModelCategory = category) }
    }

    fun setUnitSystem(unitSystem: UnitSystem) {
        _uiState.update { state ->
            if (state.unitSystem == unitSystem) return@update state
            val (ft, inch) = BmiRiskEngine.cmToFeetAndInches(state.heightCm)
            val lbs = BmiRiskEngine.kgToLbs(state.weightKg)
            state.copy(
                unitSystem = unitSystem,
                heightCmInput = state.heightCm.roundToInt().toString(),
                weightKgInput = format1(state.weightKg),
                feetInput = ft.toString(),
                inchesInput = format1(inch),
                weightLbsInput = format1(lbs),
                heightError = null,
                weightError = null
            )
        }
    }

    fun setClinicalStandard(standard: ClinicalStandard) {
        _uiState.update { state ->
            val updated = BmiRiskEngine.evaluate(state.heightCm, state.weightKg, standard)
            state.copy(
                clinicalStandard = standard,
                assessment = updated,
                allProfiles = BmiRiskEngine.getAllProfiles(standard),
                selectedModelCategory = updated.riskProfile.category
            )
        }
    }

    fun onHeightSliderChange(newCm: Float) {
        val cm = newCm.toDouble().coerceIn(100.0, 230.0)
        val (ft, inch) = BmiRiskEngine.cmToFeetAndInches(cm)
        updateMeasurements(
            heightCm = cm,
            weightKg = _uiState.value.weightKg,
            heightCmInput = cm.roundToInt().toString(),
            feetInput = ft.toString(),
            inchesInput = format1(inch),
            heightError = null
        )
    }

    fun onWeightSliderChange(newKg: Float) {
        val kg = newKg.toDouble().coerceIn(30.0, 220.0)
        val lbs = BmiRiskEngine.kgToLbs(kg)
        updateMeasurements(
            heightCm = _uiState.value.heightCm,
            weightKg = kg,
            weightKgInput = format1(kg),
            weightLbsInput = format1(lbs),
            weightError = null
        )
    }

    fun onMetricHeightTextChange(input: String) {
        val cleaned = sanitizeDecimalInput(input, maxLength = 5)
        val parsed = cleaned.toDoubleOrNull()
        if (parsed == null || parsed < 50.0 || parsed > 260.0) {
            _uiState.update {
                it.copy(
                    heightCmInput = cleaned,
                    heightError = "50–260 cm"
                )
            }
        } else {
            val (ft, inch) = BmiRiskEngine.cmToFeetAndInches(parsed)
            updateMeasurements(
                heightCm = parsed,
                weightKg = _uiState.value.weightKg,
                heightCmInput = cleaned,
                feetInput = ft.toString(),
                inchesInput = format1(inch),
                heightError = null
            )
        }
    }

    fun onMetricWeightTextChange(input: String) {
        val cleaned = sanitizeDecimalInput(input, maxLength = 5)
        val parsed = cleaned.toDoubleOrNull()
        if (parsed == null || parsed < 15.0 || parsed > 350.0) {
            _uiState.update {
                it.copy(
                    weightKgInput = cleaned,
                    weightError = "15–350 kg"
                )
            }
        } else {
            val lbs = BmiRiskEngine.kgToLbs(parsed)
            updateMeasurements(
                heightCm = _uiState.value.heightCm,
                weightKg = parsed,
                weightKgInput = cleaned,
                weightLbsInput = format1(lbs),
                weightError = null
            )
        }
    }

    fun onFeetTextChange(input: String) {
        val cleaned = input.filter { it.isDigit() }.take(1)
        val feet = cleaned.toIntOrNull()
        val inches = _uiState.value.inchesInput.toDoubleOrNull() ?: 0.0
        if (feet == null || feet < 2 || feet > 8 || inches < 0.0 || inches >= 12.0) {
            _uiState.update {
                it.copy(
                    feetInput = cleaned,
                    heightError = "2–8 ft, 0–11.9 in"
                )
            }
        } else {
            val cm = BmiRiskEngine.imperialHeightToCm(feet, inches)
            updateMeasurements(
                heightCm = cm,
                weightKg = _uiState.value.weightKg,
                heightCmInput = cm.roundToInt().toString(),
                feetInput = cleaned,
                inchesInput = _uiState.value.inchesInput,
                heightError = null
            )
        }
    }

    fun onInchesTextChange(input: String) {
        val cleaned = sanitizeDecimalInput(input, maxLength = 4)
        val inches = cleaned.toDoubleOrNull()
        val feet = _uiState.value.feetInput.toIntOrNull()
        if (feet == null || feet < 2 || feet > 8 || inches == null || inches < 0.0 || inches >= 12.0) {
            _uiState.update {
                it.copy(
                    inchesInput = cleaned,
                    heightError = "2–8 ft, 0–11.9 in"
                )
            }
        } else {
            val cm = BmiRiskEngine.imperialHeightToCm(feet, inches)
            updateMeasurements(
                heightCm = cm,
                weightKg = _uiState.value.weightKg,
                heightCmInput = cm.roundToInt().toString(),
                feetInput = _uiState.value.feetInput,
                inchesInput = cleaned,
                heightError = null
            )
        }
    }

    fun onImperialWeightTextChange(input: String) {
        val cleaned = sanitizeDecimalInput(input, maxLength = 5)
        val lbs = cleaned.toDoubleOrNull()
        if (lbs == null || lbs < 35.0 || lbs > 770.0) {
            _uiState.update {
                it.copy(
                    weightLbsInput = cleaned,
                    weightError = "35–770 lbs"
                )
            }
        } else {
            val kg = BmiRiskEngine.lbsToKg(lbs)
            updateMeasurements(
                heightCm = _uiState.value.heightCm,
                weightKg = kg,
                weightKgInput = format1(kg),
                weightLbsInput = cleaned,
                weightError = null
            )
        }
    }

    fun resetDefaults() {
        val defaultCm = 175.0
        val defaultKg = 72.0
        val (ft, inch) = BmiRiskEngine.cmToFeetAndInches(defaultCm)
        val lbs = BmiRiskEngine.kgToLbs(defaultKg)
        _uiState.update { state ->
            val assessment = BmiRiskEngine.evaluate(defaultCm, defaultKg, state.clinicalStandard)
            state.copy(
                heightCm = defaultCm,
                weightKg = defaultKg,
                heightCmInput = "175",
                weightKgInput = "72.0",
                feetInput = ft.toString(),
                inchesInput = format1(inch),
                weightLbsInput = format1(lbs),
                heightError = null,
                weightError = null,
                assessment = assessment,
                selectedModelCategory = assessment.riskProfile.category
            )
        }
    }

    private fun updateMeasurements(
        heightCm: Double,
        weightKg: Double,
        heightCmInput: String = _uiState.value.heightCmInput,
        weightKgInput: String = _uiState.value.weightKgInput,
        feetInput: String = _uiState.value.feetInput,
        inchesInput: String = _uiState.value.inchesInput,
        weightLbsInput: String = _uiState.value.weightLbsInput,
        heightError: String? = _uiState.value.heightError,
        weightError: String? = _uiState.value.weightError
    ) {
        _uiState.update { state ->
            val assessment = BmiRiskEngine.evaluate(heightCm, weightKg, state.clinicalStandard)
            state.copy(
                heightCm = heightCm,
                weightKg = weightKg,
                heightCmInput = heightCmInput,
                weightKgInput = weightKgInput,
                feetInput = feetInput,
                inchesInput = inchesInput,
                weightLbsInput = weightLbsInput,
                heightError = heightError,
                weightError = weightError,
                assessment = assessment,
                selectedModelCategory = assessment.riskProfile.category
            )
        }
    }

    private fun sanitizeDecimalInput(raw: String, maxLength: Int): String {
        var dotSeen = false
        return buildString {
            for (ch in raw) {
                if (ch.isDigit()) {
                    append(ch)
                } else if (ch == '.' && !dotSeen) {
                    dotSeen = true
                    append(ch)
                }
                if (length >= maxLength) break
            }
        }
    }

    private fun format1(value: Double): String = String.format(Locale.US, "%.1f", value)
}
