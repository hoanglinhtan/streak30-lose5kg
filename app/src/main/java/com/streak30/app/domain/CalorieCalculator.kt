package com.streak30.app.domain

import kotlin.math.roundToInt

data class CalorieRecommendation(
    val bmr: Int,
    val tdee: Int,
    val theoreticalDailyDeficit: Int,
    val recommendedIntakeKcal: Int,
    val safeFloorKcal: Int,
    val isFloorApplied: Boolean,
    val extraActivityBurnNeededKcal: Int
)

object CalorieCalculator {
    private const val KCAL_PER_KG_FAT = 7700.0
    const val SAFE_FLOOR_MALE_KCAL = 1500
    const val SAFE_FLOOR_FEMALE_KCAL = 1200

    /**
     * Calculates BMR using the Mifflin-St Jeor equation and TDEE using the activity multiplier,
     * then estimates daily calorie intake for losing [targetLossKg] over [challengeDays] days
     * while enforcing a safe minimum calorie floor.
     */
    fun calculate(
        weightKg: Double,
        heightCm: Int,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel,
        targetLossKg: Double = 5.0,
        challengeDays: Int = UserProfile.CHALLENGE_DAYS
    ): CalorieRecommendation {
        val safeWeight = weightKg.coerceIn(35.0, 250.0)
        val safeHeight = heightCm.coerceIn(120, 230)
        val safeAge = age.coerceIn(15, 90)
        val safeDays = challengeDays.coerceAtLeast(1)

        val genderOffset = when (gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
        }
        val bmr = (10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge + genderOffset).roundToInt()
        val tdee = (bmr * activityLevel.multiplier).roundToInt()

        val dailyDeficit = ((targetLossKg.coerceAtLeast(0.0) * KCAL_PER_KG_FAT) / safeDays).roundToInt()
        val rawTarget = tdee - dailyDeficit
        val safeFloor = when (gender) {
            Gender.MALE -> SAFE_FLOOR_MALE_KCAL
            Gender.FEMALE -> SAFE_FLOOR_FEMALE_KCAL
        }

        val isFloorApplied = rawTarget < safeFloor
        val recommendedIntake = if (isFloorApplied) safeFloor else rawTarget
        val extraActivityBurn = if (isFloorApplied) (safeFloor - rawTarget) else 0

        return CalorieRecommendation(
            bmr = bmr,
            tdee = tdee,
            theoreticalDailyDeficit = dailyDeficit,
            recommendedIntakeKcal = recommendedIntake,
            safeFloorKcal = safeFloor,
            isFloorApplied = isFloorApplied,
            extraActivityBurnNeededKcal = extraActivityBurn
        )
    }
}
