package io.jadu.nstream.domain.repository

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.content.ContentPageResponse
import io.jadu.nstream.core.content.ContentSummaryResponse
import io.jadu.nstream.core.content.StreamingSourceResponse

interface ContentRepository {
    suspend fun listTitles(
        types: String = "movie,tv_series",
        region: String? = null,
        page: Int = 1,
    ): ContentPageResponse

    suspend fun search(
        query: String,
        types: String? = null
    ): List<ContentSummaryResponse>

    suspend fun details(titleId: Long): ContentDetailsResponse

    suspend fun sources(
        titleId: Long,
        region: String? = null,
    ): List<StreamingSourceResponse>
}