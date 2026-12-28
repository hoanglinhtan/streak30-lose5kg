package com.streak30.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.streak30.app.data.ChallengeRepository
import com.streak30.app.domain.StreakCalculator
import com.streak30.app.notification.ReminderNotificationHelper
import java.time.LocalDate

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = ChallengeRepository(applicationContext)
        val stored = repo.getSnapshot()
        val profile = stored.profile

        if (!profile.reminderEnabled) {
            return Result.success()
        }

        val today = LocalDate.now()
        val todayLog = stored.logsByDate[today]
        val summary = StreakCalculator.summarize(profile, stored.logsByDate, today)

        // Only remind if today's 4 tasks are not yet completed
        if (todayLog?.isCompleted != true) {
            ReminderNotificationHelper.showDailyReminder(
                context = applicationContext,
                dayNumber = summary.currentDayNumber,
                currentStreak = summary.currentStreak,
                completedTasksCount = todayLog?.completedCount ?: 0
            )
        }

        // Schedule tomorrow's reminder at the same preferred time
        ReminderScheduler.scheduleNextReminder(
            context = applicationContext,
            hour = profile.reminderHour,
            minute = profile.reminderMinute,
            forceNextDay = true
        )

        return Result.success()
    }
}
