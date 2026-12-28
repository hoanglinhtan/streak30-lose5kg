package com.streak30.app.domain

import java.time.LocalDate

enum class DailyTask(
    val title: String,
    val subtitle: String,
    val bitMask: Int
) {
    DIET(
        title = "Ăn đúng mức calo",
        subtitle = "Giữ khẩu phần theo mục tiêu calo ngày",
        bitMask = 1 shl 0
    ),
    WORKOUT(
        title = "Tập luyện / Vận động",
        subtitle = "Ít nhất 30 phút tập hoặc 8.000 bước",
        bitMask = 1 shl 1
    ),
    WATER(
        title = "Uống đủ nước",
        subtitle = "2.0 – 2.5 lít nước lọc trong ngày",
        bitMask = 1 shl 2
    ),
    SLEEP(
        title = "Ngủ đủ giấc",
        subtitle = "7 – 8 tiếng để phục hồi & đốt mỡ tốt",
        bitMask = 1 shl 3
    )
}

enum class Gender(val label: String) {
    MALE("Nam"),
    FEMALE("Nữ")
}

enum class ActivityLevel(
    val label: String,
    val description: String,
    val multiplier: Double
) {
    SEDENTARY("Ít vận động", "Ngồi văn phòng, ít tập thể dục", 1.2),
    LIGHT("Nhẹ nhàng", "Tập nhẹ 1–3 buổi/tuần", 1.375),
    MODERATE("Vừa phải", "Tập 3–5 buổi/tuần", 1.55),
    ACTIVE("Năng động", "Tập nặng 6–7 buổi/tuần", 1.725),
    VERY_ACTIVE("Rất năng động", "Tập cường độ cao hoặc lao động thể lực", 1.9)
}

data class UserProfile(
    val startDate: LocalDate = LocalDate.now(),
    val startWeightKg: Double = 70.0,
    val targetLossKg: Double = 5.0,
    val heightCm: Int = 170,
    val age: Int = 26,
    val gender: Gender = Gender.MALE,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 30
) {
    val goalWeightKg: Double
        get() = (startWeightKg - targetLossKg).coerceAtLeast(35.0)

    val endDate: LocalDate
        get() = startDate.plusDays((CHALLENGE_DAYS - 1).toLong())

    companion object {
        const val CHALLENGE_DAYS = 30
    }
}

data class DailyLog(
    val date: LocalDate,
    val completedTasks: Set<DailyTask> = emptySet(),
    val weightKg: Double? = null
) {
    val completedCount: Int
        get() = completedTasks.size

    val isCompleted: Boolean
        get() = completedTasks.size == DailyTask.entries.size
}

enum class DayStatus {
    COMPLETED,
    PARTIAL,
    MISSED,
    TODAY_PENDING,
    UPCOMING
}

data class ChallengeDay(
    val dayNumber: Int, // 1..30
    val date: LocalDate,
    val log: DailyLog,
    val status: DayStatus,
    val expectedWeightKg: Double
)

data class StreakSummary(
    val currentDayNumber: Int, // 1..30 clamped
    val currentStreak: Int,
    val bestStreak: Int,
    val completedDays: Int,
    val missedDays: Int,
    val latestWeightKg: Double,
    val weightLostKg: Double,
    val remainingLossKg: Double,
    val weightProgressFraction: Float,
    val challengeDays: List<ChallengeDay>
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)
