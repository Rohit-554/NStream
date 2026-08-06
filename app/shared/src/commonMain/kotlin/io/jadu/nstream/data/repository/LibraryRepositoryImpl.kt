package io.jadu.nstream.data.repository

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.library.ActivityRequest
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.core.library.WatchListItemResponse
import io.jadu.nstream.core.library.WatchListRequest
import io.jadu.nstream.data.auth.remote.NStreamApiClient
import io.jadu.nstream.data.auth.remote.NStreamApiException
import io.jadu.nstream.data.library.LocalLibraryCache
import io.jadu.nstream.domain.repository.CachedLibraryResult
import io.jadu.nstream.domain.repository.LibraryRepository

class LibraryRepositoryImpl(
    private val apiClient: NStreamApiClient,
    private val localCache: LocalLibraryCache,
) : LibraryRepository {
    override suspend fun watchList(limit: Int): CachedLibraryResult<WatchListItemResponse> {
        val cachedItems = localCache.cachedWatchlist(limit)
        return try {
            val serverItems = apiClient.watchList(limit)
            localCache.replaceWatchlist(serverItems)
            CachedLibraryResult( // list<WatchListItemResponse>
                items = serverItems,
                isFromCache = false,
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        } catch (exception: NStreamApiException) {
            CachedLibraryResult(
                items = cachedItems,
                isFromCache = cachedItems.isNotEmpty(),
                refreshErrorMessage = exception.message,
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        } catch (_: Exception) {
            CachedLibraryResult(
                items = cachedItems,
                isFromCache = cachedItems.isNotEmpty(),
                refreshErrorMessage = "Library refresh failed. Showing cached data where available.",
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        }
    }

    override suspend fun viewingHistory(limit: Int): CachedLibraryResult<ViewingHistoryResponse> {
        val cachedItems = localCache.cachedViewingHistory(limit)
        return try {
            val serverItems = apiClient.viewingHistory(limit)
            localCache.replaceViewingHistory(serverItems)
            CachedLibraryResult(
                items = serverItems,
                isFromCache = false,
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        } catch (exception: NStreamApiException) {
            CachedLibraryResult(
                items = cachedItems,
                isFromCache = cachedItems.isNotEmpty(),
                refreshErrorMessage = exception.message,
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        } catch (_: Exception) {
            CachedLibraryResult(
                items = cachedItems,
                isFromCache = cachedItems.isNotEmpty(),
                refreshErrorMessage = "Activity refresh failed. Showing cached data where available.",
                storageUnavailableMessage = localCache.storageUnavailableMessage,
            )
        }
    }

    override suspend fun addToWatchlist(
        titleId: Long,
        mediaType: String,
    ) = apiClient.addWatchListItem(WatchListRequest(titleId, mediaType)).also {
        localCache.replaceWatchlist(apiClient.watchList())
    }

    override suspend fun removeFromWatchlist(
        titleId: Long,
        mediaType: String,
    ) {
        apiClient.removeWatchListItem(titleId, mediaType)
        localCache.removeWatchlistItem(titleId, mediaType)
    }

    override suspend fun cacheContentMetadata(details: ContentDetailsResponse) {
        localCache.cacheContentMetadata(details)
    }

    override suspend fun recordActivity(
        titleId: Long,
        mediaType: String,
        activityType: String,
    ) = apiClient.recordViewingActivity(ActivityRequest(titleId, mediaType, activityType)).also {
        localCache.replaceViewingHistory(apiClient.viewingHistory())
    }
}
