package com.chakribarta.app.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.chakribarta.app.BuildConfig
import com.chakribarta.app.MainActivity
import com.chakribarta.app.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles foreground FCM notifications and token refresh.
 *
 * Single-notification guarantee:
 * - Server sends a standard FCM `notification` payload targeting channel `job_updates`.
 * - When the app is in the background or killed, Android's system tray displays 1 notification
 *   and does NOT call `onMessageReceived`.
 * - When the app is in the foreground, Android calls `onMessageReceived`, which displays 1
 *   notification via NotificationManagerCompat using the same channel and notice tag.
 */
class ChakriBartaMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        if (NotificationConfig.requiresRuntimePermission(Build.VERSION.SDK_INT) &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val resolved = NotificationConfig.resolvePayload(
            rawTitle = message.notification?.title,
            rawBody = message.notification?.body,
            rawNoticeId = message.data[NotificationConfig.DATA_KEY_NOTICE_ID]
        ) ?: return

        JobAlertsManager.ensureChannel(this)

        val tapIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(NotificationConfig.EXTRA_FROM_NOTIFICATION, true)
            if (resolved.noticeId.isNotEmpty()) {
                putExtra(NotificationConfig.DATA_KEY_NOTICE_ID, resolved.noticeId)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            resolved.notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationConfig.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(resolved.title)
            .setContentText(resolved.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(resolved.body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val tag = resolved.noticeId.ifEmpty { null }
        NotificationManagerCompat.from(this).notify(tag, resolved.notificationId, notification)
    }

    override fun onNewToken(token: String) {
        if (BuildConfig.DEBUG) {
            Log.d("ChakriBartaFCM", "Refreshed FCM token: $token")
        }
        if (JobAlertsManager.isEnabled(applicationContext)) {
            JobAlertsManager.setEnabled(applicationContext, true)
        }
    }
}
