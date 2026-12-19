package com.velamedia.tv.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.Coil
import com.velamedia.tv.core.models.AccentPreset
import com.velamedia.tv.core.models.AspectRatioMode
import com.velamedia.tv.core.models.ContentDensity
import com.velamedia.tv.core.models.CornerRadiusPreset
import com.velamedia.tv.core.models.ExperienceMode
import com.velamedia.tv.core.models.GlassIntensity
import com.velamedia.tv.core.models.HomeLayoutStyle
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.PosterSize
import com.velamedia.tv.core.models.PreferredPlayerMode
import com.velamedia.tv.core.models.SidebarBehavior
import com.velamedia.tv.core.models.SubtitleBackgroundPreset
import com.velamedia.tv.core.models.SubtitleSizePreset
import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassChip
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.GlassSettingsPanel

private enum class SettingsSection(val label: String, val icon: ImageVector, val advancedOnly: Boolean = false) {
    ACCOUNT("Account & Mode", Icons.Rounded.AccountCircle),
    PROFILES("Profiles", Icons.Rounded.People),
    APPEARANCE("Appearance", Icons.Rounded.Palette),
    LAYOUT("Layout", Icons.Rounded.Dashboard, advancedOnly = true),
    ADDONS("Add-ons", Icons.Rounded.Extension),
    PLAYBACK("Playback", Icons.Rounded.PlayCircle),
    SUBTITLES("Subtitles", Icons.Rounded.Subtitles),
    LIBRARY("Library", Icons.Rounded.VideoLibrary),
    ADVANCED("Advanced", Icons.Rounded.Build, advancedOnly = true)
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    profiles: List<UserProfile>,
    addons: List<InstalledAddon>,
    metaCacheCount: Int,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onSelectProfile: (UserProfile) -> Unit,
    onCreateProfile: (String, Long, String?) -> Unit,
    onUpdateProfilePin: (String, String?) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onOpenAddons: () -> Unit,
    onRefreshCatalogs: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onClearMetaCache: () -> Unit,
    onShowMessage: (String, Boolean) -> Unit
) {
    val tokens = VelaTheme.tokens
    val context = LocalContext.current
    val visibleSections = remember(settings.experienceMode) {
        if (settings.experienceMode == ExperienceMode.ADVANCED) SettingsSection.entries
        else SettingsSection.entries.filter { !it.advancedOnly }
    }
    var activeSection by remember { mutableStateOf(SettingsSection.ACCOUNT) }
    var showCreateProfile by remember { mutableStateOf(false) }
    var pinTarget by remember { mutableStateOf<UserProfile?>(null) }
    var confirmClearHistory by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Left category list
        LazyColumn(
            modifier = Modifier.width(240.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Settings",
                    style = MaterialTheme.typography.displayMedium,
                    color = tokens.textPrimary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            items(visibleSections) { sec ->
                GlassCard(
                    onClick = { activeSection = sec },
                    selected = activeSection == sec,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = sec.icon,
                            contentDescription = null,
                            tint = if (activeSection == sec) tokens.accentPrimary else tokens.textSecondary
                        )
                        Text(
                            text = sec.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (activeSection == sec) tokens.textPrimary else tokens.textSecondary
                        )
                    }
                }
            }
        }

        // Right settings panel
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            item(key = activeSection.name) {
                when (activeSection) {
                    SettingsSection.ACCOUNT -> {
                        GlassSettingsPanel(
                            title = "Experience Mode & Local Account",
                            subtitle = "VELA TV runs completely locally with no mandatory sign-in."
                        ) {
                            Text("Experience Mode", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ExperienceMode.entries.forEach { mode ->
                                    GlassChip(
                                        text = mode.label,
                                        selected = settings.experienceMode == mode,
                                        onClick = {
                                            onUpdateSettings { it.copy(experienceMode = mode) }
                                            if (mode == ExperienceMode.ESSENTIAL && activeSection.advancedOnly) {
                                                activeSection = SettingsSection.ACCOUNT
                                            }
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Sync status: Local-only storage (Room + DataStore). Optional cloud sync and Trakt OAuth are intentionally disabled until server credentials are configured.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        }
                    }

                    SettingsSection.PROFILES -> {
                        GlassSettingsPanel(
                            title = "Viewer Profiles",
                            subtitle = "Each profile maintains its own watchlist, history, and playback progress."
                        ) {
                            profiles.forEach { profile ->
                                GlassCard(
                                    onClick = { onSelectProfile(profile) },
                                    selected = profile.id == settings.activeProfileId,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(profile.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                                            Text(
                                                if (profile.hasPin) "PIN protected" else "No PIN set",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (profile.hasPin) tokens.accentPrimary else tokens.textMuted
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassIconButton(
                                                icon = Icons.Rounded.Lock,
                                                contentDescription = "Set profile PIN",
                                                onClick = { pinTarget = profile }
                                            )
                                            if (profiles.size > 1) {
                                                GlassIconButton(
                                                    icon = Icons.Rounded.Delete,
                                                    contentDescription = "Delete profile",
                                                    danger = true,
                                                    onClick = { onDeleteProfile(profile.id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            GlassButton(
                                text = "Add Profile",
                                icon = Icons.Rounded.Add,
                                primary = true,
                                onClick = { showCreateProfile = true }
                            )
                        }
                    }

                    SettingsSection.APPEARANCE -> {
                        GlassSettingsPanel(
                            title = "Appearance & Frosted Glass",
                            subtitle = "Customize translucency, accent lighting, card geometry, and motion."
                        ) {
                            SettingToggleRow("Deep AMOLED Dark Background", settings.darkAmoledTheme) { checked ->
                                onUpdateSettings { it.copy(darkAmoledTheme = checked) }
                            }
                            SettingToggleRow("Focus & Transition Animations", settings.animationsEnabled) { checked ->
                                onUpdateSettings { it.copy(animationsEnabled = checked) }
                            }
                            SettingEnumRow("Glass Intensity", GlassIntensity.entries, settings.glassIntensity, { it.label }) { v ->
                                onUpdateSettings { it.copy(glassIntensity = v) }
                            }
                            SettingEnumRow("Accent Color", AccentPreset.entries, settings.accentPreset, { it.label }) { v ->
                                onUpdateSettings { it.copy(accentPreset = v) }
                            }
                            SettingEnumRow("Poster Size", PosterSize.entries, settings.posterSize, { it.label }) { v ->
                                onUpdateSettings { it.copy(posterSize = v) }
                            }
                            SettingEnumRow("Card Corner Radius", CornerRadiusPreset.entries, settings.cornerRadius, { it.label }) { v ->
                                onUpdateSettings { it.copy(cornerRadius = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Hero Background Dimming (${(settings.backgroundDimming * 100).toInt()}%)",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary
                            )
                            Slider(
                                value = settings.backgroundDimming,
                                onValueChange = { d -> onUpdateSettings { it.copy(backgroundDimming = d) } },
                                valueRange = 0.2f..0.9f,
                                colors = SliderDefaults.colors(
                                    thumbColor = tokens.accentPrimary,
                                    activeTrackColor = tokens.accentPrimary
                                )
                            )
                        }
                    }

                    SettingsSection.LAYOUT -> {
                        GlassSettingsPanel(
                            title = "Home & Navigation Layout",
                            subtitle = "Tune sidebar behavior and catalog presentation density."
                        ) {
                            SettingEnumRow("Home Layout", HomeLayoutStyle.entries, settings.homeLayout, { it.label }) { v ->
                                onUpdateSettings { it.copy(homeLayout = v) }
                            }
                            SettingEnumRow("Navigation Rail", SidebarBehavior.entries, settings.sidebarBehavior, { it.label }) { v ->
                                onUpdateSettings { it.copy(sidebarBehavior = v) }
                            }
                            SettingEnumRow("Content Density", ContentDensity.entries, settings.contentDensity, { it.label }) { v ->
                                onUpdateSettings { it.copy(contentDensity = v) }
                            }
                        }
                    }

                    SettingsSection.ADDONS -> {
                        GlassSettingsPanel(
                            title = "Add-ons Management",
                            subtitle = "${addons.count { it.enabled }} enabled · ${addons.size} total installed"
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassButton(text = "Open Add-ons", primary = true, onClick = onOpenAddons)
                                GlassButton(text = "Refresh All Catalogs", onClick = {
                                    onRefreshCatalogs()
                                    onShowMessage("Refreshing catalogs…", false)
                                })
                            }
                        }
                    }

                    SettingsSection.PLAYBACK -> {
                        GlassSettingsPanel(
                            title = "Playback & Media3 Engine",
                            subtitle = "Control resume behavior, default speed, aspect ratio, and stream selection."
                        ) {
                            SettingEnumRow("Preferred Player", PreferredPlayerMode.entries, settings.preferredPlayer, { it.label }) { v ->
                                onUpdateSettings { it.copy(preferredPlayer = v) }
                            }
                            SettingToggleRow("Auto-select First Playable Stream", settings.autoSelectStream) { checked ->
                                onUpdateSettings { it.copy(autoSelectStream = checked) }
                            }
                            SettingToggleRow("Resume Playback from Saved Position", settings.resumePlayback) { checked ->
                                onUpdateSettings { it.copy(resumePlayback = checked) }
                            }
                            SettingEnumRow("Default Aspect Ratio", AspectRatioMode.entries, settings.defaultAspectRatio, { it.label }) { v ->
                                onUpdateSettings { it.copy(defaultAspectRatio = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Default Playback Speed", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                                    GlassChip(
                                        text = "${spd}x",
                                        selected = settings.defaultPlaybackSpeed == spd,
                                        onClick = { onUpdateSettings { it.copy(defaultPlaybackSpeed = spd) } }
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "Stream Resolution Timeout: ${settings.streamTimeoutSeconds}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary
                            )
                            Slider(
                                value = settings.streamTimeoutSeconds.toFloat(),
                                onValueChange = { s -> onUpdateSettings { it.copy(streamTimeoutSeconds = s.toInt()) } },
                                valueRange = 15f..90f,
                                colors = SliderDefaults.colors(
                                    thumbColor = tokens.accentPrimary,
                                    activeTrackColor = tokens.accentPrimary
                                )
                            )
                        }
                    }

                    SettingsSection.SUBTITLES -> {
                        GlassSettingsPanel(
                            title = "Subtitles",
                            subtitle = "Preferences apply to both embedded and add-on subtitle tracks."
                        ) {
                            SettingToggleRow("Enable Subtitles by Default", settings.subtitlesEnabledByDefault) { checked ->
                                onUpdateSettings { it.copy(subtitlesEnabledByDefault = checked) }
                            }
                            SettingEnumRow("Subtitle Size", SubtitleSizePreset.entries, settings.subtitleSize, { it.label }) { v ->
                                onUpdateSettings { it.copy(subtitleSize = v) }
                            }
                            SettingEnumRow("Subtitle Background", SubtitleBackgroundPreset.entries, settings.subtitleBackground, { it.label }) { v ->
                                onUpdateSettings { it.copy(subtitleBackground = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Preferred Language Code", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("eng" to "English", "spa" to "Spanish", "fra" to "French", "deu" to "German", "jpn" to "Japanese").forEach { (code, name) ->
                                    GlassChip(
                                        text = name,
                                        selected = settings.preferredSubtitleLang == code,
                                        onClick = { onUpdateSettings { it.copy(preferredSubtitleLang = code) } }
                                    )
                                }
                            }
                        }
                    }

                    SettingsSection.LIBRARY -> {
                        GlassSettingsPanel(
                            title = "Library & Watch History",
                            subtitle = "Manage automatic progress tracking and local history."
                        ) {
                            SettingToggleRow("Automatic Progress Updates", settings.autoProgressUpdates) { checked ->
                                onUpdateSettings { it.copy(autoProgressUpdates = checked) }
                            }
                            Spacer(Modifier.height(12.dp))
                            GlassButton(
                                text = "Clear Watch History",
                                danger = true,
                                onClick = { confirmClearHistory = true }
                            )
                        }
                    }

                    SettingsSection.ADVANCED -> {
                        GlassSettingsPanel(
                            title = "Network, Cache & Diagnostics",
                            subtitle = "Fine-tune request timeouts and inspect local runtime health."
                        ) {
                            SettingToggleRow("Allow Local HTTP Add-on URLs", settings.allowLocalHttpAddons) { checked ->
                                onUpdateSettings { it.copy(allowLocalHttpAddons = checked) }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Network Timeout: ${settings.networkTimeoutSeconds}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary
                            )
                            Slider(
                                value = settings.networkTimeoutSeconds.toFloat(),
                                onValueChange = { s -> onUpdateSettings { it.copy(networkTimeoutSeconds = s.toInt()) } },
                                valueRange = 5f..90f,
                                colors = SliderDefaults.colors(
                                    thumbColor = tokens.accentPrimary,
                                    activeTrackColor = tokens.accentPrimary
                                )
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassButton(text = "Clear Image Cache", onClick = {
                                    val loader = Coil.imageLoader(context)
                                    loader.memoryCache?.clear()
                                    @OptIn(coil.annotation.ExperimentalCoilApi::class)
                                    loader.diskCache?.clear()
                                    onShowMessage("Image cache cleared", false)
                                })
                                GlassButton(text = "Clear Metadata Cache", onClick = onClearMetaCache)
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("Diagnostics", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "• Installed add-ons: ${addons.size} (${addons.count { it.enabled }} enabled)\n" +
                                    "• Cached metadata entries: $metaCacheCount\n" +
                                    "• Active profiles: ${profiles.size}\n" +
                                    "• Protocol: Stremio Add-on Protocol (HTTP JSON)\n" +
                                    "• Player engine: AndroidX Media3 ExoPlayer (HLS / DASH / HTTP)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateProfile) {
        var newName by remember { mutableStateOf("") }
        GlassDialog(onDismiss = { showCreateProfile = false }, title = "New Profile") {
            GlassSearchField(value = newName, onValueChange = { newName = it }, placeholder = "Profile name")
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { showCreateProfile = false })
                GlassButton(
                    text = "Create",
                    primary = true,
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onCreateProfile(newName, 0xFF8CA8FF, null)
                        showCreateProfile = false
                    }
                )
            }
        }
    }

    pinTarget?.let { target ->
        var pinInput by remember { mutableStateOf("") }
        GlassDialog(onDismiss = { pinTarget = null }, title = "PIN for ${target.name}") {
            Text(
                text = "Leave blank to remove the PIN.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )
            Spacer(Modifier.height(10.dp))
            GlassSearchField(
                value = pinInput,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                placeholder = "Enter digits",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { pinTarget = null })
                GlassButton(
                    text = "Save PIN",
                    primary = true,
                    onClick = {
                        onUpdateProfilePin(target.id, pinInput.ifBlank { null })
                        pinTarget = null
                    }
                )
            }
        }
    }

    if (confirmClearHistory) {
        GlassDialog(onDismiss = { confirmClearHistory = false }, title = "Clear watch history?") {
            Text(
                text = "This removes all Continue Watching progress for the active profile.",
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.textSecondary
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { confirmClearHistory = false })
                GlassButton(
                    text = "Clear",
                    danger = true,
                    onClick = {
                        onClearWatchHistory()
                        confirmClearHistory = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = VelaTheme.tokens
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF061518),
                checkedTrackColor = tokens.accentPrimary
            )
        )
    }
}

@Composable
private fun <T> SettingEnumRow(
    label: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    val tokens = VelaTheme.tokens
    Spacer(Modifier.height(12.dp))
    Text(label, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
    Spacer(Modifier.height(8.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { opt ->
            GlassChip(
                text = labelOf(opt),
                selected = opt == selected,
                onClick = { onSelect(opt) }
            )
        }
    }
}
