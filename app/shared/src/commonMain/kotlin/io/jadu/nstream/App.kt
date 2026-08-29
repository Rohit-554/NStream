package io.jadu.nstream

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import io.jadu.nstream.presentation.auth.AuthScreenContent
import io.jadu.nstream.presentation.auth.AuthViewModel
import io.jadu.nstream.presentation.screens.MainScreen
import io.jadu.nstream.presentation.theme.NStreamTheme
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    val authViewModel = koinInject<AuthViewModel>()
    val authState = authViewModel.uiState
    LaunchedEffect(Unit) { authViewModel.restoreSession() }
    NStreamTheme {
        if (authState.account == null) {
            AuthScreenContent(authViewModel)
        } else {
            MainScreen(authViewModel)
        }
    }
}
