package com.velamedia.tv.core.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        InstalledAddonEntity::class,
        LibraryItemEntity::class,
        WatchProgressEntity::class,
        CollectionEntity::class,
        CollectionItemEntity::class,
        SearchHistoryEntity::class,
        MetaCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VelaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun addonDao(): AddonDao
    abstract fun libraryDao(): LibraryDao
    abstract fun watchProgressDao(): WatchProgressDao
    abstract fun collectionDao(): CollectionDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun metaCacheDao(): MetaCacheDao

    companion object {
        @Volatile
        private var INSTANCE: VelaDatabase? = null

        fun getInstance(context: Context): VelaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VelaDatabase::class.java,
                    "vela_tv.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
