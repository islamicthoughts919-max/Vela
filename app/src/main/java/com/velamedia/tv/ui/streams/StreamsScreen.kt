package com.velamedia.tv.ui.streams

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.StreamKind
import com.velamedia.tv.core.models.SubtitleItem
import com.velamedia.tv.core.models.VideoEpisode
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassLoadingState
import com.velamedia.tv.ui.components.GlassPanel
import com.velamedia.tv.ui.components.MetadataBadge

@Composable
fun StreamsScreen(
    meta: MetaDetail?,
    episode: VideoEpisode?,
    streams: List<StreamItem>,
    subtitles: List<SubtitleItem>,
    errors: List<String>,
    isLoading: Boolean,
    autoSelectStream: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRetryExtended: () -> Unit = onRetry,
    onSelectStream: (StreamItem) -> Unit,
    onShowMessage: (String, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val tokens = VelaTheme.tokens
    val context = LocalContext.current

    // Optional auto-select first playable HTTP/HLS/DASH stream when enabled in settings
    LaunchedEffect(streams, isLoading, autoSelectStream) {
        if (autoSelectStream && !isLoading) {
            val firstPlayable = streams.firstOrNull { it.isPlayableInMedia3 }
            if (firstPlayable != null) {
                onSelectStream(firstPlayable)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .padding(horizontal = 36.dp, vertical = 26.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    modifier = Modifier.testTag("streams_back_button")
                )
                Column {
                    Text(
                        text = meta?.name ?: "Select Source",
                        style = MaterialTheme.typography.displayMedium,
                        color = tokens.textPrimary
                    )
                    val subHeader = buildString {
                        if (episode != null) append("${episode.codeLabel} · ${episode.title}  •  ")
                        append("${streams.size} source(s) found")
                        if (subtitles.isNotEmpty()) append("  •  ${subtitles.size} subtitle track(s)")
                    }
                    Text(text = subHeader, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                }
            }
            GlassButton(
                text = "Retry",
                icon = Icons.Rounded.Refresh,
                onClick = onRetry,
                enabled = !isLoading
            )
        }

        Spacer(Modifier.height(18.dp))

        if (errors.isNotEmpty()) {
            GlassPanel(
                borderColor = tokens.warning.copy(alpha = 0.45f),
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                errors.forEach { err ->
                    Text(text = err, style = MaterialTheme.typography.bodyMedium, color = tokens.warning)
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        if (isLoading && streams.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                MetadataBadge(text = "CHECKING REMAINING ADD-ONS…", accent = true)
            }
        }

        when {
            isLoading && streams.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    GlassLoadingState("Resolving streams from matching add-ons…")
                }
            }
            streams.isEmpty() -> {
                val hasTimeout = errors.any { it.contains("timed out", ignoreCase = true) }
                Box(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Warning,
                        title = if (hasTimeout) "Source timed out" else "No streams returned",
                        description = if (hasTimeout) {
                            "A stream add-on took too long to respond. Retry with a 90s timeout or check your connection."
                        } else {
                            "No installed stream add-on returned playable sources for this title."
                        },
                        actionLabel = if (hasTimeout) "Retry (90s)" else "Retry Resolution",
                        onAction = if (hasTimeout) onRetryExtended else onRetry,
                        secondaryActionLabel = if (hasTimeout) "Retry" else null,
                        onSecondaryAction = if (hasTimeout) onRetry else null,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 36.dp)
                ) {
                    items(streams, key = { it.id }) { stream ->
                        GlassCard(
                            onClick = {
                                when {
                                    stream.isPlayableInMedia3 -> onSelectStream(stream)
                                    stream.kind == StreamKind.EXTERNAL_URL && !stream.externalUrl.isNullOrBlank() -> {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(stream.externalUrl)))
                                        }.onFailure {
                                            onShowMessage("No external app available to open this URL.", true)
                                        }
                                    }
                                    else -> onShowMessage(
                                        stream.unsupportedReason ?: "This stream format cannot be played in Media3.",
                                        true
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MetadataBadge(text = stream.providerName, accent = stream.isPlayableInMedia3)
                                        stream.resolution?.let { MetadataBadge(text = it, accent = true) }
                                        stream.codec?.let { MetadataBadge(text = it) }
                                        stream.audioInfo?.let { MetadataBadge(text = it) }
                                        stream.language?.let { MetadataBadge(text = it) }
                                        stream.formattedSize?.let { MetadataBadge(text = it) }
                                        MetadataBadge(
                                            text = when (stream.kind) {
                                                StreamKind.HLS -> "HLS"
                                                StreamKind.DASH -> "DASH"
                                                StreamKind.DIRECT_HTTP -> "HTTP"
                                                StreamKind.EXTERNAL_URL -> "EXTERNAL"
                                                StreamKind.UNSUPPORTED_TORRENT -> "TORRENT (UNSUPPORTED)"
                                                StreamKind.UNSUPPORTED_YOUTUBE -> "YOUTUBE"
                                                StreamKind.UNSUPPORTED_OTHER -> "UNSUPPORTED"
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = stream.name.replace("\n", " · "),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (stream.isPlayableInMedia3) tokens.textPrimary else tokens.textSecondary
                                    )
                                    if (stream.title.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = stream.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = tokens.textSecondary
                                        )
                                    }
                                    if (!stream.unsupportedReason.isNullOrBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = stream.unsupportedReason,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = tokens.warning
                                        )
                                    }
                                    if (stream.subtitles.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = tokens.accentPrimary, modifier = Modifier.size(16.dp))
                                            Text(
                                                "${stream.subtitles.size} embedded subtitle link(s)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.accentPrimary
                                            )
                                        }
                                    }
                                }

                                if (stream.isPlayableInMedia3) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        GlassIconButton(
                                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open in external player",
                                            onClick = {
                                                val playIntent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(Uri.parse(stream.url), "video/*")
                                                }
                                                runCatching {
                                                    context.startActivity(Intent.createChooser(playIntent, "Open stream with…"))
                                                }.onFailure {
                                                    onShowMessage("No external video player found.", true)
                                                }
                                            }
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play in VELA TV",
                                            tint = tokens.accentPrimary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                } else if (stream.kind == StreamKind.EXTERNAL_URL) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open external link",
                                        tint = tokens.accentSecondary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = "Unsupported source",
                                        tint = tokens.warning,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
