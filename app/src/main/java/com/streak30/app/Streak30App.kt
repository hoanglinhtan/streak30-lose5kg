package com.streak30.app

import android.app.Application
import com.streak30.app.data.ChallengeRepository
import com.streak30.app.notification.ReminderNotificationHelper
import com.streak30.app.worker.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class Streak30App : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ReminderNotificationHelper.createChannels(this)
        appScope.launch {
            val profile = ChallengeRepository(this@Streak30App).getSnapshot().profile
            if (profile.reminderEnabled) {
                ReminderScheduler.scheduleNextReminder(
                    context = this@Streak30App,
                    hour = profile.reminderHour,
                    minute = profile.reminderMinute
                )
            }
        }
    }
}
