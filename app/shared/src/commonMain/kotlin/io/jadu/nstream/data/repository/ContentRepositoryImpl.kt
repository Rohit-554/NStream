package io.jadu.nstream.data.repository

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.content.ContentPageResponse
import io.jadu.nstream.core.content.ContentSummaryResponse
import io.jadu.nstream.core.content.StreamingSourceResponse
import io.jadu.nstream.data.auth.remote.NStreamApiClient
import io.jadu.nstream.domain.repository.ContentRepository

class ContentRepositoryImpl(
    private val apiClient: NStreamApiClient
) : ContentRepository {
    override suspend fun listTitles(
        types: String,
        region: String?,
        page: Int
    ): ContentPageResponse = apiClient.listContentTitles(types, region, page)

    override suspend fun search(
        query: String,
        types: String?
    ): List<ContentSummaryResponse> =  apiClient.searchContent(query, types)

    override suspend fun details(titleId: Long): ContentDetailsResponse =
        apiClient.contentDetails(titleId)

    override suspend fun sources(
        titleId: Long,
        region: String?
    ): List<StreamingSourceResponse> = apiClient.contentSources(titleId,region)

}