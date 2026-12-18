package com.chakribarta.app

import com.chakribarta.app.data.Notice
import com.chakribarta.app.data.NoticeMapper
import com.chakribarta.app.data.NoticeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoticeMapperTest {

    @Test
    fun mapsValidNoticeAndPreservesNullDeadline() {
        val raw = mapOf(
            "headlineBn" to "পশ্চিমবঙ্গ পুলিশ কনস্টেবল নিয়োগ ২০২৬",
            "summaryBn" to "মোট ১০,০০০ শূন্যপদে আবেদন শুরু হয়েছে।",
            "agency" to "WBPRB",
            "type" to "RECRUITMENT",
            "deadline" to null,
            "officialUrl" to "https://prb.wb.gov.in/notice/1",
            "isDemo" to true,
            "publishedAt" to 1766000000000L
        )

        val notice = NoticeMapper.fromMap("notice-1", raw)
        assertNotNull(notice)
        assertEquals("notice-1", notice!!.id)
        assertEquals(NoticeType.RECRUITMENT, notice.type)
        assertNull(notice.deadline)
        assertTrue(notice.isDemo)
    }

    @Test
    fun rejectsInvalidOfficialUrl() {
        val raw = mapOf(
            "headlineBn" to "শিরোনাম",
            "summaryBn" to "সংক্ষিপ্ত বিবরণ",
            "agency" to "SSC",
            "type" to "EXAM",
            "deadline" to "2026-12-31",
            "officialUrl" to "javascript:alert(1)",
            "isDemo" to false,
            "publishedAt" to 1766000000000L
        )

        assertNull(NoticeMapper.fromMap("bad-url", raw))
        assertFalse(NoticeMapper.isValidHttpUrl("ftp://example.com"))
    }

    @Test
    fun sortsNewestPublishedFirst() {
        val older = Notice(
            id = "old",
            headlineBn = "পুরোনো বিজ্ঞপ্তি",
            summaryBn = "বিবরণ ১",
            agency = "RRB",
            type = NoticeType.RESULT,
            deadline = null,
            officialUrl = "https://rrbcdg.gov.in/1",
            isDemo = false,
            publishedAtMillis = 1000L
        )
        val newer = older.copy(id = "new", headlineBn = "নতুন বিজ্ঞপ্তি", publishedAtMillis = 5000L)

        val sorted = NoticeMapper.sortNewestFirst(listOf(older, newer))
        assertEquals(listOf("new", "old"), sorted.map { it.id })
    }

    @Test
    fun convertsDigitsToBengali() {
        assertEquals("১২ / ২৫", NoticeMapper.toBengaliDigits("12 / 25"))
    }
}
