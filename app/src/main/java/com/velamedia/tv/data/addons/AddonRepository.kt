package com.velamedia.tv.data.addons

import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.ResourceResult
import com.velamedia.tv.core.network.StremioHttpClient
import com.velamedia.tv.core.network.StremioProtocolParser
import com.velamedia.tv.core.storage.AddonDao
import com.velamedia.tv.core.storage.InstalledAddonEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AddonRepository(
    private val addonDao: AddonDao,
    private val httpClient: StremioHttpClient
) {
    val addonsFlow: Flow<List<InstalledAddon>> = addonDao.observeAll().map { entities ->
        entities.mapNotNull { it.toDomainOrNull() }
    }

    suspend fun getEnabledAddons(): List<InstalledAddon> =
        addonDao.getAll().filter { it.enabled }.mapNotNull { it.toDomainOrNull() }

    suspend fun installAddon(
        rawUrl: String,
        timeoutSeconds: Int,
        allowLocalHttp: Boolean
    ): ResourceResult<InstalledAddon> {
        val normalized = httpClient.normalizeAndValidateManifestUrl(rawUrl, allowLocalHttp)
            .getOrElse { return ResourceResult.Error(it.message ?: "Invalid manifest URL.", it) }

        return when (val result = httpClient.fetchManifest(normalized, timeoutSeconds)) {
            is ResourceResult.Error -> result
            is ResourceResult.Success -> {
                val (manifest, rawJson) = result.data
                val existing = addonDao.getByUrl(normalized)
                val maxPriority = addonDao.getAll().maxOfOrNull { it.priority } ?: -1
                val entity = InstalledAddonEntity(
                    manifestUrl = normalized,
                    addonId = manifest.id,
                    name = manifest.name,
                    version = manifest.version,
                    description = manifest.description,
                    logo = manifest.logo,
                    manifestJson = rawJson,
                    enabled = existing?.enabled ?: true,
                    priority = existing?.priority ?: (maxPriority + 1),
                    lastSyncedAt = System.currentTimeMillis(),
                    lastError = null
                )
                addonDao.upsert(entity)
                val domain = InstalledAddon(
                    manifestUrl = entity.manifestUrl,
                    manifest = manifest,
                    enabled = entity.enabled,
                    priority = entity.priority,
                    lastSyncedAt = entity.lastSyncedAt,
                    lastError = null
                )
                ResourceResult.Success(domain)
            }
        }
    }

    suspend fun refreshAddon(
        manifestUrl: String,
        timeoutSeconds: Int
    ): ResourceResult<InstalledAddon> {
        val existing = addonDao.getByUrl(manifestUrl)
            ?: return ResourceResult.Error("Add-on is not installed.")
        return when (val result = httpClient.fetchManifest(manifestUrl, timeoutSeconds)) {
            is ResourceResult.Error -> {
                addonDao.setError(manifestUrl, result.message)
                result
            }
            is ResourceResult.Success -> {
                val (manifest, rawJson) = result.data
                val updated = existing.copy(
                    addonId = manifest.id,
                    name = manifest.name,
                    version = manifest.version,
                    description = manifest.description,
                    logo = manifest.logo,
                    manifestJson = rawJson,
                    lastSyncedAt = System.currentTimeMillis(),
                    lastError = null
                )
                addonDao.upsert(updated)
                ResourceResult.Success(
                    InstalledAddon(
                        manifestUrl = updated.manifestUrl,
                        manifest = manifest,
                        enabled = updated.enabled,
                        priority = updated.priority,
                        lastSyncedAt = updated.lastSyncedAt,
                        lastError = null
                    )
                )
            }
        }
    }

    suspend fun setEnabled(manifestUrl: String, enabled: Boolean) =
        addonDao.setEnabled(manifestUrl, enabled)

    suspend fun removeAddon(manifestUrl: String) =
        addonDao.deleteByUrl(manifestUrl)

    suspend fun moveAddon(manifestUrl: String, direction: Int) {
        val current = addonDao.getAll().sortedBy { it.priority }.toMutableList()
        val index = current.indexOfFirst { it.manifestUrl == manifestUrl }
        val target = index + direction
        if (index < 0 || target !in current.indices) return
        val item = current.removeAt(index)
        current.add(target, item)
        current.forEachIndexed { idx, entity ->
            addonDao.setPriority(entity.manifestUrl, idx)
        }
    }

    private fun InstalledAddonEntity.toDomainOrNull(): InstalledAddon? {
        val parsed = StremioProtocolParser.parseManifest(manifestJson).getOrNull() ?: return null
        return InstalledAddon(
            manifestUrl = manifestUrl,
            manifest = parsed,
            enabled = enabled,
            priority = priority,
            lastSyncedAt = lastSyncedAt,
            lastError = lastError
        )
    }
}
