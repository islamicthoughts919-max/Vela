package com.velamedia.tv.core.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AddonDao {
    @Query("SELECT * FROM installed_addons ORDER BY priority ASC, name ASC")
    fun observeAll(): Flow<List<InstalledAddonEntity>>

    @Query("SELECT * FROM installed_addons ORDER BY priority ASC, name ASC")
    suspend fun getAll(): List<InstalledAddonEntity>

    @Query("SELECT * FROM installed_addons WHERE manifestUrl = :url LIMIT 1")
    suspend fun getByUrl(url: String): InstalledAddonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(addon: InstalledAddonEntity)

    @Query("UPDATE installed_addons SET enabled = :enabled WHERE manifestUrl = :url")
    suspend fun setEnabled(url: String, enabled: Boolean)

    @Query("UPDATE installed_addons SET priority = :priority WHERE manifestUrl = :url")
    suspend fun setPriority(url: String, priority: Int)

    @Query("UPDATE installed_addons SET lastError = :error WHERE manifestUrl = :url")
    suspend fun setError(url: String, error: String?)

    @Query("DELETE FROM installed_addons WHERE manifestUrl = :url")
    suspend fun deleteByUrl(url: String)
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_items WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeForProfile(profileId: String): Flow<List<LibraryItemEntity>>

    @Query("SELECT * FROM library_items WHERE profileId = :profileId AND contentId = :contentId AND type = :type LIMIT 1")
    suspend fun getItem(profileId: String, contentId: String, type: String): LibraryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LibraryItemEntity)

    @Query("DELETE FROM library_items WHERE profileId = :profileId AND contentId = :contentId AND type = :type")
    suspend fun delete(profileId: String, contentId: String, type: String)

    @Query("DELETE FROM library_items WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String)
}

@Dao
interface WatchProgressDao {
    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId ORDER BY lastPlayedAt DESC")
    fun observeForProfile(profileId: String): Flow<List<WatchProgressEntity>>

    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId AND contentId = :contentId AND progressKey = :progressKey LIMIT 1")
    suspend fun getProgress(profileId: String, contentId: String, progressKey: String): WatchProgressEntity?

    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId AND contentId = :contentId ORDER BY lastPlayedAt DESC")
    suspend fun getAllForContent(profileId: String, contentId: String): List<WatchProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: WatchProgressEntity)

    @Query("DELETE FROM watch_progress WHERE profileId = :profileId AND contentId = :contentId")
    suspend fun deleteForContent(profileId: String, contentId: String)

    @Query("DELETE FROM watch_progress WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeCollections(profileId: String): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collection_items")
    fun observeAllCrossRefs(): Flow<List<CollectionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollection(collection: CollectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addItemToCollection(crossRef: CollectionItemEntity)

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId AND contentId = :contentId AND type = :type")
    suspend fun removeItemFromCollection(collectionId: String, contentId: String, type: String)

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: String)

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId")
    suspend fun deleteItemsForCollection(collectionId: String)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history WHERE profileId = :profileId ORDER BY searchedAt DESC LIMIT 20")
    fun observeForProfile(profileId: String): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE profileId = :profileId AND query = :query")
    suspend fun deleteByQuery(profileId: String, query: String)

    @Query("DELETE FROM search_history WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: String)
}

@Dao
interface MetaCacheDao {
    @Query("SELECT * FROM meta_cache WHERE type = :type AND contentId = :contentId LIMIT 1")
    suspend fun get(type: String, contentId: String): MetaCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MetaCacheEntity)

    @Query("DELETE FROM meta_cache")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM meta_cache")
    suspend fun count(): Int
}
