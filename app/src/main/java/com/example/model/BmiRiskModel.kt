package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RiskHealthy
import com.example.ui.theme.RiskObeseClass1
import com.example.ui.theme.RiskObeseClass2
import com.example.ui.theme.RiskObeseClass3
import com.example.ui.theme.RiskOverweight
import com.example.ui.theme.RiskUnderweight
import kotlin.math.pow

enum class UnitSystem {
    METRIC,
    IMPERIAL
}

enum class ClinicalStandard(val label: String, val upperHealthy: Double, val overweightMax: Double, val obese1Max: Double, val obese2Max: Double) {
    WHO_GLOBAL(
        label = "WHO Global",
        upperHealthy = 25.0,
        overweightMax = 30.0,
        obese1Max = 35.0,
        obese2Max = 40.0
    ),
    WHO_ASIA_PACIFIC(
        label = "Asia-Pacific",
        upperHealthy = 23.0,
        overweightMax = 25.0,
        obese1Max = 30.0,
        obese2Max = 35.0
    )
}

enum class BmiCategory(
    val title: String,
    val shortCode: String,
    val accentColor: Color
) {
    UNDERWEIGHT("Underweight", "UW", RiskUnderweight),
    HEALTHY("Healthy Weight", "HW", RiskHealthy),
    OVERWEIGHT("Overweight", "OW", RiskOverweight),
    OBESE_CLASS_1("Obesity Class I", "OB-I", RiskObeseClass1),
    OBESE_CLASS_2("Obesity Class II", "OB-II", RiskObeseClass2),
    OBESE_CLASS_3("Obesity Class III", "OB-III", RiskObeseClass3)
}

enum class SystemDomain(val title: String) {
    CARDIOVASCULAR("Cardiovascular"),
    METABOLIC("Metabolic & Glycemic"),
    MUSCULOSKELETAL("Bones & Joints"),
    RESPIRATORY_IMMUNE("Respiratory & Immune")
}

data class SystemRiskMetric(
    val domain: SystemDomain,
    val severityScore: Float,
    val levelLabel: String,
    val detail: String
)

data class TrajectoryOutlook(
    val ifUnchanged: String,
    val ifRising: String,
    val ifImproving: String
)

data class BmiCaseRiskProfile(
    val category: BmiCategory,
    val rangeLabel: String,
    val overallRiskLabel: String,
    val overallRiskScore: Float,
    val summary: String,
    val systemRisks: List<SystemRiskMetric>,
    val outlook: TrajectoryOutlook,
    val nextSteps: List<String>
)

data class BmiAssessment(
    val bmi: Double,
    val bmiPrime: Double,
    val weightKg: Double,
    val heightCm: Double,
    val healthyMinKg: Double,
    val healthyMaxKg: Double,
    val weightDeltaToHealthyKg: Double,
    val thresholdNote: String,
    val riskProfile: BmiCaseRiskProfile
)

object BmiRiskEngine {

    fun imperialHeightToCm(feet: Int, inches: Double): Double {
        val totalInches = (feet * 12.0) + inches
        return totalInches * 2.54
    }

    fun cmToFeetAndInches(cm: Double): Pair<Int, Double> {
        val totalInches = cm / 2.54
        val feet = (totalInches / 12.0).toInt()
        val inches = totalInches - (feet * 12.0)
        return feet to inches
    }

    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237

    fun kgToLbs(kg: Double): Double = kg / 0.45359237

