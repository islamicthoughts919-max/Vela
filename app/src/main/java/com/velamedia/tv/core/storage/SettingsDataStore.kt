package com.velamedia.tv.core.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.velamedia.tv.core.models.AccentPreset
import com.velamedia.tv.core.models.AspectRatioMode
import com.velamedia.tv.core.models.ContentDensity
import com.velamedia.tv.core.models.CornerRadiusPreset
import com.velamedia.tv.core.models.ExperienceMode
import com.velamedia.tv.core.models.GlassIntensity
import com.velamedia.tv.core.models.HomeLayoutStyle
import com.velamedia.tv.core.models.PosterSize
import com.velamedia.tv.core.models.PreferredPlayerMode
import com.velamedia.tv.core.models.SidebarBehavior
import com.velamedia.tv.core.models.SubtitleBackgroundPreset
import com.velamedia.tv.core.models.SubtitleSizePreset
import com.velamedia.tv.core.models.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.velaSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "vela_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val EXPERIENCE_MODE = stringPreferencesKey("experience_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val GLASS_INTENSITY = stringPreferencesKey("glass_intensity")
        val DARK_AMOLED = booleanPreferencesKey("dark_amoled")
        val POSTER_SIZE = stringPreferencesKey("poster_size")
        val CORNER_RADIUS = stringPreferencesKey("corner_radius")
        val BG_DIMMING = floatPreferencesKey("bg_dimming")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val HOME_LAYOUT = stringPreferencesKey("home_layout")
        val SIDEBAR_BEHAVIOR = stringPreferencesKey("sidebar_behavior")
        val CONTENT_DENSITY = stringPreferencesKey("content_density")
        val PREFERRED_PLAYER = stringPreferencesKey("preferred_player")
        val AUTO_SELECT_STREAM = booleanPreferencesKey("auto_select_stream")
        val RESUME_PLAYBACK = booleanPreferencesKey("resume_playback")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect")
        val PREFERRED_SUB_LANG = stringPreferencesKey("preferred_sub_lang")
        val SECONDARY_SUB_LANG = stringPreferencesKey("secondary_sub_lang")
        val SUB_SIZE = stringPreferencesKey("sub_size")
        val SUB_BG = stringPreferencesKey("sub_bg")
        val SUBS_ENABLED_DEFAULT = booleanPreferencesKey("subs_enabled_default")
        val AUTO_PROGRESS = booleanPreferencesKey("auto_progress")
        val NETWORK_TIMEOUT = intPreferencesKey("network_timeout")
        val STREAM_TIMEOUT = intPreferencesKey("stream_timeout")
        val ALLOW_LOCAL_HTTP = booleanPreferencesKey("allow_local_http")
        val IMAGE_CACHE_MB = intPreferencesKey("image_cache_mb")
    }

    val settingsFlow: Flow<UserSettings> = context.velaSettingsDataStore.data.map { prefs ->
        UserSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "default",
            experienceMode = enumOrDefault(prefs[Keys.EXPERIENCE_MODE], ExperienceMode.ESSENTIAL),
            accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AURORA_TEAL),
            glassIntensity = enumOrDefault(prefs[Keys.GLASS_INTENSITY], GlassIntensity.BALANCED),
            darkAmoledTheme = prefs[Keys.DARK_AMOLED] ?: false,
            posterSize = enumOrDefault(prefs[Keys.POSTER_SIZE], PosterSize.STANDARD),
            cornerRadius = enumOrDefault(prefs[Keys.CORNER_RADIUS], CornerRadiusPreset.ROUNDED),
            backgroundDimming = (prefs[Keys.BG_DIMMING] ?: 0.55f).coerceIn(0.2f, 0.9f),
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            homeLayout = enumOrDefault(prefs[Keys.HOME_LAYOUT], HomeLayoutStyle.CINEMATIC),
            sidebarBehavior = enumOrDefault(prefs[Keys.SIDEBAR_BEHAVIOR], SidebarBehavior.AUTO),
            contentDensity = enumOrDefault(prefs[Keys.CONTENT_DENSITY], ContentDensity.COMFORTABLE),
            preferredPlayer = enumOrDefault(prefs[Keys.PREFERRED_PLAYER], PreferredPlayerMode.INTERNAL),
            autoSelectStream = prefs[Keys.AUTO_SELECT_STREAM] ?: false,
            resumePlayback = prefs[Keys.RESUME_PLAYBACK] ?: true,
            defaultPlaybackSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            defaultAspectRatio = enumOrDefault(prefs[Keys.DEFAULT_ASPECT], AspectRatioMode.FIT),
            preferredSubtitleLang = prefs[Keys.PREFERRED_SUB_LANG] ?: "eng",
            secondarySubtitleLang = prefs[Keys.SECONDARY_SUB_LANG] ?: "spa",
            subtitleSize = enumOrDefault(prefs[Keys.SUB_SIZE], SubtitleSizePreset.MEDIUM),
            subtitleBackground = enumOrDefault(prefs[Keys.SUB_BG], SubtitleBackgroundPreset.SOFT),
            subtitlesEnabledByDefault = prefs[Keys.SUBS_ENABLED_DEFAULT] ?: true,
            autoProgressUpdates = prefs[Keys.AUTO_PROGRESS] ?: true,
            networkTimeoutSeconds = (prefs[Keys.NETWORK_TIMEOUT] ?: 25).coerceIn(5, 90),
            streamTimeoutSeconds = (prefs[Keys.STREAM_TIMEOUT] ?: 45).coerceIn(15, 90),
            allowLocalHttpAddons = prefs[Keys.ALLOW_LOCAL_HTTP] ?: false,
            imageCacheMb = (prefs[Keys.IMAGE_CACHE_MB] ?: 128).coerceIn(32, 512)
        )
    }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.velaSettingsDataStore.edit { prefs ->
            val current = UserSettings(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "default",
                experienceMode = enumOrDefault(prefs[Keys.EXPERIENCE_MODE], ExperienceMode.ESSENTIAL),
                accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AURORA_TEAL),
                glassIntensity = enumOrDefault(prefs[Keys.GLASS_INTENSITY], GlassIntensity.BALANCED),
                darkAmoledTheme = prefs[Keys.DARK_AMOLED] ?: false,
                posterSize = enumOrDefault(prefs[Keys.POSTER_SIZE], PosterSize.STANDARD),
                cornerRadius = enumOrDefault(prefs[Keys.CORNER_RADIUS], CornerRadiusPreset.ROUNDED),
                backgroundDimming = prefs[Keys.BG_DIMMING] ?: 0.55f,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
                homeLayout = enumOrDefault(prefs[Keys.HOME_LAYOUT], HomeLayoutStyle.CINEMATIC),
                sidebarBehavior = enumOrDefault(prefs[Keys.SIDEBAR_BEHAVIOR], SidebarBehavior.AUTO),
                contentDensity = enumOrDefault(prefs[Keys.CONTENT_DENSITY], ContentDensity.COMFORTABLE),
                preferredPlayer = enumOrDefault(prefs[Keys.PREFERRED_PLAYER], PreferredPlayerMode.INTERNAL),
                autoSelectStream = prefs[Keys.AUTO_SELECT_STREAM] ?: false,
                resumePlayback = prefs[Keys.RESUME_PLAYBACK] ?: true,
                defaultPlaybackSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
                defaultAspectRatio = enumOrDefault(prefs[Keys.DEFAULT_ASPECT], AspectRatioMode.FIT),
                preferredSubtitleLang = prefs[Keys.PREFERRED_SUB_LANG] ?: "eng",
                secondarySubtitleLang = prefs[Keys.SECONDARY_SUB_LANG] ?: "spa",
                subtitleSize = enumOrDefault(prefs[Keys.SUB_SIZE], SubtitleSizePreset.MEDIUM),
                subtitleBackground = enumOrDefault(prefs[Keys.SUB_BG], SubtitleBackgroundPreset.SOFT),
                subtitlesEnabledByDefault = prefs[Keys.SUBS_ENABLED_DEFAULT] ?: true,
                autoProgressUpdates = prefs[Keys.AUTO_PROGRESS] ?: true,
                networkTimeoutSeconds = prefs[Keys.NETWORK_TIMEOUT] ?: 25,
                streamTimeoutSeconds = prefs[Keys.STREAM_TIMEOUT] ?: 45,
                allowLocalHttpAddons = prefs[Keys.ALLOW_LOCAL_HTTP] ?: false,
                imageCacheMb = prefs[Keys.IMAGE_CACHE_MB] ?: 128
            )
            val next = transform(current)
            prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            prefs[Keys.ACTIVE_PROFILE_ID] = next.activeProfileId
            prefs[Keys.EXPERIENCE_MODE] = next.experienceMode.name
            prefs[Keys.ACCENT_PRESET] = next.accentPreset.name
            prefs[Keys.GLASS_INTENSITY] = next.glassIntensity.name
            prefs[Keys.DARK_AMOLED] = next.darkAmoledTheme
            prefs[Keys.POSTER_SIZE] = next.posterSize.name
            prefs[Keys.CORNER_RADIUS] = next.cornerRadius.name
            prefs[Keys.BG_DIMMING] = next.backgroundDimming
            prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
            prefs[Keys.HOME_LAYOUT] = next.homeLayout.name
            prefs[Keys.SIDEBAR_BEHAVIOR] = next.sidebarBehavior.name
            prefs[Keys.CONTENT_DENSITY] = next.contentDensity.name
            prefs[Keys.PREFERRED_PLAYER] = next.preferredPlayer.name
            prefs[Keys.AUTO_SELECT_STREAM] = next.autoSelectStream
            prefs[Keys.RESUME_PLAYBACK] = next.resumePlayback
            prefs[Keys.DEFAULT_SPEED] = next.defaultPlaybackSpeed
            prefs[Keys.DEFAULT_ASPECT] = next.defaultAspectRatio.name
            prefs[Keys.PREFERRED_SUB_LANG] = next.preferredSubtitleLang
            prefs[Keys.SECONDARY_SUB_LANG] = next.secondarySubtitleLang
            prefs[Keys.SUB_SIZE] = next.subtitleSize.name
            prefs[Keys.SUB_BG] = next.subtitleBackground.name
            prefs[Keys.SUBS_ENABLED_DEFAULT] = next.subtitlesEnabledByDefault
            prefs[Keys.AUTO_PROGRESS] = next.autoProgressUpdates
            prefs[Keys.NETWORK_TIMEOUT] = next.networkTimeoutSeconds
            prefs[Keys.STREAM_TIMEOUT] = next.streamTimeoutSeconds
            prefs[Keys.ALLOW_LOCAL_HTTP] = next.allowLocalHttpAddons
            prefs[Keys.IMAGE_CACHE_MB] = next.imageCacheMb
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
