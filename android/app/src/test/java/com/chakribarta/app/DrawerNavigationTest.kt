package com.chakribarta.app

import com.chakribarta.app.data.NoticeType
import com.chakribarta.app.ui.FeedFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DrawerNavigationTest {

    @Test
    fun drawerCategoriesMatchExistingFeedTabsInOrder() {
        val entries = FeedFilter.entries
        assertEquals(5, entries.size)
        assertEquals(
            listOf(
                FeedFilter.ALL,
                FeedFilter.RECRUITMENT,
                FeedFilter.ADMIT_CARDS,
                FeedFilter.EXAMS,
                FeedFilter.RESULTS
            ),
            entries
        )
    }

    @Test
    fun eachCategoryMapsToMatchingNoticeType() {
        assertNull(FeedFilter.ALL.noticeType)
        assertEquals(NoticeType.RECRUITMENT, FeedFilter.RECRUITMENT.noticeType)
        assertEquals(NoticeType.ADMIT_CARD, FeedFilter.ADMIT_CARDS.noticeType)
        assertEquals(NoticeType.EXAM, FeedFilter.EXAMS.noticeType)
        assertEquals(NoticeType.RESULT, FeedFilter.RESULTS.noticeType)
    }
}
