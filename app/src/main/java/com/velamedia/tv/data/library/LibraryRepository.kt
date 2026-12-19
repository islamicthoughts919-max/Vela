package com.velamedia.tv.data.library

import com.velamedia.tv.core.models.CustomCollection
import com.velamedia.tv.core.models.LibraryEntry
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.SearchHistoryEntry
import com.velamedia.tv.core.models.WatchProgress
import com.velamedia.tv.core.storage.CollectionDao
import com.velamedia.tv.core.storage.CollectionEntity
import com.velamedia.tv.core.storage.CollectionItemEntity
import com.velamedia.tv.core.storage.LibraryDao
import com.velamedia.tv.core.storage.LibraryItemEntity
import com.velamedia.tv.core.storage.SearchHistoryDao
import com.velamedia.tv.core.storage.SearchHistoryEntity
import com.velamedia.tv.core.storage.WatchProgressDao
import com.velamedia.tv.core.storage.WatchProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class LibraryRepository(
    private val libraryDao: LibraryDao,
    private val progressDao: WatchProgressDao,
    private val collectionDao: CollectionDao,
    private val searchHistoryDao: SearchHistoryDao
) {
    fun observeLibrary(profileId: String): Flow<List<LibraryEntry>> =
        libraryDao.observeForProfile(profileId).map { list -> list.map { it.toDomain() } }

    fun observeProgress(profileId: String): Flow<List<WatchProgress>> =
        progressDao.observeForProfile(profileId).map { list -> list.map { it.toDomain() } }

    fun observeContinueWatching(profileId: String): Flow<List<WatchProgress>> =
        observeProgress(profileId).map { items ->
            items.filter { !it.completed && it.positionMs > 3_000L }
                .distinctBy { it.contentId }
        }

    fun observeCollections(profileId: String): Flow<List<CustomCollection>> = combine(
        collectionDao.observeCollections(profileId),
        collectionDao.observeAllCrossRefs(),
        libraryDao.observeForProfile(profileId)
    ) { collections, crossRefs, library ->
        val libMap = library.associateBy { "${it.type}:${it.contentId}" }
        collections.map { c ->
            val items = crossRefs
                .filter { it.collectionId == c.id }
                .mapNotNull { ref -> libMap["${ref.type}:${ref.contentId}"]?.toDomain() }
            CustomCollection(
                id = c.id,
                profileId = c.profileId,
                name = c.name,
                createdAt = c.createdAt,
                items = items
            )
        }
    }

    fun observeSearchHistory(profileId: String): Flow<List<SearchHistoryEntry>> =
        searchHistoryDao.observeForProfile(profileId).map { list ->
            list.map {
                SearchHistoryEntry(
                    id = it.id,
                    profileId = it.profileId,
                    query = it.query,
                    searchedAt = it.searchedAt
                )
            }
        }

    suspend fun toggleWatchlist(profileId: String, meta: MetaDetail): Boolean {
        val current = libraryDao.getItem(profileId, meta.id, meta.type)
        val nextValue = !(current?.inWatchlist ?: false)
        val entity = (current ?: meta.toLibraryEntity(profileId)).copy(
            inWatchlist = nextValue,
            updatedAt = System.currentTimeMillis()
        )
        upsertOrPrune(entity)
        return nextValue
    }

    suspend fun toggleFavorite(profileId: String, meta: MetaDetail): Boolean {
        val current = libraryDao.getItem(profileId, meta.id, meta.type)
        val nextValue = !(current?.isFavorite ?: false)
        val entity = (current ?: meta.toLibraryEntity(profileId)).copy(
            isFavorite = nextValue,
            updatedAt = System.currentTimeMillis()
        )
        upsertOrPrune(entity)
        return nextValue
    }

    suspend fun setWatched(profileId: String, meta: MetaDetail, watched: Boolean) {
        val current = libraryDao.getItem(profileId, meta.id, meta.type)
        val entity = (current ?: meta.toLibraryEntity(profileId)).copy(
            isWatched = watched,
            updatedAt = System.currentTimeMillis()
        )
        upsertOrPrune(entity)
    }

    suspend fun removeFromLibrary(profileId: String, contentId: String, type: String) {
        libraryDao.delete(profileId, contentId, type)
    }

    suspend fun saveProgress(
        profileId: String,
        contentId: String,
        type: String,
        episodeId: String?,
        episodeLabel: String?,
        title: String,
        poster: String?,
        background: String?,
        positionMs: Long,
        durationMs: Long
    ) {
        val completed = durationMs > 0L && positionMs.toDouble() / durationMs.toDouble() >= 0.92
        val progressKey = episodeId?.takeIf { it.isNotBlank() } ?: "main"
        progressDao.upsert(
            WatchProgressEntity(
                profileId = profileId,
                contentId = contentId,
                progressKey = progressKey,
                type = type,
                episodeId = episodeId,
                episodeLabel = episodeLabel,
                title = title,
                poster = poster,
                background = background,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                completed = completed,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getProgressForPlayback(
        profileId: String,
        contentId: String,
        episodeId: String?
    ): WatchProgress? {
        val key = episodeId?.takeIf { it.isNotBlank() } ?: "main"
        return progressDao.getProgress(profileId, contentId, key)?.toDomain()
    }

    suspend fun clearWatchHistory(profileId: String) {
        progressDao.clearForProfile(profileId)
    }

    suspend fun createCollection(profileId: String, name: String): CustomCollection {
        val clean = name.trim().ifBlank { "Collection" }
        val entity = CollectionEntity(
            id = UUID.randomUUID().toString(),
            profileId = profileId,
            name = clean,
            createdAt = System.currentTimeMillis()
        )
        collectionDao.upsertCollection(entity)
        return CustomCollection(entity.id, entity.profileId, entity.name, entity.createdAt)
    }

    suspend fun addToCollection(profileId: String, collectionId: String, meta: MetaDetail) {
        val existing = libraryDao.getItem(profileId, meta.id, meta.type)
        if (existing == null) {
            libraryDao.upsert(meta.toLibraryEntity(profileId).copy(inWatchlist = true))
        }
        collectionDao.addItemToCollection(
            CollectionItemEntity(
                collectionId = collectionId,
                contentId = meta.id,
                type = meta.type,
                addedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeFromCollection(collectionId: String, contentId: String, type: String) {
        collectionDao.removeItemFromCollection(collectionId, contentId, type)
    }

    suspend fun deleteCollection(collectionId: String) {
        collectionDao.deleteItemsForCollection(collectionId)
        collectionDao.deleteCollection(collectionId)
    }

    suspend fun recordSearchQuery(profileId: String, query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        searchHistoryDao.deleteByQuery(profileId, clean)
        searchHistoryDao.insert(
            SearchHistoryEntity(
                profileId = profileId,
                query = clean,
                searchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearSearchHistory(profileId: String) {
        searchHistoryDao.clearForProfile(profileId)
    }

    private suspend fun upsertOrPrune(entity: LibraryItemEntity) {
        if (!entity.inWatchlist && !entity.isFavorite && !entity.isWatched) {
            libraryDao.delete(entity.profileId, entity.contentId, entity.type)
        } else {
            libraryDao.upsert(entity)
        }
    }

    private fun MetaDetail.toLibraryEntity(profileId: String) = LibraryItemEntity(
        profileId = profileId,
        contentId = id,
        type = type,
        name = name,
        poster = poster,
        background = background,
        releaseInfo = releaseInfo,
        rating = rating,
        inWatchlist = false,
        isFavorite = false,
        isWatched = false,
        updatedAt = System.currentTimeMillis()
    )

    private fun LibraryItemEntity.toDomain() = LibraryEntry(
        profileId = profileId,
        contentId = contentId,
        type = type,
        name = name,
        poster = poster,
        background = background,
        releaseInfo = releaseInfo,
        rating = rating,
        inWatchlist = inWatchlist,
        isFavorite = isFavorite,
        isWatched = isWatched,
        updatedAt = updatedAt
    )

    private fun WatchProgressEntity.toDomain() = WatchProgress(
        profileId = profileId,
        contentId = contentId,
        type = type,
        episodeId = episodeId,
        episodeLabel = episodeLabel,
        title = title,
        poster = poster,
        background = background,
        positionMs = positionMs,
        durationMs = durationMs,
        completed = completed,
        lastPlayedAt = lastPlayedAt
    )
}
