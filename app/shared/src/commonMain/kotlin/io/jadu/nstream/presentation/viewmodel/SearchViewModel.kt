package io.jadu.nstream.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.jadu.nstream.core.content.ContentSummaryResponse
import io.jadu.nstream.data.auth.remote.NStreamApiException
import io.jadu.nstream.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val query: String = "",
    val results: List<ContentSummaryResponse> = emptyList(),
    val hasSearched: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val isSearchResEmpty: Boolean = hasSearched && !isLoading && errorMessage == null && results.isEmpty()
}


class SearchViewModel (
    private val repository: ContentRepository
): ViewModel() {

    private val _uiState  = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun updateQuery(value: String) {
        _uiState.update {
            it.copy(query = value, errorMessage = null)
        }
    }

    suspend fun search() {
        val query = _uiState.value.query.trim()
        if (query.length < 2) {
            _uiState.update { it.copy(errorMessage = "Enter at least two characters.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, hasSearched = true) }
        try {
            val results = repository.search(query)
            _uiState.update {
                it.copy(results = results, isLoading = false)
            }
        } catch (exception: NStreamApiException) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = exception.message)
            }
        } catch (_: Exception) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = "Search is unavailable. Please try again.")
            }
        }
    }
}
