package com.velamedia.tv.core.models

enum class ExperienceMode(val label: String, val subtitle: String) {
    ESSENTIAL("Essential Mode", "Streamlined navigation, recommended playback defaults, and simple source setup."),
    ADVANCED("Advanced Mode", "Full customization, catalog priority controls, cache tuning, and diagnostics.")
}

enum class AccentPreset(val label: String, val primaryHex: Long, val secondaryHex: Long) {
    AURORA_TEAL("Aurora Teal", 0xFF75DED2, 0xFF8CA8FF),
    ICE_BLUE("Ice Blue", 0xFF7CC4FF, 0xFFA2B6FF),
    GLACIER_MINT("Glacier Mint", 0xFF6CE5C2, 0xFF7DC8FF),
    PERIWINKLE("Periwinkle", 0xFF9FB4FF, 0xFF75DED2)
}

enum class GlassIntensity(val label: String, val surfaceAlpha: Float, val borderAlpha: Float) {
    SUBTLE("Subtle", 0.56f, 0.09f),
    BALANCED("Balanced", 0.68f, 0.12f),
    FROSTED("Deep Frost", 0.80f, 0.16f)
}

enum class PosterSize(val label: String, val widthDp: Int) {
    COMPACT("Compact", 142),
    STANDARD("Standard", 168),
    LARGE("Large", 196)
}

enum class CornerRadiusPreset(val label: String, val radiusDp: Int) {
    CRISP("Crisp", 10),
    ROUNDED("Rounded", 16),
    SOFT("Soft", 22)
}

enum class HomeLayoutStyle(val label: String) {
    CINEMATIC("Cinematic Hero"),
    COMPACT("Compact Rows")
}

enum class SidebarBehavior(val label: String) {
    AUTO("Expand on Focus"),
    ALWAYS_EXPANDED("Always Expanded"),
    COMPACT("Icons Only")
}

enum class ContentDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    COMPACT("Dense")
}

enum class PreferredPlayerMode(val label: String) {
    INTERNAL("Built-in Media3"),
    EXTERNAL_PROMPT("Ask External Player")
}

enum class AspectRatioMode(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    ZOOM("Zoom"),
    SIXTEEN_NINE("16:9")
}

enum class SubtitleSizePreset(val label: String, val textSizeSp: Float) {
    SMALL("Small", 16f),
    MEDIUM("Medium", 21f),
    LARGE("Large", 26f)
}

enum class SubtitleBackgroundPreset(val label: String, val alpha: Float) {
    NONE("None", 0f),
    SOFT("Translucent", 0.45f),
    SOLID("High Contrast", 0.82f)
}

data class UserProfile(
    val id: String,
    val name: String,
    val avatarColorHex: Long = 0xFF75DED2,
    val avatarInitials: String = "V",
    val pinHash: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasPin: Boolean get() = !pinHash.isNullOrBlank()
}

data class LibraryEntry(
    val profileId: String,
    val contentId: String,
    val type: String,
    val name: String,
    val poster: String?,
    val background: String?,
    val releaseInfo: String?,
    val rating: String?,
    val inWatchlist: Boolean = false,
    val isFavorite: Boolean = false,
    val isWatched: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class WatchProgress(
    val profileId: String,
    val contentId: String,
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
) {
    val fraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingMinutes: Int?
        get() {
            if (durationMs <= 0L || positionMs >= durationMs) return null
            return (((durationMs - positionMs) / 60_000L).toInt()).coerceAtLeast(1)
        }
}

data class CustomCollection(
    val id: String,
    val profileId: String,
    val name: String,
    val createdAt: Long,
    val items: List<LibraryEntry> = emptyList()
)

data class SearchHistoryEntry(
    val id: Long = 0,
    val profileId: String,
    val query: String,
    val searchedAt: Long
)

data class UserSettings(
    val onboardingCompleted: Boolean = false,
    val activeProfileId: String = "default",
    val experienceMode: ExperienceMode = ExperienceMode.ESSENTIAL,
    val accentPreset: AccentPreset = AccentPreset.AURORA_TEAL,
    val glassIntensity: GlassIntensity = GlassIntensity.BALANCED,
    val darkAmoledTheme: Boolean = false,
    val posterSize: PosterSize = PosterSize.STANDARD,
    val cornerRadius: CornerRadiusPreset = CornerRadiusPreset.ROUNDED,
    val backgroundDimming: Float = 0.55f,
    val animationsEnabled: Boolean = true,
    val homeLayout: HomeLayoutStyle = HomeLayoutStyle.CINEMATIC,
    val sidebarBehavior: SidebarBehavior = SidebarBehavior.AUTO,
    val contentDensity: ContentDensity = ContentDensity.COMFORTABLE,
    val preferredPlayer: PreferredPlayerMode = PreferredPlayerMode.INTERNAL,
    val autoSelectStream: Boolean = false,
    val resumePlayback: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val defaultAspectRatio: AspectRatioMode = AspectRatioMode.FIT,
    val preferredSubtitleLang: String = "eng",
    val secondarySubtitleLang: String = "spa",
    val subtitleSize: SubtitleSizePreset = SubtitleSizePreset.MEDIUM,
    val subtitleBackground: SubtitleBackgroundPreset = SubtitleBackgroundPreset.SOFT,
    val subtitlesEnabledByDefault: Boolean = true,
    val autoProgressUpdates: Boolean = true,
    val networkTimeoutSeconds: Int = 25,
    val streamTimeoutSeconds: Int = 45,
    val allowLocalHttpAddons: Boolean = false,
    val imageCacheMb: Int = 128
)
