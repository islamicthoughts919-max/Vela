package com.velamedia.tv.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.velamedia.tv.core.network.StremioHttpClient
import com.velamedia.tv.core.storage.SettingsDataStore
import com.velamedia.tv.core.storage.VelaDatabase
import com.velamedia.tv.data.addons.AddonRepository
import com.velamedia.tv.data.catalog.CatalogRepository
import com.velamedia.tv.data.library.LibraryRepository
import com.velamedia.tv.data.profiles.ProfileRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(application: Application) {
    val database: VelaDatabase = VelaDatabase.getInstance(application)
    val settingsStore: SettingsDataStore = SettingsDataStore(application)

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    val stremioClient: StremioHttpClient = StremioHttpClient(okHttpClient)

    val addonRepository: AddonRepository = AddonRepository(
        addonDao = database.addonDao(),
        httpClient = stremioClient
    )

    val catalogRepository: CatalogRepository = CatalogRepository(
        addonRepository = addonRepository,
        httpClient = stremioClient,
        metaCacheDao = database.metaCacheDao()
    )

    val profileRepository: ProfileRepository = ProfileRepository(
        profileDao = database.profileDao()
    )

    val libraryRepository: LibraryRepository = LibraryRepository(
        libraryDao = database.libraryDao(),
        progressDao = database.watchProgressDao(),
        collectionDao = database.collectionDao(),
        searchHistoryDao = database.searchHistoryDao()
    )
}

class VelaApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.22)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("vela_image_cache"))
                    .maxSizeBytes(128L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
