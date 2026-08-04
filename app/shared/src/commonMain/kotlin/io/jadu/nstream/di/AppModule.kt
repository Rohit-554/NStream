package io.jadu.nstream.di

import io.jadu.nstream.data.auth.local.AuthTokenStorage
import io.jadu.nstream.data.auth.local.InMemoryAuthTokenStorage
import io.jadu.nstream.data.auth.remote.NStreamApiClient
import io.jadu.nstream.data.auth.repository.AuthRepositoryImpl
import io.jadu.nstream.data.repository.ContentRepositoryImpl
import io.jadu.nstream.data.repository.LibraryRepositoryImpl
import io.jadu.nstream.domain.auth.AuthRepository
import io.jadu.nstream.domain.repository.ContentRepository
import io.jadu.nstream.domain.repository.LibraryRepository
import io.jadu.nstream.presentation.auth.AuthViewModel
import io.jadu.nstream.presentation.viewmodel.ContentDetailViewModel
import io.jadu.nstream.presentation.viewmodel.HomeViewModel
import io.jadu.nstream.presentation.viewmodel.NavigationViewModel
import io.jadu.nstream.presentation.viewmodel.SearchViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

fun appModule(): Module = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                })
            }
        }
    }
    single<AuthTokenStorage> { InMemoryAuthTokenStorage() }
    single { NStreamApiClient(get(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    factory { AuthViewModel(get()) }
    single<ContentRepository> { ContentRepositoryImpl(get()) }
    single<LibraryRepository> { LibraryRepositoryImpl(get()) }
    factory { NavigationViewModel() }
    factory { HomeViewModel(get()) }
    factory { SearchViewModel(get()) }
    factory { ContentDetailViewModel(get(), get()) }

}

val appModule = listOf(
    appModule(),
    platformModule()
)
