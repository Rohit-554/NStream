package io.jadu.nstream.data.library.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import io.jadu.nstream.data.library.dao.LocalLibraryDao
import io.jadu.nstream.data.model.CachedContentMetadataEntity
import io.jadu.nstream.data.model.CachedViewingHistoryEntity
import io.jadu.nstream.data.model.CachedWatchListItemEntity

@Database(
    entities = [
        CachedWatchListItemEntity::class,
        CachedViewingHistoryEntity::class,
        CachedContentMetadataEntity::class
    ],
    version = 1
)
@ConstructedBy(LocalLibraryDatabaseConstructor::class)
abstract class LocalLibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): LocalLibraryDao
}




expect object LocalLibraryDatabaseConstructor : RoomDatabaseConstructor<LocalLibraryDatabase> {
    override fun initialize(): LocalLibraryDatabase
}
