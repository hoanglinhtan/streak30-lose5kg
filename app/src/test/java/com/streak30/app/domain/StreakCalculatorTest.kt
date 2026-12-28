package com.streak30.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val startDate = LocalDate.of(2026, 12, 1)
    private val profile = UserProfile(
        startDate = startDate,
        startWeightKg = 70.0,
        targetLossKg = 5.0
    )
    private val allTasks = DailyTask.entries.toSet()

    @Test
    fun calculatesActiveStreakAndBestStreakAcross30Days() {
        val today = startDate.plusDays(6) // Day 7
        val logs = mapOf(
            startDate to DailyLog(startDate, allTasks, 69.8),
            startDate.plusDays(1) to DailyLog(startDate.plusDays(1), allTasks, 69.5),
            startDate.plusDays(2) to DailyLog(startDate.plusDays(2), setOf(DailyTask.WATER)), // partial -> breaks streak
            startDate.plusDays(3) to DailyLog(startDate.plusDays(3), allTasks, 69.0),
            startDate.plusDays(4) to DailyLog(startDate.plusDays(4), allTasks, 68.7),
            startDate.plusDays(5) to DailyLog(startDate.plusDays(5), allTasks, 68.5)
            // Day 7 (today) not yet completed -> active streak should still count days 4, 5, 6 = 3
        )

        val summary = StreakCalculator.summarize(profile, logs, today)
        assertEquals(7, summary.currentDayNumber)
        assertEquals(3, summary.currentStreak)
        assertEquals(3, summary.bestStreak)
        assertEquals(5, summary.completedDays)
        assertEquals(0, summary.missedDays) // Day 3 was partial, not missed
        assertEquals(68.5, summary.latestWeightKg, 0.01)
        assertEquals(1.5, summary.weightLostKg, 0.01)
        assertEquals(3.5, summary.remainingLossKg, 0.01)
        assertEquals(DayStatus.PARTIAL, summary.challengeDays[2].status)
        assertEquals(DayStatus.TODAY_PENDING, summary.challengeDays[6].status)
        assertEquals(DayStatus.UPCOMING, summary.challengeDays[7].status)
    }

    @Test
    fun countsMissedPastDaysAndUnlocksBadgesCorrectly() {
        val today = startDate.plusDays(9) // Day 10
        val logs = mutableMapOf<LocalDate, DailyLog>()
        // Complete days 1..7 (7-day streak), miss day 8, partial day 9
        for (i in 0 until 7) {
            val d = startDate.plusDays(i.toLong())
            logs[d] = DailyLog(d, allTasks, 70.0 - (i + 1) * 0.4)
        }

        val summary = StreakCalculator.summarize(profile, logs, today)
        assertEquals(7, summary.bestStreak)
        assertEquals(0, summary.currentStreak) // missed day 8 and day 9
        assertEquals(2, summary.missedDays) // day 8 and day 9

        val badges = StreakCalculator.evaluateBadges(summary, profile.targetLossKg)
        val badgeMap = badges.associateBy { it.id }
        assertTrue(badgeMap["first_day"]!!.unlocked)
        assertTrue(badgeMap["streak_3"]!!.unlocked)
        assertTrue(badgeMap["streak_7"]!!.unlocked)
        assertFalse(badgeMap["streak_14"]!!.unlocked)
        assertTrue(badgeMap["lost_1kg"]!!.unlocked)
        assertTrue(badgeMap["lost_half"]!!.unlocked) // lost 2.8 kg >= 2.5 kg
        assertFalse(badgeMap["lost_goal"]!!.unlocked)
    }

    @Test
    fun expectedWeightLineStartsAtStartWeightAndEndsAtGoalWeight() {
        val day1 = StreakCalculator.expectedWeightForDay(70.0, 5.0, 0, 30)
        val day30 = StreakCalculator.expectedWeightForDay(70.0, 5.0, 29, 30)
        assertEquals(70.0, day1, 0.001)
        assertEquals(65.0, day30, 0.001)
    }
}
