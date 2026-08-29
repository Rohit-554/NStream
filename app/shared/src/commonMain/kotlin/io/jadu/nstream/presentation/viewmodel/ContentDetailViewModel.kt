package io.jadu.nstream.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.content.StreamingSourceResponse
import io.jadu.nstream.core.content.TrailerSourceType
import io.jadu.nstream.data.auth.remote.NStreamApiException
import io.jadu.nstream.domain.model.TrailerPlayerRequest
import io.jadu.nstream.domain.repository.ContentRepository
import io.jadu.nstream.domain.repository.DETAIL_OPENED_ACTIVITY
import io.jadu.nstream.domain.repository.LibraryRepository
import io.jadu.nstream.domain.repository.TRAILER_STARTED_ACTIVITY
import io.jadu.nstream.presentation.screens.TrailerPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ContentDetailUiState(
    val titleId: Long? = null,
    val details: ContentDetailsResponse? = null,
    val sources: List<StreamingSourceResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isRecordingTrailer: Boolean = false,
    val trailerMessage: String? = null,
    val errorMessage: String? = null
) {
    val hasTrailerMetadata: Boolean = details?.trailerSource?.url?.isNotBlank() == true
    val canPlayTrailer: Boolean = details?.trailerSource?.sourceType == TrailerSourceType.DIRECT
}

class ContentDetailViewModel(
    private val contentRepository: ContentRepository,
    private val libraryRepository: LibraryRepository,
    private val trailerPlayer: TrailerPlayer
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContentDetailUiState())
    val uiState: StateFlow<ContentDetailUiState> = _uiState.asStateFlow()

    suspend fun openTitle(titleId: Long) {
        val state = _uiState.value
        if (titleId <= 0 || state.titleId == titleId && state.details != null) return

        _uiState.update { ContentDetailUiState(titleId = titleId, isLoading = true) }
        try {
            val details = contentRepository.details(titleId)
            val sources = runCatching { contentRepository.sources(titleId) }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    isLoading = false,
                    details = details,
                    sources = sources,
                    errorMessage = null,
                )
            }

            runCatching { libraryRepository.cacheContentMetadata(details) }
            recordActivity(details, DETAIL_OPENED_ACTIVITY)
        } catch (exception: NStreamApiException) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = exception.message,
                )
            }
        } catch (_: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Details is not available, please try again!",
                )
            }
        }

    }
    @OptIn(ExperimentalStdlibApi::class)
    suspend fun startTrailer() {
        val state = _uiState.value
        val details = state.details ?: return
        val trailerSource = details.trailerSource
        if (trailerSource == null || !state.hasTrailerMetadata) {
            _uiState.update { it.copy(trailerMessage = "Trailer is unavailable for this title.") }
            return
        }
        if (trailerSource.sourceType != TrailerSourceType.DIRECT) {
            _uiState.update {
                it.copy(
                    trailerMessage = "A licensed direct trailer has not been configured for this title",
                )
            }
            return
        }

        _uiState.update { it.copy(isRecordingTrailer = true, trailerMessage = null) }
        recordActivity(details, TRAILER_STARTED_ACTIVITY)
        val result =
            trailerPlayer.openTrailer(
                TrailerPlayerRequest(
                    titleId = details.id,
                    title = details.title,
                    source = trailerSource
                )
            )

        _uiState.update {
            if (it.titleId == details.id) {
                it.copy(
                    isRecordingTrailer = false,
                    trailerMessage = result.message,
                )
            } else {
                it
            }
        }
    }


    private suspend fun recordActivity(
        details: ContentDetailsResponse,
        activity: String
    ){
        runCatching {
            libraryRepository.recordActivity(
                titleId = details.id,
                mediaType = details.type,
                activityType = activity
            )
        }
    }
}
