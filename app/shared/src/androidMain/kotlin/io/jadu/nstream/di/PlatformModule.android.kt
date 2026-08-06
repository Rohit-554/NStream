package io.jadu.nstream.di

import io.jadu.nstream.data.auth.remote.NStreamApiConfiguration
import io.jadu.nstream.data.library.LocalLibraryCache
import io.jadu.nstream.data.library.createRoomLocalLibraryCache
import io.jadu.nstream.presentation.screens.FallBackTrailerPlayer
import io.jadu.nstream.presentation.screens.TrailerPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { NStreamApiConfiguration(baseUrl = "http://10.0.2.2:8080") }
    single<LocalLibraryCache> { createRoomLocalLibraryCache("nstream-library.db", androidContext()) }
    single<TrailerPlayer> { FallBackTrailerPlayer("Native Android player binding", supportsInLinePlayBack = true) }

}
