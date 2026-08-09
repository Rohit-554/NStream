package io.jadu.nstream

import io.jadu.nstream.presentation.screens.TrailerPlayer
import org.koin.dsl.module

val desktopAppModule = module {
    single<TrailerPlayer> { DesktopJavaFxTrailerPlayer() }
}
