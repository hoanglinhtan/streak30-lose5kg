package com.streak30.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun calculatesMifflinStJeorForMaleAndAppliesSafeFloorWhenNeeded() {
        val result = CalorieCalculator.calculate(
            weightKg = 70.0,
            heightCm = 170,
            age = 26,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            targetLossKg = 5.0,
            challengeDays = 30
        )
        // BMR = 10*70 + 6.25*170 - 5*26 + 5 = 700 + 1062.5 - 130 + 5 = 1637.5 -> 1638
        assertEquals(1638, result.bmr)
        // TDEE = 1638 * 1.55 = 2538.9 -> 2539
        assertEquals(2539, result.tdee)
        // Daily deficit = 5 * 7700 / 30 = 1283
        assertEquals(1283, result.theoreticalDailyDeficit)
        // Raw target = 2539 - 1283 = 1256 < 1500 safe floor
        assertTrue(result.isFloorApplied)
        assertEquals(CalorieCalculator.SAFE_FLOOR_MALE_KCAL, result.recommendedIntakeKcal)
        assertEquals(244, result.extraActivityBurnNeededKcal)
    }

    @Test
    fun calculatesFemaleWithoutFloorWhenTdeeIsHighEnough() {
        val result = CalorieCalculator.calculate(
            weightKg = 75.0,
            heightCm = 165,
            age = 28,
            gender = Gender.FEMALE,
            activityLevel = ActivityLevel.ACTIVE,
            targetLossKg = 3.0,
            challengeDays = 30
        )
        // BMR = 750 + 1031.25 - 140 - 161 = 1480.25 -> 1480
        assertEquals(1480, result.bmr)
        assertFalse(result.isFloorApplied)
        assertTrue(result.recommendedIntakeKcal > CalorieCalculator.SAFE_FLOOR_FEMALE_KCAL)
        assertEquals(0, result.extraActivityBurnNeededKcal)
    }
}
