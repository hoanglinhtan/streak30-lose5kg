package com.streak30.app.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.streak30.app.MainActivity
import com.streak30.app.R

object ReminderNotificationHelper {
    const val CHANNEL_REMINDER_ID = "streak30_daily_reminder"
    private const val NOTIFICATION_ID_REMINDER = 2001
    private const val NOTIFICATION_ID_TEST = 2002

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun appNotificationSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_REMINDER_ID,
            context.getString(R.string.channel_reminder_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_reminder_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun showDailyReminder(
        context: Context,
        dayNumber: Int,
        currentStreak: Int,
        completedTasksCount: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createChannels(context)

        val remaining = (4 - completedTasksCount).coerceAtLeast(0)
        val title = if (currentStreak > 0) {
            "Đừng để đứt chuỗi $currentStreak ngày!"
        } else {
            "Ngày $dayNumber/30: Nhắc check-in hôm nay"
        }
        val body = "Bạn còn $remaining/4 nhiệm vụ hôm nay (ăn uống, tập luyện, nước, ngủ). " +
            "Hoàn thành và ghi cân nặng để giữ tiến độ -5kg!"

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(R.drawable.ic_notification_streak)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_REMINDER, notification)
        return true
    }

    @SuppressLint("MissingPermission")
    fun showTestNotification(
        context: Context,
        dayNumber: Int,
        currentStreak: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createChannels(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(R.drawable.ic_notification_streak)
            .setContentTitle("Streak30 -5kg nhắc nhở đang hoạt động")
            .setContentText("Ngày $dayNumber/30 · Chuỗi hiện tại: $currentStreak ngày. Cố lên nhé!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TEST, notification)
        return true
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
