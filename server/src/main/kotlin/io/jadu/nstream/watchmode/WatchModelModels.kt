package io.jadu.nstream.watchmode

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.content.ContentPageResponse
import io.jadu.nstream.core.content.ContentSummaryResponse
import io.jadu.nstream.core.content.TrailerSourceResponse
import io.jadu.nstream.core.content.TrailerSourceType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable



// server parsing
@Serializable
internal data class WatchModeListDto (
    val titles: List<WatchModeTitleDto> = emptyList(),
    val page: Int = 1,
    @SerialName("total_pages")
    val totalPages: Int = 1,
    @SerialName("total_results")
    val totalResults: Int = 0
)



@Serializable
internal data class WatchModeSearchDto (
    @SerialName("title_results")
    val titleResults: List<WatchModeTitleDto> = emptyList()
)

@Serializable
internal data class WatchModeTitleDto (
    val id: Long,
    val title: String? = null,
    val name: String? = null,
    val type: String,
    val year: Int?= null,
    @SerialName("imdb_id")
    val imdbId: String? = null
)

@Serializable
internal data class WatchModeDetailsDto (
    val id: Long,
    val title: String,
    val type: String,
    @SerialName("plot_overview")
    val overview: String? = null,
    @SerialName("runtime_minutes")
    val runtimeMinutes: Int? = null,
    val year: Int? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    val trailer: String? = null,
    @SerialName("similar_titles")
    val similarTitles: List<Long>? = null
)

@Serializable
internal data class WatchModeSourceDto (
    @SerialName("source_id")
    val id: Int,
    val name: String,
    val type: String,
    @SerialName("web_url")
    val webUrl: String? = null
)

internal fun WatchModeTitleDto.toSummary() = ContentSummaryResponse(
    id, title?:name?: "Untitled", type, year, imdbId
)

internal fun WatchModeListDto.toPage() = ContentPageResponse(
    items = titles.map { it.toSummary() } , page, totalPages, totalResults
)

internal fun WatchModeDetailsDto.toDetails() = ContentDetailsResponse(
    id,
    title,
    type,
    overview,
    runtimeMinutes,
    year,
    releaseDate,
    trailer?.takeIf { it.isNotBlank() }?.let {
        TrailerSourceResponse(
            url = it,
            sourceType = TrailerSourceType.EXTERNAL
        )
    },
    similarTitles?:emptyList()
)
