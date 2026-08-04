package io.jadu.nstream

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.jadu.nstream.presentation.auth.AuthScreenContent
import io.jadu.nstream.presentation.auth.AuthViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

import nstream.app.shared.generated.resources.Res
import nstream.app.shared.generated.resources.compose_multiplatform
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    val authViewModel = koinInject<AuthViewModel>()
    val authState = authViewModel.uiState
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { authViewModel.restoreSession() }
    MaterialTheme {
        if (authState.account == null) {
            AuthScreenContent(authViewModel)
        } else {
            Column(
                modifier =
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                        ).safeContentPadding()
                        .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Signed in as ${authState.account.email}")
                Button(onClick = { scope.launch { authViewModel.logout() } }) { Text("Sign out") }
            }
        }
    }
}
