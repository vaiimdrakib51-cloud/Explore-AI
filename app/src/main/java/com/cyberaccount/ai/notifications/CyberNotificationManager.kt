package com.cyberaccount.ai.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cyberaccount.ai.MainActivity
import com.cyberaccount.ai.R

class CyberNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_WORKFLOW = "cyber_workflow_alerts"
        const val CHANNEL_SYSTEM = "cyber_system_events"
        private const val NOTIF_ID_WORKFLOW = 1001
        private const val NOTIF_ID_OTP = 1002
        private const val NOTIF_ID_SYSTEM = 1003
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val workflowChannel = NotificationChannel(
                CHANNEL_WORKFLOW,
                context.getString(R.string.notification_channel_workflow_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_workflow_desc)
                enableLights(true)
                lightColor = 0xFF00FF41.toInt()
                enableVibration(true)
            }

            val systemChannel = NotificationChannel(
                CHANNEL_SYSTEM,
                context.getString(R.string.notification_channel_system_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_system_desc)
                enableLights(true)
                lightColor = 0xFF00CC33.toInt()
            }

            manager.createNotificationChannel(workflowChannel)
            manager.createNotificationChannel(systemChannel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun areSystemNotificationsEnabled(): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            hasNotificationPermission()
    }

    fun notifyWorkflowEvent(title: String, message: String) {
        postNotification(
            channelId = CHANNEL_WORKFLOW,
            notificationId = NOTIF_ID_WORKFLOW,
            title = title,
            message = message,
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    fun notifyManualOtpRequired(serviceName: String) {
        // Security: Never store or display any OTP value in notifications.
        postNotification(
            channelId = CHANNEL_WORKFLOW,
            notificationId = NOTIF_ID_OTP,
            title = "CYBER ACCOUNT AI // AUTHORIZATION REQUIRED",
            message = "Manual OTP input required for $serviceName. Open terminal to authorize.",
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    fun notifySystemAlert(title: String, message: String) {
        postNotification(
            channelId = CHANNEL_SYSTEM,
            notificationId = NOTIF_ID_SYSTEM,
            title = title,
            message = message,
            priority = NotificationCompat.PRIORITY_DEFAULT
        )
    }

    private fun postNotification(
        channelId: String,
        notificationId: Int,
        title: String,
        message: String,
        priority: Int
    ) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_cyber_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setColor(0xFF00FF41.toInt())
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime by user
        }
    }
}
