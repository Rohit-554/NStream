package io.jadu.nstream.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


data class ViewingHistoryUiState(
    val items: List<ViewingHistoryResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isFromCache: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
){
    val isEmpty: Boolean = !isLoading && errorMessage == null && items.isEmpty()
}

class ViewingHistoryViewModel(
    private val repository: LibraryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ViewingHistoryUiState())
    var uiState = _uiState.asStateFlow()
    suspend fun loadViewingHistory(){
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }
        val result = repository.viewingHistory()
        _uiState.update {
            ViewingHistoryUiState(
                items = result.items,
                isFromCache = result.isFromCache,
                message = result.refreshErrorMessage ?: result.storageUnavailableMessage,
                errorMessage = if(result.items.isEmpty()) result.refreshErrorMessage else null
            )
        }
    }
}