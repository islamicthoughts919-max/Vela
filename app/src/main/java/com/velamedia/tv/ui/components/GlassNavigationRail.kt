package com.velamedia.tv.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.velamedia.tv.core.models.SidebarBehavior
import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.theme.VelaTheme

enum class VelaDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    SEARCH("search", "Search", Icons.Rounded.Search, Icons.Outlined.Search),
    DISCOVER("discover", "Discover", Icons.Rounded.Explore, Icons.Outlined.Explore),
    LIBRARY("library", "Library", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
    ADDONS("addons", "Add-ons", Icons.Rounded.Extension, Icons.Outlined.Extension),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun GlassNavigationRail(
    currentRoute: String,
    activeProfile: UserProfile?,
    sidebarBehavior: SidebarBehavior,
    onNavigate: (VelaDestination) -> Unit,
    onSwitchProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    var railHasFocus by remember { mutableStateOf(false) }

    val expanded = when (sidebarBehavior) {
        SidebarBehavior.ALWAYS_EXPANDED -> true
        SidebarBehavior.COMPACT -> false
        SidebarBehavior.AUTO -> railHasFocus
    }

    val width by animateDpAsState(
        targetValue = if (expanded) 216.dp else 76.dp,
        animationSpec = tween(if (tokens.animationsEnabled) 220 else 0, easing = FastOutSlowInEasing),
        label = "railWidth"
    )
    val railShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .padding(start = 18.dp, top = 18.dp, bottom = 18.dp)
            .width(width)
            .fillMaxHeight()
            .onFocusChanged { railHasFocus = it.hasFocus }
            .clip(railShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tokens.glassSurfaceElevated.copy(alpha = (tokens.surfaceAlpha + 0.10f).coerceAtMost(0.90f)),
                        tokens.glassSurface.copy(alpha = (tokens.surfaceAlpha + 0.04f).coerceAtMost(0.86f))
                    )
                )
            )
            .border(BorderStroke(1.dp, tokens.glassBorder), railShape)
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally
    ) {
        // Brand Logo Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (expanded) 6.dp else 0.dp),
            contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VelaLogoMark(size = 34.dp)
                AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = "VELA TV",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = tokens.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally
        ) {
            VelaDestination.entries.forEach { dest ->
                val isSelected = currentRoute == dest.route
                RailNavItem(
                    destination = dest,
                    selected = isSelected,
                    expanded = expanded,
                    onClick = { onNavigate(dest) }
                )
            }
        }

        // Active Profile Switcher
        activeProfile?.let { profile ->
            val profileInteraction = remember { MutableInteractionSource() }
            val profileFocused by profileInteraction.collectIsFocusedAsState()
            val profileShape = RoundedCornerShape(14.dp)
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("rail_profile_button")
                    .clip(profileShape)
                    .background(if (profileFocused) tokens.glassSurfaceElevated else Color.Transparent)
                    .border(
                        BorderStroke(
                            if (profileFocused) 1.5.dp else 1.dp,
                            if (profileFocused) tokens.accentPrimary else Color.Transparent
                        ),
                        profileShape
                    )
                    .clickable(
                        interactionSource = profileInteraction,
                        indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                        role = Role.Button,
                        onClick = onSwitchProfileClick
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(profile.avatarColorHex).copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.avatarInitials,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF07121A)
                    )
                }
                AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Switch profile",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RailNavItem(
    destination: VelaDestination,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val tokens = VelaTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = tween(if (tokens.animationsEnabled) 160 else 0),
        label = "railItemScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> tokens.accentPrimary.copy(alpha = 0.22f)
            selected -> Color.White.copy(alpha = 0.11f)
            else -> Color.Transparent
        },
        label = "railItemBg"
    )
    val fgColor by animateColorAsState(
        targetValue = when {
            isFocused || selected -> tokens.accentPrimary
            else -> tokens.textSecondary
        },
        label = "railItemFg"
    )
    val shape = RoundedCornerShape(14.dp)

    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("nav_${destination.route}")
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(bgColor)
            .border(
                BorderStroke(
                    if (isFocused) 1.5.dp else if (selected) 1.dp else 0.dp,
                    when {
                        isFocused -> tokens.accentPrimary
                        selected -> tokens.accentPrimary.copy(alpha = 0.35f)
                        else -> Color.Transparent
                    }
                ),
                shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = if (expanded) 14.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected || isFocused) destination.selectedIcon else destination.unselectedIcon,
            contentDescription = destination.label,
            tint = fgColor,
            modifier = Modifier.size(22.dp)
        )
        AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected || isFocused) tokens.textPrimary else tokens.textSecondary,
                modifier = Modifier.padding(start = 14.dp),
                maxLines = 1
            )
        }
    }
}
