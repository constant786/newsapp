package com.chakribarta.app

import com.chakribarta.app.notifications.NotificationConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationConfigTest {

    @Test
    fun requiresRuntimePermissionOnlyOnAndroid13AndHigher() {
        assertFalse(NotificationConfig.requiresRuntimePermission(24))
        assertFalse(NotificationConfig.requiresRuntimePermission(32))
        assertTrue(NotificationConfig.requiresRuntimePermission(33))
        assertTrue(NotificationConfig.requiresRuntimePermission(35))
    }

    @Test
    fun resolvesDefaultTitleAndHeadlineBody() {
        val resolved = NotificationConfig.resolvePayload(
            rawTitle = null,
            rawBody = "  WBPSC ক্লার্কশিপ ২০২৬ বিজ্ঞপ্তি  ",
            rawNoticeId = "notice-42"
        )

        assertNotNull(resolved)
        assertEquals("Chakri Barta", resolved!!.title)
        assertEquals("WBPSC ক্লার্কশিপ ২০২৬ বিজ্ঞপ্তি", resolved.body)
        assertEquals("notice-42", resolved.noticeId)
        assertEquals("notice-42".hashCode(), resolved.notificationId)
    }

    @Test
    fun rejectsBlankNotificationBody() {
        assertNull(
            NotificationConfig.resolvePayload(
                rawTitle = "Chakri Barta",
                rawBody = "   ",
                rawNoticeId = "notice-empty"
            )
        )
    }

    @Test
    fun channelAndTopicConstantsMatchServerContract() {
        assertEquals("job_updates", NotificationConfig.CHANNEL_ID)
        assertEquals("Job updates", NotificationConfig.CHANNEL_NAME)
        assertEquals("job_updates", NotificationConfig.TOPIC_JOB_UPDATES)
        assertEquals("Chakri Barta", NotificationConfig.DEFAULT_TITLE)
    }
}
