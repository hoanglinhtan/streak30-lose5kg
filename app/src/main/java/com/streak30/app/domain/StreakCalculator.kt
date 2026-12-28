package com.streak30.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object StreakCalculator {

    fun summarize(
        profile: UserProfile,
        logsByDate: Map<LocalDate, DailyLog>,
        today: LocalDate = LocalDate.now()
    ): StreakSummary {
        val totalDays = UserProfile.CHALLENGE_DAYS
        val days = (0 until totalDays).map { index ->
            val date = profile.startDate.plusDays(index.toLong())
            val log = logsByDate[date] ?: DailyLog(date = date)
            val status = when {
                log.isCompleted -> DayStatus.COMPLETED
                date.isAfter(today) -> DayStatus.UPCOMING
                date.isEqual(today) -> if (log.completedCount > 0) DayStatus.PARTIAL else DayStatus.TODAY_PENDING
                log.completedCount > 0 -> DayStatus.PARTIAL
                else -> DayStatus.MISSED
            }
            val expectedWeight = expectedWeightForDay(
                startWeightKg = profile.startWeightKg,
                targetLossKg = profile.targetLossKg,
                dayIndex = index,
                totalDays = totalDays
            )
            ChallengeDay(
                dayNumber = index + 1,
                date = date,
                log = log,
                status = status,
                expectedWeightKg = expectedWeight
            )
        }

        val rawDayOffset = ChronoUnit.DAYS.between(profile.startDate, today).toInt()
        val currentDayNumber = (rawDayOffset + 1).coerceIn(1, totalDays)

        // Best streak across the 30-day challenge
        var bestStreak = 0
        var running = 0
        for (day in days) {
            if (day.log.isCompleted) {
                running++
                if (running > bestStreak) bestStreak = running
            } else {
                running = 0
            }
        }

        // Current active streak: if today is completed, count backwards from today;
        // otherwise count backwards from yesterday so user still sees their active streak before evening check-in.
        val endDateForStreak = minOf(today, profile.endDate)
        val todayLog = logsByDate[endDateForStreak]
        var cursor = if (todayLog?.isCompleted == true) {
            endDateForStreak
        } else {
            endDateForStreak.minusDays(1)
        }
        var currentStreak = 0
        while (!cursor.isBefore(profile.startDate) && !cursor.isAfter(profile.endDate)) {
            if (logsByDate[cursor]?.isCompleted == true) {
                currentStreak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }

        val completedDays = days.count { it.log.isCompleted }
        val missedDays = days.count { it.status == DayStatus.MISSED }

        val latestLoggedWeight = days
            .asReversed()
            .firstOrNull { it.log.weightKg != null }
            ?.log
            ?.weightKg
            ?: profile.startWeightKg

        val weightLost = profile.startWeightKg - latestLoggedWeight
        val remainingLoss = (profile.targetLossKg - weightLost).coerceAtLeast(0.0)
        val progressFraction = if (profile.targetLossKg > 0.0) {
            (weightLost / profile.targetLossKg).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }

        return StreakSummary(
            currentDayNumber = currentDayNumber,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            completedDays = completedDays,
            missedDays = missedDays,
            latestWeightKg = latestLoggedWeight,
            weightLostKg = weightLost,
            remainingLossKg = remainingLoss,
            weightProgressFraction = progressFraction,
            challengeDays = days
        )
    }

    fun expectedWeightForDay(
        startWeightKg: Double,
        targetLossKg: Double,
        dayIndex: Int,
        totalDays: Int = UserProfile.CHALLENGE_DAYS
    ): Double {
        if (totalDays <= 1) return startWeightKg - targetLossKg
        val progress = dayIndex.coerceIn(0, totalDays - 1).toDouble() / (totalDays - 1).toDouble()
        return startWeightKg - (targetLossKg * progress)
    }

    fun evaluateBadges(
        summary: StreakSummary,
        targetLossKg: Double = 5.0
    ): List<AchievementBadge> {
        val halfTarget = targetLossKg / 2.0
        return listOf(
            AchievementBadge(
                id = "first_day",
                title = "Khởi đầu mạnh mẽ",
                description = "Hoàn thành 4/4 nhiệm vụ ngày đầu tiên",
                unlocked = summary.completedDays >= 1
            ),
            AchievementBadge(
                id = "streak_3",
                title = "Chuỗi 3 ngày",
                description = "Giữ streak 3 ngày liên tiếp",
                unlocked = summary.bestStreak >= 3
            ),
            AchievementBadge(
                id = "streak_7",
                title = "Tuần lễ vàng",
                description = "Giữ streak 7 ngày liên tiếp",
                unlocked = summary.bestStreak >= 7
            ),
            AchievementBadge(
                id = "streak_14",
                title = "Bền bỉ 14 ngày",
                description = "Giữ streak 14 ngày liên tiếp",
                unlocked = summary.bestStreak >= 14
            ),
            AchievementBadge(
                id = "finish_30",
                title = "Chinh phục 30 ngày",
                description = "Hoàn thành đủ 30/30 ngày thử thách",
                unlocked = summary.completedDays >= UserProfile.CHALLENGE_DAYS
            ),
            AchievementBadge(
                id = "lost_1kg",
                title = "Giảm 1 kg đầu tiên",
                description = "Giảm được ít nhất 1.0 kg so với ngày bắt đầu",
                unlocked = summary.weightLostKg >= 1.0
            ),
            AchievementBadge(
                id = "lost_half",
                title = "Nửa chặng đường",
                description = "Đạt 50% mục tiêu giảm cân (-${String.format("%.1f", halfTarget)} kg)",
                unlocked = summary.weightLostKg >= halfTarget
            ),
            AchievementBadge(
                id = "lost_goal",
                title = "Đạt mục tiêu -${String.format("%.0f", targetLossKg)} kg",
                description = "Cán mốc cân nặng mục tiêu đề ra",
                unlocked = summary.weightLostKg >= targetLossKg
            )
        )
    }
}
