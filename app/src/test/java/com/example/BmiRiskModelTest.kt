package com.example

import com.example.model.BmiCategory
import com.example.model.BmiRiskEngine
import com.example.model.ClinicalStandard
import com.example.model.UnitSystem
import com.example.viewmodel.BmiViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BmiRiskModelTest {

    @Test
    fun `metric bmi calculation and classification across all 6 cases`() {
        val heightCm = 175.0 // 1.75 m -> h^2 = 3.0625

        // Underweight (< 18.5)
        val uw = BmiRiskEngine.evaluate(heightCm, 52.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.UNDERWEIGHT, uw.riskProfile.category)
        assertTrue(uw.weightDeltaToHealthyKg > 0.0)

        // Healthy (18.5 - 24.9)
        val hw = BmiRiskEngine.evaluate(heightCm, 70.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.HEALTHY, hw.riskProfile.category)
        assertEquals(0.0, hw.weightDeltaToHealthyKg, 0.01)

        // Overweight (25.0 - 29.9)
        val ow = BmiRiskEngine.evaluate(heightCm, 82.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.OVERWEIGHT, ow.riskProfile.category)
        assertTrue(ow.weightDeltaToHealthyKg < 0.0)

        // Obesity Class I (30.0 - 34.9)
        val ob1 = BmiRiskEngine.evaluate(heightCm, 98.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.OBESE_CLASS_1, ob1.riskProfile.category)

        // Obesity Class II (35.0 - 39.9)
        val ob2 = BmiRiskEngine.evaluate(heightCm, 115.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.OBESE_CLASS_2, ob2.riskProfile.category)

        // Obesity Class III (>= 40.0)
        val ob3 = BmiRiskEngine.evaluate(heightCm, 130.0, ClinicalStandard.WHO_GLOBAL)
        assertEquals(BmiCategory.OBESE_CLASS_3, ob3.riskProfile.category)
    }

    @Test
    fun `all 6 cases hold complete risk profiles and trajectories`() {
        val profiles = BmiRiskEngine.getAllProfiles(ClinicalStandard.WHO_GLOBAL)
        assertEquals(6, profiles.size)
        profiles.forEach { profile ->
            assertEquals(4, profile.systemRisks.size)
            assertTrue(profile.outlook.ifUnchanged.isNotBlank())
            assertTrue(profile.outlook.ifRising.isNotBlank())
            assertTrue(profile.outlook.ifImproving.isNotBlank())
            assertTrue(profile.nextSteps.size >= 3)
        }
    }

    @Test
    fun `asia pacific standard shifts overweight threshold to 23`() {
        // 170 cm, 70 kg -> BMI ~ 24.22
        val global = BmiRiskEngine.evaluate(170.0, 70.0, ClinicalStandard.WHO_GLOBAL)
        val asia = BmiRiskEngine.evaluate(170.0, 70.0, ClinicalStandard.WHO_ASIA_PACIFIC)
        assertEquals(BmiCategory.HEALTHY, global.riskProfile.category)
        assertEquals(BmiCategory.OVERWEIGHT, asia.riskProfile.category)
    }

    @Test
    fun `viewmodel syncs imperial conversions and validates bounds`() {
        val vm = BmiViewModel()
        vm.setUnitSystem(UnitSystem.IMPERIAL)
        vm.onFeetTextChange("6")
        vm.onInchesTextChange("0")
        vm.onImperialWeightTextChange("180")

        val state = vm.uiState.value
        assertNull(state.heightError)
        assertNull(state.weightError)
        assertEquals(182.88, state.heightCm, 0.2)
        assertEquals(81.65, state.weightKg, 0.2)
        assertEquals(24.4, state.assessment.bmi, 0.2)

        vm.onImperialWeightTextChange("10")
        assertNotNull(vm.uiState.value.weightError)
    }
}
