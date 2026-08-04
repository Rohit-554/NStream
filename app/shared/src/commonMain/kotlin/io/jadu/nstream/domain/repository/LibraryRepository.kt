package io.jadu.nstream.domain.repository

import androidx.compose.foundation.content.MediaType
import io.jadu.nstream.core.library.ViewingHistoryResponse

const val DETAIL_OPENED_ACTIVITY = "detail_opened"
const val TRAILER_STARTED_ACTIVITY = "trailer_started"


interface LibraryRepository{
    suspend fun recordActivity(
        titleId: Long,
        mediaType: String,
        activityType: String,
    ): ViewingHistoryResponse
}