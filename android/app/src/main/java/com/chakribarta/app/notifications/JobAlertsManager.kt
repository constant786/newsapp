package com.chakribarta.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.chakribarta.app.BuildConfig
import com.chakribarta.app.R
import com.google.firebase.messaging.FirebaseMessaging

object JobAlertsManager {

    private const val PREFS_NAME = "chakri_barta_alerts"
    private const val KEY_ALERTS_ENABLED = "job_alerts_enabled"
    private const val DEBUG_LOG_TAG = "ChakriBartaFCM"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NotificationConfig.CHANNEL_ID,
                context.getString(R.string.alerts_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.alerts_channel_description)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ALERTS_ENABLED, false)

    fun setEnabled(
        context: Context,
        enabled: Boolean,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val messaging = FirebaseMessaging.getInstance()
        val task = if (enabled) {
            messaging.subscribeToTopic(NotificationConfig.TOPIC_JOB_UPDATES)
        } else {
            messaging.unsubscribeFromTopic(NotificationConfig.TOPIC_JOB_UPDATES)
        }

        task.addOnCompleteListener { result ->
            if (result.isSuccessful) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_ALERTS_ENABLED, enabled)
                    .apply()
                onComplete(true)
            } else {
                onComplete(false)
            }
        }
    }

    /** Logs the device's FCM registration token ONLY in debug builds for single-phone testing. */
    fun logDebugTokenIfDebug() {
        if (!BuildConfig.DEBUG) return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            Log.d(DEBUG_LOG_TAG, "Test FCM token: $token")
        }
    }
}
