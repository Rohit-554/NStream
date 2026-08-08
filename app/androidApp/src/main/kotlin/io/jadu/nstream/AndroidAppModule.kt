package io.jadu.nstream

import io.jadu.nstream.presentation.screens.TrailerPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidAppModule = module {
    single<TrailerPlayer> { AndroidMedia3TrailerPlayer(androidContext()) }
}
