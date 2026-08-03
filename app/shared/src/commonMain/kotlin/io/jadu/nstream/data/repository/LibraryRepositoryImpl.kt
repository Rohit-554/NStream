package io.jadu.nstream.data.repository

import io.jadu.nstream.core.library.ActivityRequest
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.data.auth.remote.NStreamApiClient
import io.jadu.nstream.domain.repository.LibraryRepository

class LibraryRepositoryImpl(
    private val apiClient: NStreamApiClient
) : LibraryRepository {
    override suspend fun recordActivity(
        titleId: Long,
        mediaType: String,
        activityType: String
    ): ViewingHistoryResponse = apiClient.recordViewingActivity(
        ActivityRequest(titleId, mediaType, activityType)
    )

}