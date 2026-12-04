package com.example.quickhabit.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.quickhabit.R
import com.example.quickhabit.domain.notification.Notifier

class NotificationHelper(private val context: Context) : Notifier {

    private val channelId = "habit_timer"

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, context.getString(R.string.channel_timer), NotificationManager.IMPORTANCE_DEFAULT)
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private val pushChannelId = "habit_push"

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pushChannel = NotificationChannel(pushChannelId, context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(pushChannel)
        }
    }

    private fun hasPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

    override fun showPush(title: String, body: String): Boolean {
        // Без разрешения ничего не показываем
        if (!hasPermission()) return false
        val notification = NotificationCompat.Builder(context, pushChannelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(2, notification)
        } catch (e: SecurityException) {
            return false
        }
        return true
    }

    override fun showTimerFinished(habitName: String): Boolean {
        val granted = hasPermission()
        if (!granted) return false

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notif_time_up))
            .setContentText(context.getString(R.string.notif_time_up_text, habitName))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(1, notification)
        } catch (e: SecurityException) {
            return false
        }
        return true
    }
}