package com.chakribarta.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

interface NoticeRepository {
    suspend fun fetchPublishedNotices(forceServer: Boolean = false): List<Notice>
}

class FirestoreNoticeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : NoticeRepository {

    override suspend fun fetchPublishedNotices(forceServer: Boolean): List<Notice> {
        val source = if (forceServer) Source.SERVER else Source.DEFAULT
        val snapshot = firestore
            .collection(COLLECTION_PUBLISHED)
            .orderBy(FIELD_PUBLISHED_AT, Query.Direction.DESCENDING)
            .limit(MAX_FEED_ITEMS)
            .get(source)
            .await()

        val notices = snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            NoticeMapper.fromMap(doc.id, data)
        }
        return NoticeMapper.sortNewestFirst(notices)
    }

    companion object {
        const val COLLECTION_PUBLISHED = "published_notices"
        const val FIELD_PUBLISHED_AT = "publishedAt"
        const val MAX_FEED_ITEMS = 50L
    }
}