    fun classify(bmi: Double, standard: ClinicalStandard): BmiCategory {
        return when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi < standard.upperHealthy -> BmiCategory.HEALTHY
            bmi < standard.overweightMax -> BmiCategory.OVERWEIGHT
            bmi < standard.obese1Max -> BmiCategory.OBESE_CLASS_1
            bmi < standard.obese2Max -> BmiCategory.OBESE_CLASS_2
            else -> BmiCategory.OBESE_CLASS_3
        }
    }

    fun rangeLabelFor(category: BmiCategory, standard: ClinicalStandard): String {
        val uh = format1(standard.upperHealthy - 0.1)
        val om = format1(standard.overweightMax - 0.1)
        val o1 = format1(standard.obese1Max - 0.1)
        val o2 = format1(standard.obese2Max - 0.1)
        return when (category) {
            BmiCategory.UNDERWEIGHT -> "< 18.5 kg/m²"
            BmiCategory.HEALTHY -> "18.5 – $uh kg/m²"
            BmiCategory.OVERWEIGHT -> "${format1(standard.upperHealthy)} – $om kg/m²"
            BmiCategory.OBESE_CLASS_1 -> "${format1(standard.overweightMax)} – $o1 kg/m²"
            BmiCategory.OBESE_CLASS_2 -> "${format1(standard.obese1Max)} – $o2 kg/m²"
            BmiCategory.OBESE_CLASS_3 -> "≥ ${format1(standard.obese2Max)} kg/m²"
        }
    }

    fun evaluate(
        heightCm: Double,
        weightKg: Double,
        standard: ClinicalStandard
    ): BmiAssessment {
        val safeHeightCm = heightCm.coerceIn(50.0, 260.0)
        val safeWeightKg = weightKg.coerceIn(15.0, 350.0)
        val heightM = safeHeightCm / 100.0
        val bmi = safeWeightKg / heightM.pow(2.0)
        val healthyMinKg = 18.5 * heightM.pow(2.0)
        val healthyMaxKg = (standard.upperHealthy - 0.05) * heightM.pow(2.0)

        val deltaKg = when {
            safeWeightKg < healthyMinKg -> healthyMinKg - safeWeightKg // positive means gain needed
            safeWeightKg > healthyMaxKg -> healthyMaxKg - safeWeightKg // negative means loss needed
            else -> 0.0
        }

        val category = classify(bmi, standard)
        val profile = getProfile(category, standard)
        val thresholdNote = buildThresholdNote(bmi, category, standard)

        return BmiAssessment(
            bmi = bmi,
            bmiPrime = bmi / standard.upperHealthy,
            weightKg = safeWeightKg,
            heightCm = safeHeightCm,
            healthyMinKg = healthyMinKg,
            healthyMaxKg = healthyMaxKg,
            weightDeltaToHealthyKg = deltaKg,
            thresholdNote = thresholdNote,
            riskProfile = profile
        )
    }

    fun getAllProfiles(standard: ClinicalStandard): List<BmiCaseRiskProfile> =
        BmiCategory.entries.map { getProfile(it, standard) }

    fun getProfile(category: BmiCategory, standard: ClinicalStandard): BmiCaseRiskProfile {
        val range = rangeLabelFor(category, standard)
        return when (category) {
            BmiCategory.UNDERWEIGHT -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "Elevated Nutritional Risk",
                overallRiskScore = 0.48f,
                summary = "Low body mass reserves can impair immune resilience, hormone regulation, and bone mineral density over time.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.35f,
                        levelLabel = "Mild–Moderate",
                        detail = "Risk of orthostatic hypotension, slower recovery from exertion, and electrolyte imbalance."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.42f,
                        levelLabel = "Moderate",
                        detail = "Reduced glycogen and lean mass reserves; higher susceptibility to thyroid or micronutrient deficits."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.72f,
                        levelLabel = "High",
                        detail = "Accelerated loss of bone mineral density (osteopenia/osteoporosis) and reduced muscle mass."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.64f,
                        levelLabel = "Elevated",
                        detail = "Weakened cell-mediated immunity, slower wound healing, and higher vulnerability to infections."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "Sustained underweight status gradually lowers bone density and lean muscle strength, increasing fracture and fatigue risk.",
                    ifRising = "Further weight loss below 16.5 kg/m² can trigger severe malnutrition, cardiac arrhythmia, and endocrine disruption.",
                    ifImproving = "Gaining nutrient-dense lean mass toward 18.5–21.5 kg/m² restores energy, bone mineralization, and immune defense."
                ),
                nextSteps = listOf(
                    "Schedule a baseline check for iron, vitamin D, B12, and thyroid function.",
                    "Prioritize energy-dense whole foods (protein, healthy fats, complex carbs) across 4–5 small meals.",
                    "Add progressive resistance training 2–3× weekly to build lean muscle rather than fat alone."
                )
            )

            BmiCategory.HEALTHY -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "Minimal Baseline Risk",
                overallRiskScore = 0.14f,
                summary = "Statistically lowest all-cause mortality and baseline cardiometabolic strain when paired with regular physical activity.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.15f,
                        levelLabel = "Baseline",
                        detail = "Optimal resting blood pressure and arterial elasticity profile for most adults."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.14f,
                        levelLabel = "Baseline",
                        detail = "Balanced insulin sensitivity and hepatic lipid turnover; lowest baseline diabetes risk."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.16f,
                        levelLabel = "Baseline",
                        detail = "Healthy mechanical load on knees, hips, and lumbar spine during daily movement."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.12f,
                        levelLabel = "Baseline",
                        detail = "Unrestricted diaphragmatic mechanics and efficient nocturnal oxygenation."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "Maintaining this range alongside 150+ min/week of activity preserves long-term cardiometabolic resilience.",
                    ifRising = "Gradual drift above ${format1(standard.upperHealthy)} kg/m² begins elevating visceral fat and insulin resistance over 3–5 years.",
                    ifImproving = "Focus on body composition (waist-to-height ratio < 0.5 and muscle strength) rather than lowering scale weight."
                ),
                nextSteps = listOf(
                    "Maintain routine annual wellness blood pressure and lipid checks.",
                    "Track waist circumference (< half your height) as an added indicator of metabolic health.",
                    "Sustain balanced resistance + aerobic movement 3–5 days per week."
                )
            )

            BmiCategory.OVERWEIGHT -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "Moderate Health Risk",
                overallRiskScore = 0.44f,
                summary = "Early-stage adipose accumulation raises the likelihood of elevated blood pressure, prediabetes, and joint stress.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.48f,
                        levelLabel = "Moderate",
                        detail = "Higher incidence of borderline hypertension and elevated LDL/triglyceride ratios."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.52f,
                        levelLabel = "Moderate",
                        detail = "Early insulin resistance and increased risk of progressing toward prediabetes or fatty liver."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.38f,
                        levelLabel = "Mild–Moderate",
                        detail = "Extra compressive load on knee cartilage and lower back during prolonged standing."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.32f,
                        levelLabel = "Mild",
                        detail = "Increased likelihood of mild snoring or reduced aerobic recovery ceiling."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "Without active nutrition and movement habits, adults in this range show a higher 5-year probability of crossing into Obesity Class I.",
                    ifRising = "Crossing ${format1(standard.overweightMax)} kg/m² sharply accelerates hypertension, HbA1c elevation, and sleep apnea incidence.",
                    ifImproving = "Even a 5% body weight reduction meaningfully lowers systolic blood pressure and improves insulin sensitivity."
                ),
                nextSteps = listOf(
                    "Screen fasting glucose / HbA1c, blood pressure, and lipid panel at your next checkup.",
                    "Aim for a sustainable 300–450 kcal/day energy deficit focused on high fiber and lean protein.",
                    "Accumulate 7,500–10,000 daily steps plus 2 days of strength training."
                )
            )

            BmiCategory.OBESE_CLASS_1 -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "High Health Risk",
                overallRiskScore = 0.67f,
                summary = "Clinically significant elevation in risk for Type 2 diabetes, hypertension, dyslipidemia, and degenerative joint wear.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.68f,
                        levelLabel = "High",
                        detail = "Markedly increased risk of stage 1–2 hypertension, arterial stiffness, and coronary strain."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.74f,
                        levelLabel = "High",
                        detail = "Strong association with Type 2 diabetes onset and metabolic dysfunction-associated steatotic liver disease."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.62f,
                        levelLabel = "Elevated",
                        detail = "Substantial mechanical stress accelerating knee/hip osteoarthritis and plantar strain."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.56f,
                        levelLabel = "Moderate–High",
                        detail = "Elevated risk of obstructive sleep apnea and exertional dyspnea."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "Sustained Class I obesity carries high cumulative 5–10 year risk for chronic metabolic and vascular medication requirements.",
                    ifRising = "Advancing past ${format1(standard.obese1Max)} kg/m² compounds sleep apnea, severe joint degeneration, and cardiac remodeling.",
                    ifImproving = "Reducing weight by 5–10% can reverse early prediabetes, lower triglycerides, and relieve knee load by 20–40%."
                ),
                nextSteps = listOf(
                    "Partner with a primary care clinician for a structured cardiometabolic panel (HbA1c, lipids, liver enzymes).",
                    "Focus on low-impact joint-friendly cardio (cycling, swimming, brisk walking) and protein-anchored meals.",
                    "Evaluate sleep quality if daytime fatigue or snoring occurs."
                )
            )

            BmiCategory.OBESE_CLASS_2 -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "Very High Health Risk",
                overallRiskScore = 0.83f,
                summary = "Pronounced multi-system strain with high probability of comorbid hypertension, diabetes, sleep apnea, and mobility limitation.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.84f,
                        levelLabel = "Very High",
                        detail = "Substantially elevated risk of left ventricular hypertrophy, atrial fibrillation, and vascular events."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.88f,
                        levelLabel = "Very High",
                        detail = "High likelihood of insulin-resistant Type 2 diabetes, chronic systemic inflammation, and fatty liver."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.79f,
                        levelLabel = "High",
                        detail = "Chronic load on lumbar discs, hips, and knees leading to progressive mobility reduction."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.76f,
                        levelLabel = "High",
                        detail = "High prevalence of obstructive sleep apnea and reduced functional residual lung capacity."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "High risk of compounding comorbidities requiring multi-drug management and progressive exercise intolerance.",
                    ifRising = "Crossing ${format1(standard.obese2Max)} kg/m² enters Class III severity with critical cardiopulmonary and mobility risk.",
                    ifImproving = "Stepping down into Class I or Overweight yields dramatic drops in blood pressure, sleep apnea severity, and glycemic load."
                ),
                nextSteps = listOf(
                    "Seek a medical weight-management evaluation (nutrition therapy, behavioral support, and clinical options).",
                    "Monitor blood pressure at home weekly and complete sleep apnea screening if symptomatic.",
                    "Start gentle, non-impact movement (water aerobics, recumbent cycling, seated strength work)."
                )
            )

            BmiCategory.OBESE_CLASS_3 -> BmiCaseRiskProfile(
                category = category,
                rangeLabel = range,
                overallRiskLabel = "Severe / Critical Risk",
                overallRiskScore = 0.96f,
                summary = "Severe systemic workload on heart, lungs, metabolism, and joints requiring proactive physician-guided intervention.",
                systemRisks = listOf(
                    SystemRiskMetric(
                        domain = SystemDomain.CARDIOVASCULAR,
                        severityScore = 0.95f,
                        levelLabel = "Severe",
                        detail = "High risk of heart failure, severe hypertension, venous thromboembolism, and coronary disease."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.METABOLIC,
                        severityScore = 0.96f,
                        levelLabel = "Severe",
                        detail = "Markedly elevated risk of poorly controlled Type 2 diabetes, steatohepatitis, and renal stress."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.MUSCULOSKELETAL,
                        severityScore = 0.92f,
                        levelLabel = "Severe",
                        detail = "Severe joint degeneration, chronic back pain, and high functional mobility impairment."
                    ),
                    SystemRiskMetric(
                        domain = SystemDomain.RESPIRATORY_IMMUNE,
                        severityScore = 0.90f,
                        levelLabel = "Severe",
                        detail = "Elevated risk of obesity hypoventilation syndrome, severe sleep apnea, and impaired recovery."
                    )
                ),
                outlook = TrajectoryOutlook(
                    ifUnchanged = "Continued severe cardiopulmonary and metabolic strain that substantially shortens healthspan without medical support.",
                    ifRising = "Further increases intensify hypoventilation, cardiac decompensation, and acute mobility loss.",
                    ifImproving = "Clinically supervised 10–15%+ weight reduction produces transformative reductions in mortality risk, A1C, and joint pain."
                ),
                nextSteps = listOf(
                    "Consult a physician or multidisciplinary metabolic clinic promptly for a tailored care plan.",
                    "Screen proactively for sleep apnea, blood pressure, cardiac function, and HbA1c.",
                    "Discuss structured medical nutrition, pharmacotherapy, or bariatric options alongside safe physical therapy."
                )
            )
        }
    }

    private fun buildThresholdNote(
        bmi: Double,
        category: BmiCategory,
        standard: ClinicalStandard
    ): String {
        return when (category) {
            BmiCategory.UNDERWEIGHT -> {
                val gap = 18.5 - bmi
                "${format1(gap)} BMI units below the Healthy threshold (18.5)"
            }
            BmiCategory.HEALTHY -> {
                val upperGap = standard.upperHealthy - bmi
                "${format1(upperGap)} BMI units below the ${BmiCategory.OVERWEIGHT.title} threshold (${format1(standard.upperHealthy)})"
            }
            BmiCategory.OVERWEIGHT -> {
                val upperGap = standard.overweightMax - bmi
                "${format1(upperGap)} BMI units below Obesity Class I (${format1(standard.overweightMax)})"
            }
            BmiCategory.OBESE_CLASS_1 -> {
                val upperGap = standard.obese1Max - bmi
                "${format1(upperGap)} BMI units below Obesity Class II (${format1(standard.obese1Max)})"
            }
            BmiCategory.OBESE_CLASS_2 -> {
                val upperGap = standard.obese2Max - bmi
                "${format1(upperGap)} BMI units below Obesity Class III (${format1(standard.obese2Max)})"
            }
            BmiCategory.OBESE_CLASS_3 -> {
                val excess = bmi - standard.obese2Max
                "${format1(excess)} BMI units above the Class III threshold (${format1(standard.obese2Max)})"
            }
        }
    }

    private fun format1(value: Double): String = String.format(java.util.Locale.US, "%.1f", value)
}
