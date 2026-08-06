package io.jadu.nstream.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.jadu.nstream.presentation.navigation.NStreamRoute

data class NavigationUiState(
    val backStack: List<NStreamRoute> = listOf(NStreamRoute.Home),
) {
    val currentRoute: NStreamRoute = backStack.last()
    val canGoBack: Boolean = backStack.size > 1
}

class NavigationViewModel : ViewModel() {
    var uiState by mutableStateOf(NavigationUiState())
        private set

    fun showHome() {
        uiState = NavigationUiState(listOf(NStreamRoute.Home))
    }

    fun showSearch() {
        pushOrReplaceTop(NStreamRoute.Search)
    }

    fun showDetails(titleId: Long) {
        if (titleId <= 0) return
        pushOrReplaceTop(NStreamRoute.Detail(titleId))
    }

    fun goBack() {
        if (!uiState.canGoBack) return
        uiState = uiState.copy(backStack = uiState.backStack.dropLast(1))
    }

    private fun pushOrReplaceTop(route: NStreamRoute) {
        val currentStack = uiState.backStack
        uiState =
            when {
                currentStack.last() == route -> uiState
                route == NStreamRoute.Home -> NavigationUiState(listOf(NStreamRoute.Home))
                currentStack.last()::class == route::class -> uiState.copy(backStack = currentStack.dropLast(1) + route)
                else -> uiState.copy(backStack = currentStack + route)
            }
    }

    fun showWatchlist() {
        pushOrReplaceTop(NStreamRoute.Watchlist)
    }

    fun showViewingDashboard() {
        pushOrReplaceTop(NStreamRoute.ViewingDashboard)
    }

}
