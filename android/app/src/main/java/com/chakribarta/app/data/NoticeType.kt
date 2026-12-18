package com.chakribarta.app.data

enum class NoticeType(
    val firestoreValue: String,
    val labelBn: String,
    val labelEn: String
) {
    RECRUITMENT("RECRUITMENT", "নিয়োগ", "Recruitment"),
    ADMIT_CARD("ADMIT_CARD", "অ্যাডমিট কার্ড", "Admit Card"),
    EXAM("EXAM", "পরীক্ষা", "Exam"),
    RESULT("RESULT", "ফলাফল", "Result");

    companion object {
        fun fromFirestore(raw: String?): NoticeType {
            return entries.firstOrNull { it.firestoreValue == raw } ?: RECRUITMENT
        }
    }
}
