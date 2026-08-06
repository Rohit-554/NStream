package io.jadu.nstream.data.library

import androidx.room3.Room
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver
import io.jadu.nstream.data.library.database.LocalLibraryDatabase
import io.jadu.nstream.data.library.database.LocalLibraryDatabaseConstructor
import io.jadu.nstream.data.library.worker.createSQLiteWorker

actual fun createRoomLocalLibraryCache(databaseName: String): LocalLibraryCache =
    try {
        val database =
            Room.databaseBuilder<LocalLibraryDatabase>(
                name = databaseName,
                factory = LocalLibraryDatabaseConstructor::initialize,
            )
                .setDriver(WebWorkerSQLiteDriver(createSQLiteWorker()))
                .build()
        RoomLocalLibraryCache(database)
    } catch (_: Throwable) {
        UnavailableLocalLibraryCache("Offline library storage is unavailable in this browser.")
    }
