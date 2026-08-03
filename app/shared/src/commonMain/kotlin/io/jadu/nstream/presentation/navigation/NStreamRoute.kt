package io.jadu.nstream.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NStreamRoute : NavKey {
    
    @Serializable
    data object Home : NStreamRoute
    
    @Serializable
    data object Search: NStreamRoute
    
    @Serializable
    data class Detail(val titleID: Long) : NStreamRoute

    @Serializable
    data object Watchlist : NStreamRoute

    @Serializable
    data object Trailer : NStreamRoute

    @Serializable
    data object AiRecommendations : NStreamRoute

    @Serializable
    data object AiInsights : NStreamRoute

    @Serializable
    data object NaturalLanguageSearch : NStreamRoute

    @Serializable
    data object ViewingDashboard : NStreamRoute
}