package com.chakribarta.app.notifications

data class ResolvedNotification(
    val title: String,
    val body: String,
    val noticeId: String,
    val notificationId: Int
)

object NotificationConfig {
    const val CHANNEL_ID = "job_updates"
    const val CHANNEL_NAME = "Job updates"
    const val TOPIC_JOB_UPDATES = "job_updates"
    const val DEFAULT_TITLE = "Chakri Barta"
    const val DATA_KEY_NOTICE_ID = "noticeId"
    const val EXTRA_FROM_NOTIFICATION = "extra_from_notification"

    /** Android 13 (API 33) and higher require runtime POST_NOTIFICATIONS permission. */
    fun requiresRuntimePermission(sdkInt: Int): Boolean = sdkInt >= 33

    /**
     * Resolves a safe, public-only notification payload.
     * Returns null when the body/headline is missing or blank so empty notifications are never shown.
     */
    fun resolvePayload(
        rawTitle: String?,
        rawBody: String?,
        rawNoticeId: String?
    ): ResolvedNotification? {
        val body = rawBody?.trim().orEmpty()
        if (body.isEmpty()) return null

        val title = rawTitle?.trim().takeUnless { it.isNullOrEmpty() } ?: DEFAULT_TITLE
        val noticeId = rawNoticeId?.trim().orEmpty()
        return ResolvedNotification(
            title = title,
            body = body,
            noticeId = noticeId,
            notificationId = notificationIdFor(noticeId, body)
        )
    }

    fun notificationIdFor(noticeId: String, body: String): Int {
        val key = noticeId.ifBlank { body }
        return key.hashCode()
    }
}
