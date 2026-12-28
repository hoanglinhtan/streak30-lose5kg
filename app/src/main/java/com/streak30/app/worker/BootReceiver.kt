package com.streak30.app.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.streak30.app.data.ChallengeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val profile = ChallengeRepository(context).getSnapshot().profile
                    if (profile.reminderEnabled) {
                        ReminderScheduler.scheduleNextReminder(
                            context = context,
                            hour = profile.reminderHour,
                            minute = profile.reminderMinute
                        )
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
