package io.jadu.nstream.di

import io.jadu.nstream.data.auth.remote.NStreamApiConfiguration
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { NStreamApiConfiguration(baseUrl = "http://localhost:8080") }
}
