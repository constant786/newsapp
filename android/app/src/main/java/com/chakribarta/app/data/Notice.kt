package com.chakribarta.app.data

import com.google.firebase.Timestamp

data class Notice(
    val id: String,
    val headlineBn: String,
    val summaryBn: String,
    val agency: String,
    val type: NoticeType,
    val deadline: String?, // Explicitly null when absent; never guessed.
    val officialUrl: String,
    val isDemo: Boolean,
    val publishedAtMillis: Long
)

object NoticeMapper {
    fun fromMap(id: String, data: Map<String, Any?>): Notice? {
        val headlineBn = (data["headlineBn"] as? String)?.trim().orEmpty()
        val summaryBn = (data["summaryBn"] as? String)?.trim().orEmpty()
        val agency = (data["agency"] as? String)?.trim().orEmpty()
        val officialUrl = (data["officialUrl"] as? String)?.trim().orEmpty()

        if (headlineBn.isEmpty() || summaryBn.isEmpty() || agency.isEmpty() || !isValidHttpUrl(officialUrl)) {
            return null
        }

        val rawDeadline = (data["deadline"] as? String)?.trim()
        val deadline = if (rawDeadline.isNullOrEmpty()) null else rawDeadline

        val publishedAtMillis = when (val ts = data["publishedAt"]) {
            is Timestamp -> ts.toDate().time
            is Long -> ts
            is Number -> ts.toLong()
            else -> 0L
        }

        return Notice(
            id = id,
            headlineBn = headlineBn,
            summaryBn = summaryBn,
            agency = agency,
            type = NoticeType.fromFirestore(data["type"] as? String),
            deadline = deadline,
            officialUrl = officialUrl,
            isDemo = (data["isDemo"] as? Boolean) ?: false,
            publishedAtMillis = publishedAtMillis
        )
    }

    fun isValidHttpUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    fun sortNewestFirst(notices: List<Notice>): List<Notice> {
        return notices.sortedByDescending { it.publishedAtMillis }
    }

    fun toBengaliDigits(input: String): String {
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') {
                    append(bnDigits[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }
    }
}
