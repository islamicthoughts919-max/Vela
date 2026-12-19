package com.velamedia.tv.core.storage

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarColorHex: Long,
    val avatarInitials: String,
    val pinHash: String?,
    val createdAt: Long
)

@Entity(tableName = "installed_addons")
data class InstalledAddonEntity(
    @PrimaryKey val manifestUrl: String,
    val addonId: String,
    val name: String,
    val version: String,
    val description: String,
    val logo: String?,
    val manifestJson: String,
    val enabled: Boolean,
    val priority: Int,
    val lastSyncedAt: Long,
    val lastError: String?
)

@Entity(
    tableName = "library_items",
    primaryKeys = ["profileId", "contentId", "type"],
    indices = [Index("profileId"), Index("updatedAt")]
)
data class LibraryItemEntity(
    val profileId: String,
    val contentId: String,
    val type: String,
    val name: String,
    val poster: String?,
    val background: String?,
    val releaseInfo: String?,
    val rating: String?,
    val inWatchlist: Boolean,
    val isFavorite: Boolean,
    val isWatched: Boolean,
    val updatedAt: Long
)

@Entity(
    tableName = "watch_progress",
    primaryKeys = ["profileId", "contentId", "progressKey"],
    indices = [Index("profileId"), Index("lastPlayedAt")]
)
data class WatchProgressEntity(
    val profileId: String,
    val contentId: String,
    val progressKey: String, // "movie" or episodeId
    val type: String,
    val episodeId: String?,
    val episodeLabel: String?,
    val title: String,
    val poster: String?,
    val background: String?,
    val positionMs: Long,
    val durationMs: Long,
    val completed: Boolean,
    val lastPlayedAt: Long
)

@Entity(
    tableName = "collections",
    indices = [Index("profileId")]
)
data class CollectionEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val name: String,
    val createdAt: Long
)

@Entity(
    tableName = "collection_items",
    primaryKeys = ["collectionId", "contentId", "type"]
)
data class CollectionItemEntity(
    val collectionId: String,
    val contentId: String,
    val type: String,
    val addedAt: Long
)

@Entity(
    tableName = "search_history",
    indices = [Index("profileId"), Index("searchedAt")]
)
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val query: String,
    val searchedAt: Long
)

@Entity(
    tableName = "meta_cache",
    primaryKeys = ["type", "contentId"]
)
data class MetaCacheEntity(
    val type: String,
    val contentId: String,
    val jsonPayload: String,
    val sourceAddonName: String?,
    val cachedAt: Long
)
