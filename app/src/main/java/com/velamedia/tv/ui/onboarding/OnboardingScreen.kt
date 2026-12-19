package com.velamedia.tv.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.velamedia.tv.core.models.ExperienceMode
import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassPanel
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.VelaLogoMark

private val AVATAR_PALETTE = listOf(0xFF75DED2, 0xFF8CA8FF, 0xFF6CE5B1, 0xFFFFB86C, 0xFFFF7AA2)

@Composable
fun OnboardingScreen(
    profiles: List<UserProfile>,
    activeProfileId: String,
    addonLoading: Boolean,
    addonInstallStatus: String?,
    addonInstallError: String?,
    onSelectProfile: (UserProfile) -> Unit,
    onCreateProfile: (String, Long, String?) -> Unit,
    onRenameProfile: (String, String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onInstallAddon: (String) -> Unit,
    onClearAddonFeedback: () -> Unit,
    onFinish: (ExperienceMode) -> Unit
) {
    val tokens = VelaTheme.tokens
    var step by remember { mutableIntStateOf(0) }
    var selectedMode by remember { mutableStateOf(ExperienceMode.ESSENTIAL) }

    Box(modifier = Modifier.fillMaxSize().background(tokens.background)) {
        Image(
            painter = painterResource(id = R.drawable.welcome_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            tokens.background.copy(alpha = 0.92f),
                            tokens.background.copy(alpha = 0.72f),
                            tokens.background.copy(alpha = 0.45f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 52.dp, vertical = 34.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top step indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VelaLogoMark(size = 36.dp)
                    Text(
                        text = "VELA TV",
                        style = MaterialTheme.typography.headlineMedium,
                        color = tokens.textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == step) 34.dp else 14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step) tokens.accentPrimary else Color.White.copy(alpha = 0.18f)
                                )
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboardingStep"
            ) { current ->
                when (current) {
                    0 -> WelcomeStep(onContinue = { step = 1 })
                    1 -> ModeSelectionStep(
                        selectedMode = selectedMode,
                        onSelect = { selectedMode = it },
                        onBack = { step = 0 },
                        onContinue = { step = 2 }
                    )
                    2 -> ProfilesStep(
                        profiles = profiles,
                        activeProfileId = activeProfileId,
                        onSelectProfile = onSelectProfile,
                        onCreateProfile = onCreateProfile,
                        onRenameProfile = onRenameProfile,
                        onDeleteProfile = onDeleteProfile,
                        onBack = { step = 1 },
                        onContinue = {
                            onClearAddonFeedback()
                            step = 3
                        }
                    )
                    else -> FirstSourceStep(
                        loading = addonLoading,
                        status = addonInstallStatus,
                        error = addonInstallError,
                        onInstall = onInstallAddon,
                        onBack = { step = 2 },
                        onFinish = { onFinish(selectedMode) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WelcomeStep(onContinue: () -> Unit) {
    val tokens = VelaTheme.tokens
    Column(modifier = Modifier.widthIn(max = 640.dp)) {
        Text(
            text = "Your media, framed\nin frosted glass.",
            style = MaterialTheme.typography.displayLarge,
            color = tokens.textPrimary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "VELA TV is a native Android TV media center compatible with open manifest add-ons. " +
                "Discover movies and series, organize per-profile libraries, and watch with built-in Media3 playback — with no account required.",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary
        )
        Spacer(Modifier.height(30.dp))
        GlassButton(
            text = "Continue",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            primary = true,
            onClick = onContinue,
            modifier = Modifier.testTag("onboarding_welcome_continue")
        )
    }
}

@Composable
private fun ModeSelectionStep(
    selectedMode: ExperienceMode,
    onSelect: (ExperienceMode) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val tokens = VelaTheme.tokens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Choose your experience",
            style = MaterialTheme.typography.displayMedium,
            color = tokens.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "You can switch modes anytime in Settings without losing your add-ons or library.",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary
        )
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ExperienceMode.entries.forEach { mode ->
                val isSelected = selectedMode == mode
                GlassCard(
                    onClick = { onSelect(mode) },
                    selected = isSelected,
                    modifier = Modifier.weight(1f).testTag("mode_${mode.name.lowercase()}"),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) tokens.accentPrimary.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mode == ExperienceMode.ESSENTIAL) Icons.Rounded.AutoAwesome else Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = if (isSelected) tokens.accentPrimary else tokens.textSecondary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.textPrimary
                            )
                            if (mode == ExperienceMode.ESSENTIAL) {
                                Text(
                                    text = "Recommended default",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.accentPrimary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = mode.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.textSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassButton(text = "Back", icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
            GlassButton(
                text = "Continue",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                primary = true,
                onClick = onContinue,
                modifier = Modifier.testTag("onboarding_mode_continue")
            )
        }
    }
}

@Composable
private fun ProfilesStep(
    profiles: List<UserProfile>,
    activeProfileId: String,
    onSelectProfile: (UserProfile) -> Unit,
    onCreateProfile: (String, Long, String?) -> Unit,
    onRenameProfile: (String, String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val tokens = VelaTheme.tokens
    var showCreate by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<UserProfile?>(null) }
    var deleteTarget by remember { mutableStateOf<UserProfile?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Set up viewer profiles",
            style = MaterialTheme.typography.displayMedium,
            color = tokens.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Profiles are stored locally. Each profile keeps its own watchlist, history, and progress.",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary
        )
        Spacer(Modifier.height(22.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(profiles, key = { it.id }) { profile ->
                val isSelected = profile.id == activeProfileId
                GlassCard(
                    onClick = { onSelectProfile(profile) },
                    selected = isSelected,
                    modifier = Modifier.width(200.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(profile.avatarColorHex).copy(alpha = 0.88f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.avatarInitials,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF07121A)
                            )
                        }
                        if (profile.hasPin) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "PIN protected",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(text = profile.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    Text(
                        text = if (isSelected) "Active profile" else "Tap to select",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) tokens.accentPrimary else tokens.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassIconButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Rename ${profile.name}",
                            onClick = { renameTarget = profile }
                        )
                        if (profiles.size > 1) {
                            GlassIconButton(
                                icon = Icons.Rounded.Delete,
                                contentDescription = "Delete ${profile.name}",
                                danger = true,
                                onClick = { deleteTarget = profile }
                            )
                        }
                    }
                }
            }
            item {
                GlassCard(
                    onClick = { showCreate = true },
                    modifier = Modifier.width(180.dp).height(186.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add profile",
                            tint = tokens.accentPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("New Profile", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassButton(text = "Back", icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
            GlassButton(
                text = "Continue",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                primary = true,
                onClick = onContinue,
                modifier = Modifier.testTag("onboarding_profiles_continue")
            )
        }
    }

    if (showCreate) {
        var newName by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var colorIdx by remember { mutableIntStateOf(0) }
        GlassDialog(onDismiss = { showCreate = false }, title = "Create Profile") {
            GlassSearchField(value = newName, onValueChange = { newName = it }, placeholder = "Profile name")
            Spacer(Modifier.height(12.dp))
            GlassSearchField(
                value = newPin,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin = it },
                placeholder = "Optional PIN (digits)",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AVATAR_PALETTE.forEachIndexed { idx, hex ->
                    GlassCard(
                        onClick = { colorIdx = idx },
                        selected = idx == colorIdx,
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(hex))
                                .border(
                                    BorderStroke(if (idx == colorIdx) 2.dp else 0.dp, Color.White),
                                    CircleShape
                                )
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { showCreate = false })
                GlassButton(
                    text = "Save",
                    primary = true,
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onCreateProfile(newName, AVATAR_PALETTE[colorIdx], newPin.ifBlank { null })
                        showCreate = false
                    }
                )
            }
        }
    }

    renameTarget?.let { target ->
        var updated by remember(target.id) { mutableStateOf(target.name) }
        GlassDialog(onDismiss = { renameTarget = null }, title = "Rename Profile") {
            GlassSearchField(value = updated, onValueChange = { updated = it }, placeholder = "Profile name")
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { renameTarget = null })
                GlassButton(
                    text = "Save",
                    primary = true,
                    enabled = updated.isNotBlank(),
                    onClick = {
                        onRenameProfile(target.id, updated)
                        renameTarget = null
                    }
                )
            }
        }
    }

    deleteTarget?.let { target ->
        GlassDialog(onDismiss = { deleteTarget = null }, title = "Delete '${target.name}'?") {
            Text(
                text = "This removes the profile from this device.",
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.textSecondary
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { deleteTarget = null })
                GlassButton(
                    text = "Delete",
                    danger = true,
                    onClick = {
                        onDeleteProfile(target.id)
                        deleteTarget = null
                    }
                )
            }
        }
    }
}

@Composable
private fun FirstSourceStep(
    loading: Boolean,
    status: String?,
    error: String?,
    onInstall: (String) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val tokens = VelaTheme.tokens
    var urlInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.widthIn(max = 700.dp)) {
        Text(
            text = "Add your first source",
            style = MaterialTheme.typography.displayMedium,
            color = tokens.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "VELA TV does not host or bundle media. Install any Stremio-compatible add-on using its HTTPS manifest.json URL, or continue and configure sources later.",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary
        )
        Spacer(Modifier.height(22.dp))

        GlassPanel(contentPadding = PaddingValues(22.dp)) {
            GlassSearchField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = "https://example.com/manifest.json",
                leadingIcon = Icons.Rounded.Extension,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().testTag("onboarding_manifest_input")
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassButton(
                    text = if (loading) "Validating…" else "Validate & Install",
                    primary = true,
                    loading = loading,
                    enabled = urlInput.isNotBlank(),
                    onClick = { onInstall(urlInput) },
                    modifier = Modifier.testTag("onboarding_install_addon_button")
                )
            }
            if (!status.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = tokens.success)
                    Text(text = status, style = MaterialTheme.typography.bodyMedium, color = tokens.success)
                }
            }
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(text = error, style = MaterialTheme.typography.bodyMedium, color = tokens.danger)
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassButton(text = "Back", icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
            GlassButton(
                text = if (!status.isNullOrBlank()) "Enter VELA TV" else "Continue without an add-on",
                primary = !status.isNullOrBlank(),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onFinish,
                modifier = Modifier.testTag("onboarding_finish_button")
            )
        }
    }
}
