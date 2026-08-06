package io.jadu.nstream.data.library

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.core.library.WatchListItemResponse

class UnavailableLocalLibraryCache(
    override val storageUnavailableMessage: String,
) : LocalLibraryCache {
    override suspend fun cachedWatchlist(limit: Int): List<WatchListItemResponse> = emptyList()

    override suspend fun replaceWatchlist(items: List<WatchListItemResponse>) = Unit

    override suspend fun removeWatchlistItem(
        titleId: Long,
        mediaType: String,
    ) = Unit

    override suspend fun cachedViewingHistory(limit: Int): List<ViewingHistoryResponse> = emptyList()

    override suspend fun replaceViewingHistory(items: List<ViewingHistoryResponse>) = Unit

    override suspend fun cacheContentMetadata(details: ContentDetailsResponse) = Unit
}
