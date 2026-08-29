package io.jadu.nstream.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.core.library.WatchListItemResponse
import io.jadu.nstream.data.auth.remote.NStreamApiException
import io.jadu.nstream.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WatchListUiState(
    val items: List<WatchListItemResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isFromCache: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
) {
    val isEmpty: Boolean = !isLoading && errorMessage == null && items.isEmpty()
}

class WatchListViewModel(
    private val repository: LibraryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchListUiState())
    var uiState : StateFlow<WatchListUiState> = _uiState.asStateFlow()

    suspend fun loadWatchList() {
        _uiState.update { WatchListUiState(isLoading = true) }
        val result = repository.watchList()

        _uiState.update {
            it.copy(
                isLoading = false,
                items = result.items,
                isFromCache = result.isFromCache,
                message = result.refreshErrorMessage ?: result.storageUnavailableMessage,
                errorMessage = if (result.items.isEmpty()) result.refreshErrorMessage else null
            )
        }
    }

    suspend fun addItem(
        titleId: Long,
        mediaType: String,
    ) {
        if (titleId <= 0 || mediaType.isBlank()) return
        _uiState.update { WatchListUiState(isLoading = true) }
        try {
            repository.addToWatchlist(titleId, mediaType)
            loadWatchList()
        } catch (exception: NStreamApiException) {
            _uiState.update { it.copy(isLoading = false, errorMessage = exception.message)}
        } catch (_: Exception) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Watchlist update failed. Please try again.") }
        }
    }

    suspend fun removeItem(item: WatchListItemResponse) {
        _uiState.update { WatchListUiState(isLoading = true) }
        try {
            repository.removeFromWatchlist(item.titleId, item.mediaType)
            loadWatchList()
        } catch (exception: NStreamApiException) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = exception.message)
            }
        } catch (_: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Watch update failed, please try again"
                )
            }
        }
    }
}