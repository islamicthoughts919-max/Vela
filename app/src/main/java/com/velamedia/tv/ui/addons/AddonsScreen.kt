package com.velamedia.tv.ui.addons

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassPanel
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.MetadataBadge
import java.text.DateFormat
import java.util.Date

@Composable
fun AddonsScreen(
    addons: List<InstalledAddon>,
    loading: Boolean,
    installStatus: String?,
    installError: String?,
    onInstallAddon: (String) -> Unit,
    onRefreshAddon: (String) -> Unit,
    onToggleEnabled: (String, Boolean) -> Unit,
    onMoveAddon: (String, Int) -> Unit,
    onRemoveAddon: (String) -> Unit,
    onShowMessage: (String, Boolean) -> Unit
) {
    val tokens = VelaTheme.tokens
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("") }
    var removeTarget by remember { mutableStateOf<InstalledAddon?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Column {
                Text("Add-ons", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Stremio-compatible manifest protocol · Add-ons are treated as untrusted network JSON data.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
            }
        }

        item(key = "installer") {
            GlassPanel(contentPadding = PaddingValues(20.dp)) {
                Text(
                    text = "Install from manifest URL",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Enter a complete HTTPS URL ending in /manifest.json (configured path & query strings are preserved).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassSearchField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = "https://example.com/manifest.json",
                        leadingIcon = Icons.Rounded.Extension,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.weight(1f).testTag("addon_manifest_input")
                    )
                    GlassButton(
                        text = if (loading) "Installing…" else "Install Add-on",
                        primary = true,
                        loading = loading,
                        enabled = urlInput.isNotBlank(),
                        onClick = { onInstallAddon(urlInput) },
                        modifier = Modifier.testTag("addon_install_button")
                    )
                }
                if (!installStatus.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = tokens.success, modifier = Modifier.size(18.dp))
                        Text(installStatus, style = MaterialTheme.typography.bodyMedium, color = tokens.success)
                    }
                }
                if (!installError.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(installError, style = MaterialTheme.typography.bodyMedium, color = tokens.danger)
                }
            }
        }

        if (addons.isEmpty()) {
            item(key = "empty") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Extension,
                        title = "No add-ons installed",
                        description = "VELA TV ships without bundled media or unauthorized add-ons. Paste any compatible manifest URL above to begin."
                    )
                }
            }
        } else {
            itemsIndexed(addons, key = { _, a -> a.manifestUrl }) { idx, addon ->
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (!addon.lastError.isNullOrBlank()) tokens.danger.copy(alpha = 0.5f) else tokens.glassBorder,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Add-on Logo
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tokens.backgroundSecondary)
                                .border(1.dp, tokens.glassBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!addon.manifest.logo.isNullOrBlank()) {
                                AsyncImage(
                                    model = addon.manifest.logo,
                                    contentDescription = addon.manifest.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Extension,
                                    contentDescription = null,
                                    tint = tokens.accentPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = addon.manifest.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.textPrimary
                                )
                                MetadataBadge(text = "v${addon.manifest.version}", accent = true)
                                if (addon.manifest.behaviorHints.configurationRequired) {
                                    MetadataBadge(text = "CONFIG REQUIRED")
                                }
                            }
                            if (addon.manifest.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = addon.manifest.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.textSecondary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                addon.manifest.resources.map { it.name }.distinct().forEach { resName ->
                                    MetadataBadge(text = resName.uppercase())
                                }
                                if (addon.manifest.catalogs.isNotEmpty()) {
                                    MetadataBadge(text = "${addon.manifest.catalogs.size} CATALOGS")
                                }
                                if (addon.manifest.types.isNotEmpty()) {
                                    MetadataBadge(text = addon.manifest.types.joinToString("/").uppercase())
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            val syncedText = if (addon.lastSyncedAt > 0L) {
                                "Last synced: ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(addon.lastSyncedAt))}"
                            } else "Never synced"
                            Text(syncedText, style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
                            addon.lastError?.let {
                                Spacer(Modifier.height(4.dp))
                                Text("Error: $it", style = MaterialTheme.typography.labelMedium, color = tokens.danger)
                            }
                        }

                        // Management controls
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (addon.enabled) "Enabled" else "Disabled",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (addon.enabled) tokens.accentPrimary else tokens.textMuted
                                )
                                Switch(
                                    checked = addon.enabled,
                                    onCheckedChange = { onToggleEnabled(addon.manifestUrl, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF061518),
                                        checkedTrackColor = tokens.accentPrimary
                                    )
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (idx > 0) {
                                    GlassIconButton(
                                        icon = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Move priority up",
                                        onClick = { onMoveAddon(addon.manifestUrl, -1) }
                                    )
                                }
                                if (idx < addons.lastIndex) {
                                    GlassIconButton(
                                        icon = Icons.Rounded.ArrowDownward,
                                        contentDescription = "Move priority down",
                                        onClick = { onMoveAddon(addon.manifestUrl, 1) }
                                    )
                                }
                                GlassIconButton(
                                    icon = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh manifest",
                                    onClick = { onRefreshAddon(addon.manifestUrl) }
                                )
                                addon.configureUrl?.let { cfgUrl ->
                                    GlassIconButton(
                                        icon = Icons.Rounded.Settings,
                                        contentDescription = "Configure add-on",
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cfgUrl)))
                                            }.onFailure {
                                                onShowMessage("No browser available to open configuration URL.", true)
                                            }
                                        }
                                    )
                                }
                                GlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = "Remove add-on",
                                    danger = true,
                                    onClick = { removeTarget = addon }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    removeTarget?.let { target ->
        GlassDialog(
            onDismiss = { removeTarget = null },
            title = "Remove ${target.manifest.name}?"
        ) {
            Text(
                text = "Catalogs, metadata, and streams from this add-on will no longer appear until reinstalled.",
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.textSecondary
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { removeTarget = null })
                GlassButton(
                    text = "Remove",
                    danger = true,
                    onClick = {
                        onRemoveAddon(target.manifestUrl)
                        removeTarget = null
                    }
                )
            }
        }
    }
}
