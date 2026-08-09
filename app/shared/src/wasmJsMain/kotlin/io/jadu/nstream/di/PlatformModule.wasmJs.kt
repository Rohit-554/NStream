package io.jadu.nstream.di

import io.jadu.nstream.data.auth.remote.NStreamApiConfiguration
import io.jadu.nstream.data.library.LocalLibraryCache
import io.jadu.nstream.data.library.createRoomLocalLibraryCache
import io.jadu.nstream.presentation.BrowserTrailerPlayer
import io.jadu.nstream.presentation.screens.FallBackTrailerPlayer
import io.jadu.nstream.presentation.screens.TrailerPlayer
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { NStreamApiConfiguration(baseUrl = "http://localhost:8080") }
    single<LocalLibraryCache> { createRoomLocalLibraryCache("nstream-library.db") }
    single<TrailerPlayer> { BrowserTrailerPlayer("Wasm browser trailer tab") }
}
