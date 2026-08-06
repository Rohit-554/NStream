package io.jadu.nstream.data.library

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import io.jadu.nstream.data.library.database.LocalLibraryDatabase
import io.jadu.nstream.data.library.database.LocalLibraryDatabaseConstructor
import kotlinx.coroutines.Dispatchers

actual fun createRoomLocalLibraryCache(databaseName: String): LocalLibraryCache {
    val database =
        Room.databaseBuilder<LocalLibraryDatabase>(
            name = databaseName,
            factory = LocalLibraryDatabaseConstructor::initialize,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.Default)
            .build()
    return RoomLocalLibraryCache(database)
}