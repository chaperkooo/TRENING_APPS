package pl.szkic.trening.core

import kotlin.math.max
import kotlin.math.roundToInt

/** Body analysis derived from the entered data (the photo part of the analysis is simulated). */
data class BodyAnalysis(
    val bmi: Double,
    val bodyFatPercent: Double,
    val bmr: Double,
    val tdee: Double,
    /** Daily calories adjusted for the goal, rounded to 50. */
    val targetKcal: Int,
    val proteinGrams: Int,
) {
    val bmiNote: String get() = when {
        bmi < 18.5 -> "niedowaga"
        bmi < 25 -> "w normie"
        bmi < 30 -> "nadwaga"
        else -> "otyłość"
    }
    val bodyFatRange: String get() = fmt(max(5.0, bodyFatPercent - 3), 0) + "–" + fmt(bodyFatPercent + 3, 0) + "%"
    val tdeeRounded: Int get() = roundTo50(tdee)
}

fun roundTo50(v: Double): Int = (v / 50).roundToIntHalfUp() * 50

/** JS Math.round semantics (halves go towards +∞). */
fun Double.roundToIntHalfUp(): Int = kotlin.math.floor(this + 0.5).toInt()

fun analyzeBody(p: Profile): BodyAnalysis {
    val w = p.weightKg
    val hm = p.heightCm / 100.0
    val male = p.sex == Sex.M
    val bmi = w / (hm * hm)
    // Deurenberg formula
    val bf = 1.2 * bmi + 0.23 * p.age - 10.8 * (if (male) 1 else 0) - 5.4
    // Mifflin–St Jeor
    val bmr = 10 * w + 6.25 * p.heightCm - 5 * p.age + if (male) 5 else -161
    val tdee = bmr * p.activity.factor
    val kcal = roundTo50(tdee + goalKcalAdjustment(p.goal))
    return BodyAnalysis(bmi, bf, bmr, tdee, kcal, (w * 1.8).roundToInt())
}

fun goalKcalAdjustment(goal: Goal): Int = when (goal) {
    Goal.FAT -> -400
    Goal.MASS -> 250
    Goal.RECOMP -> -150
    else -> 0
}
