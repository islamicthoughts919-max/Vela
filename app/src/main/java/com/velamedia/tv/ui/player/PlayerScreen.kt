package com.velamedia.tv.ui.player

import android.graphics.Color as AndroidColor
import android.net.Uri
import android.util.TypedValue
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.velamedia.tv.core.models.AspectRatioMode
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.models.VideoEpisode
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.PlaybackRequest
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassErrorState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassModalSheet
import com.velamedia.tv.ui.components.MetadataBadge
import kotlinx.coroutines.delay

private enum class PlayerSheet { NONE, SUBTITLES, AUDIO, SPEED, STREAMS, INFO }

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    request: PlaybackRequest,
    settings: UserSettings,
    initialPositionMs: Long,
    onSaveProgress: (PlaybackRequest, Long, Long) -> Unit,
    onSwitchStream: (StreamItem) -> Unit,
    onPlayEpisode: (VideoEpisode) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tokens = VelaTheme.tokens
    val rootFocusRequester = remember { FocusRequester() }
    val playPauseFocusRequester = remember { FocusRequester() }
    val seekBarFocusRequester = remember { FocusRequester() }
    val exitButtonFocusRequester = remember { FocusRequester() }
    val sheetFirstFocusRequester = remember { FocusRequester() }
    val errorRetryFocusRequester = remember { FocusRequester() }

    var controlsVisible by remember { mutableStateOf(true) }
    var controlsHaveFocus by remember { mutableStateOf(false) }
    var seekBarFocused by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf(PlayerSheet.NONE) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var positionMs by remember { mutableLongStateOf(initialPositionMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(settings.defaultPlaybackSpeed) }
    var aspectMode by remember { mutableStateOf(settings.defaultAspectRatio) }
    var tracksState by remember { mutableStateOf<Tracks>(Tracks.EMPTY) }
    var subtitlesEnabled by remember { mutableStateOf(settings.subtitlesEnabledByDefault) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val exoPlayer = remember(request.stream.url, request.episodeId) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("VELA-TV/1.0 (AndroidTV; Media3)")
            .setAllowCrossProtocolRedirects(true)
            .apply {
                if (request.stream.headers.isNotEmpty()) {
                    setDefaultRequestProperties(request.stream.headers)
                }
            }
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .apply {
                val subtitleConfigs = request.subtitles.mapIndexed { idx, sub ->
                    val mime = when {
                        sub.url.contains(".vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
                        sub.url.contains(".ass", ignoreCase = true) || sub.url.contains(".ssa", ignoreCase = true) -> MimeTypes.TEXT_SSA
                        else -> MimeTypes.APPLICATION_SUBRIP
                    }
                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub.url))
                        .setMimeType(mime)
                        .setLanguage(sub.lang)
                        .setLabel(sub.displayLabel)
                        .setSelectionFlags(if (idx == 0 && settings.subtitlesEnabledByDefault) C.SELECTION_FLAG_DEFAULT else 0)
                        .build()
                }
                val mediaItem = MediaItem.Builder()
                    .setUri(request.stream.url.orEmpty())
                    .setSubtitleConfigurations(subtitleConfigs)
                    .build()
                setMediaItem(mediaItem)
                trackSelectionParameters = trackSelectionParameters.buildUpon()
                    .setPreferredTextLanguage(settings.preferredSubtitleLang)
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !settings.subtitlesEnabledByDefault)
                    .build()
                playbackParameters = PlaybackParameters(settings.defaultPlaybackSpeed)
                if (initialPositionMs > 2_000L) seekTo(initialPositionMs)
                prepare()
                playWhenReady = true
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    playerError = null
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                tracksState = tracks
            }

            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "Playback failed (${error.errorCodeName})."
                controlsVisible = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            onSaveProgress(request, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Periodic progress polling & saving
    LaunchedEffect(exoPlayer) {
        var tick = 0
        while (true) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val d = exoPlayer.duration
            if (d > 0L) durationMs = d
            if (tick > 0 && tick % 10 == 0 && exoPlayer.isPlaying) {
                onSaveProgress(request, positionMs, durationMs)
            }
            if (controlsVisible && activeSheet == PlayerSheet.NONE && isPlaying && playerError == null &&
                System.currentTimeMillis() - lastInteractionMs > 5_500L
            ) {
                controlsVisible = false
            }
            tick++
            delay(500)
        }
    }

    // Reliably move TV D-pad focus between overlay controls, modal sheets, error actions, and root box
    LaunchedEffect(controlsVisible, activeSheet, playerError) {
        if (activeSheet == PlayerSheet.NONE) {
            lastInteractionMs = System.currentTimeMillis()
        }
        when {
            activeSheet != PlayerSheet.NONE -> {
                repeat(8) {
                    delay(35)
                    if (runCatching { sheetFirstFocusRequester.requestFocus() }.isSuccess) return@LaunchedEffect
                }
            }
            playerError != null -> {
                repeat(8) {
                    delay(35)
                    if (runCatching { errorRetryFocusRequester.requestFocus() }.isSuccess) return@LaunchedEffect
                }
            }
            controlsVisible -> {
                repeat(8) {
                    delay(35)
                    if (runCatching { playPauseFocusRequester.requestFocus() }.isSuccess && controlsHaveFocus) {
                        return@LaunchedEffect
                    }
                }
            }
            else -> {
                controlsHaveFocus = false
                seekBarFocused = false
                runCatching { rootFocusRequester.requestFocus() }
            }
        }
    }

    // Back closes sheets -> hides controls -> exits player (never traps user!)
    BackHandler {
        when {
            activeSheet != PlayerSheet.NONE -> activeSheet = PlayerSheet.NONE
            controlsVisible && playerError == null -> controlsVisible = false
            else -> {
                onSaveProgress(request, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
                onBack()
            }
        }
    }

    val pokeControls = {
        lastInteractionMs = System.currentTimeMillis()
        if (!controlsVisible) controlsVisible = true
    }

    val seekBy: (Long) -> Unit = { deltaMs ->
        val maxPos = durationMs.coerceAtLeast(0L)
        val target = (exoPlayer.currentPosition + deltaMs).let {
            if (maxPos > 0L) it.coerceIn(0L, maxPos) else it.coerceAtLeast(0L)
        }
        positionMs = target
        exoPlayer.seekTo(target)
    }

    val hasPrevEp = request.currentEpisodeIndex > 0 && request.episodes.isNotEmpty()
    val hasNextEp = request.currentEpisodeIndex >= 0 && request.currentEpisodeIndex < request.episodes.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val keyCode = keyEvent.nativeKeyEvent.keyCode

                // Let modal sheets handle D-pad navigation directly
                if (activeSheet != PlayerSheet.NONE) return@onPreviewKeyEvent false

                when (keyCode) {
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        pokeControls()
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        return@onPreviewKeyEvent true
                    }
                    KeyEvent.KEYCODE_MEDIA_PLAY -> {
                        pokeControls()
                        exoPlayer.play()
                        return@onPreviewKeyEvent true
                    }
                    KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                        pokeControls()
                        exoPlayer.pause()
                        return@onPreviewKeyEvent true
                    }
                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        pokeControls()
                        seekBy(30_000L)
                        return@onPreviewKeyEvent true
                    }
                    KeyEvent.KEYCODE_MEDIA_REWIND -> {
                        pokeControls()
                        seekBy(-10_000L)
                        return@onPreviewKeyEvent true
                    }
                }

                if (playerError != null) return@onPreviewKeyEvent false

                if (!controlsVisible) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_UP,
                        KeyEvent.KEYCODE_DPAD_DOWN,
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER,
                        KeyEvent.KEYCODE_MENU -> {
                            pokeControls()
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            pokeControls()
                            seekBy(15_000L)
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            pokeControls()
                            seekBy(-10_000L)
                            true
                        }
                        else -> false
                    }
                } else {
                    pokeControls()
                    if (!controlsHaveFocus) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_DPAD_UP,
                            KeyEvent.KEYCODE_DPAD_DOWN,
                            KeyEvent.KEYCODE_DPAD_LEFT,
                            KeyEvent.KEYCODE_DPAD_RIGHT,
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER,
                            KeyEvent.KEYCODE_MENU -> {
                                runCatching { playPauseFocusRequester.requestFocus() }
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                    descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    subtitleView?.apply {
                        val bgAlpha = (settings.subtitleBackground.alpha * 255).toInt()
                        setStyle(
                            CaptionStyleCompat(
                                AndroidColor.WHITE,
                                AndroidColor.argb(bgAlpha, 9, 13, 21),
                                AndroidColor.TRANSPARENT,
                                CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                AndroidColor.BLACK,
                                null
                            )
                        )
                        setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, settings.subtitleSize.textSizeSp)
                    }
                }
            },
            update = { view ->
                view.player = exoPlayer
                view.isFocusable = false
                view.isFocusableInTouchMode = false
                view.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                view.resizeMode = when (aspectMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.SIXTEEN_NINE -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Tap surface (non-focusable for TV D-pad) so touch / air mouse can toggle controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(activeSheet, playerError) {
                    detectTapGestures {
                        if (activeSheet == PlayerSheet.NONE && playerError == null) {
                            controlsVisible = !controlsVisible
                            if (controlsVisible) lastInteractionMs = System.currentTimeMillis()
                        }
                    }
                }
        )

        if (isBuffering && playerError == null) {
            CircularProgressIndicator(
                color = tokens.accentPrimary,
                strokeWidth = 3.5.dp,
                modifier = Modifier.align(Alignment.Center).size(52.dp)
            )
        }

        if (playerError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlassErrorState(
                        icon = Icons.Rounded.Refresh,
                        title = "Playback error",
                        message = playerError.orEmpty()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassButton(
                            text = "Retry",
                            icon = Icons.Rounded.Refresh,
                            primary = true,
                            onClick = {
                                playerError = null
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            modifier = Modifier.focusRequester(errorRetryFocusRequester)
                        )
                        if (request.allStreams.size > 1) {
                            GlassButton(
                                text = "Switch Source",
                                icon = Icons.Rounded.SwapHoriz,
                                onClick = { activeSheet = PlayerSheet.STREAMS }
                            )
                        }
                        GlassButton(text = "Exit Player", onClick = onBack)
                    }
                }
            }
        }

        // Frosted-glass player controls overlay
        AnimatedVisibility(
            visible = controlsVisible && activeSheet == PlayerSheet.NONE && playerError == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onFocusChanged { state ->
                        controlsHaveFocus = state.hasFocus
                        if (state.hasFocus) lastInteractionMs = System.currentTimeMillis()
                    }
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.75f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit player",
                            onClick = {
                                onSaveProgress(request, exoPlayer.currentPosition, durationMs)
                                onBack()
                            },
                            modifier = Modifier
                                .focusRequester(exitButtonFocusRequester)
                                .focusProperties { down = seekBarFocusRequester }
                        )
                        Column {
                            Text(
                                text = request.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = tokens.textPrimary
                            )
                            request.episodeLabel?.let {
                                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = tokens.accentPrimary)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        request.stream.resolution?.let { MetadataBadge(text = it, accent = true) }
                        MetadataBadge(text = request.stream.providerName)
                    }
                }

                // Bottom frosted control deck
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 32.dp, vertical = 24.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(tokens.glassSurface.copy(alpha = 0.82f))
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    // Timeline with crisp TV focus border and D-pad Left/Right seeking
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                BorderStroke(
                                    width = if (seekBarFocused) 1.75.dp else 0.dp,
                                    color = if (seekBarFocused) tokens.accentPrimary else Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(if (seekBarFocused) tokens.accentPrimary.copy(alpha = 0.10f) else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(formatTime(positionMs), style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary)
                        Slider(
                            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                            onValueChange = { frac ->
                                pokeControls()
                                val target = (frac * durationMs).toLong()
                                positionMs = target
                                exoPlayer.seekTo(target)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = if (seekBarFocused) Color.White else tokens.accentPrimary,
                                activeTrackColor = tokens.accentPrimary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(seekBarFocusRequester)
                                .onFocusChanged { seekBarFocused = it.isFocused }
                                .focusProperties {
                                    up = exitButtonFocusRequester
                                    down = playPauseFocusRequester
                                }
                                .onPreviewKeyEvent { ev ->
                                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                    when (ev.nativeKeyEvent.keyCode) {
                                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                            pokeControls()
                                            seekBy(10_000L)
                                            true
                                        }
                                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                                            pokeControls()
                                            seekBy(-10_000L)
                                            true
                                        }
                                        else -> false
                                    }
                                }
                        )
                        Text(formatTime(durationMs), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                    }

                    Spacer(Modifier.height(10.dp))

                    // Action controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasPrevEp) {
                                GlassIconButton(
                                    icon = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous episode",
                                    onClick = { onPlayEpisode(request.episodes[request.currentEpisodeIndex - 1]) },
                                    modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                                )
                            }
                            GlassIconButton(
                                icon = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                onClick = {
                                    pokeControls()
                                    seekBy(-10_000L)
                                },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            GlassButton(
                                text = if (isPlaying) "Pause" else "Play",
                                icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                primary = true,
                                onClick = {
                                    pokeControls()
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                },
                                modifier = Modifier
                                    .focusRequester(playPauseFocusRequester)
                                    .focusProperties { up = seekBarFocusRequester }
                            )
                            GlassIconButton(
                                icon = Icons.Rounded.Forward30,
                                contentDescription = "Forward 30 seconds",
                                onClick = {
                                    pokeControls()
                                    seekBy(30_000L)
                                },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            if (hasNextEp) {
                                GlassIconButton(
                                    icon = Icons.Rounded.SkipNext,
                                    contentDescription = "Next episode",
                                    onClick = { onPlayEpisode(request.episodes[request.currentEpisodeIndex + 1]) },
                                    modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIconButton(
                                icon = Icons.Rounded.Subtitles,
                                contentDescription = "Subtitles",
                                active = subtitlesEnabled,
                                onClick = { activeSheet = PlayerSheet.SUBTITLES },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            GlassIconButton(
                                icon = Icons.Rounded.Audiotrack,
                                contentDescription = "Audio tracks",
                                onClick = { activeSheet = PlayerSheet.AUDIO },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            GlassIconButton(
                                icon = Icons.Rounded.Speed,
                                contentDescription = "Playback speed",
                                onClick = { activeSheet = PlayerSheet.SPEED },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            GlassIconButton(
                                icon = Icons.Rounded.AspectRatio,
                                contentDescription = "Aspect ratio",
                                onClick = {
                                    pokeControls()
                                    val modes = AspectRatioMode.entries
                                    aspectMode = modes[(modes.indexOf(aspectMode) + 1) % modes.size]
                                },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                            if (request.allStreams.size > 1) {
                                GlassIconButton(
                                    icon = Icons.Rounded.SwapHoriz,
                                    contentDescription = "Switch stream",
                                    onClick = { activeSheet = PlayerSheet.STREAMS },
                                    modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                                )
                            }
                            GlassIconButton(
                                icon = Icons.Rounded.Info,
                                contentDescription = "Stream info",
                                onClick = { activeSheet = PlayerSheet.INFO },
                                modifier = Modifier.focusProperties { up = seekBarFocusRequester }
                            )
                        }
                    }
                }
            }
        }

        // Option modal sheets
        when (activeSheet) {
            PlayerSheet.SUBTITLES -> {
                GlassModalSheet(onDismiss = { activeSheet = PlayerSheet.NONE }, title = "Subtitles") {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassCard(
                            onClick = {
                                subtitlesEnabled = false
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .build()
                                activeSheet = PlayerSheet.NONE
                            },
                            selected = !subtitlesEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(sheetFirstFocusRequester),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text("Off", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                        }
                        val textGroups = tracksState.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                        textGroups.forEachIndexed { gIdx, group ->
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val label = listOfNotNull(fmt.label, fmt.language?.uppercase()).distinct().joinToString(" · ")
                                    .ifBlank { "Subtitle Track ${gIdx + 1}" }
                                val selected = subtitlesEnabled && group.isTrackSelected(tIdx)
                                GlassCard(
                                    onClick = {
                                        subtitlesEnabled = true
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, tIdx))
                                            .build()
                                        activeSheet = PlayerSheet.NONE
                                    },
                                    selected = selected,
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                }
                            }
                        }
                        if (textGroups.isEmpty()) {
                            Text(
                                "No subtitle tracks available for this stream.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        }
                    }
                }
            }
            PlayerSheet.AUDIO -> {
                GlassModalSheet(onDismiss = { activeSheet = PlayerSheet.NONE }, title = "Audio Tracks") {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val audioGroups = tracksState.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                        var assignedFirstFocus = false
                        audioGroups.forEachIndexed { gIdx, group ->
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val label = listOfNotNull(fmt.label, fmt.language?.uppercase(), fmt.channelCount.takeIf { it > 0 }?.let { "${it}ch" })
                                    .joinToString(" · ").ifBlank { "Audio Track ${gIdx + 1}" }
                                val mod = if (!assignedFirstFocus) {
                                    assignedFirstFocus = true
                                    Modifier.fillMaxWidth().focusRequester(sheetFirstFocusRequester)
                                } else {
                                    Modifier.fillMaxWidth()
                                }
                                GlassCard(
                                    onClick = {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, tIdx))
                                            .build()
                                        activeSheet = PlayerSheet.NONE
                                    },
                                    selected = group.isTrackSelected(tIdx),
                                    modifier = mod,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                                }
                            }
                        }
                        if (audioGroups.isEmpty()) {
                            Text("Using default audio stream.", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                            Spacer(Modifier.height(6.dp))
                            GlassButton(
                                text = "Close",
                                onClick = { activeSheet = PlayerSheet.NONE },
                                modifier = Modifier.focusRequester(sheetFirstFocusRequester)
                            )
                        }
                    }
                }
            }
            PlayerSheet.SPEED -> {
                val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                val focusSpeed = if (speeds.contains(playbackSpeed)) playbackSpeed else speeds.first()
                GlassModalSheet(onDismiss = { activeSheet = PlayerSheet.NONE }, title = "Playback Speed") {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        speeds.forEach { spd ->
                            val mod = if (spd == focusSpeed) {
                                Modifier.fillMaxWidth().focusRequester(sheetFirstFocusRequester)
                            } else {
                                Modifier.fillMaxWidth()
                            }
                            GlassCard(
                                onClick = {
                                    playbackSpeed = spd
                                    exoPlayer.playbackParameters = PlaybackParameters(spd)
                                    activeSheet = PlayerSheet.NONE
                                },
                                selected = playbackSpeed == spd,
                                modifier = mod,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text("${spd}x", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            }
                        }
                    }
                }
            }
            PlayerSheet.STREAMS -> {
                val focusIndex = request.allStreams.indexOfFirst { it.url == request.stream.url }.coerceAtLeast(0)
                GlassModalSheet(onDismiss = { activeSheet = PlayerSheet.NONE }, title = "Switch Source") {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        request.allStreams.forEachIndexed { idx, st ->
                            val mod = if (idx == focusIndex) {
                                Modifier.fillMaxWidth().focusRequester(sheetFirstFocusRequester)
                            } else {
                                Modifier.fillMaxWidth()
                            }
                            GlassCard(
                                onClick = {
                                    onSaveProgress(request, exoPlayer.currentPosition, durationMs)
                                    onSwitchStream(st)
                                    activeSheet = PlayerSheet.NONE
                                },
                                selected = st.url == request.stream.url,
                                modifier = mod,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text(st.providerName, style = MaterialTheme.typography.labelMedium, color = tokens.accentPrimary)
                                Text(st.name.replace("\n", " · "), style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                            }
                        }
                    }
                }
            }
            PlayerSheet.INFO -> {
                GlassModalSheet(onDismiss = { activeSheet = PlayerSheet.NONE }, title = "Stream Info") {
                    Text("Provider: ${request.stream.providerName}", style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("Format: ${request.stream.kind.name}", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                    request.stream.resolution?.let { Text("Resolution: $it", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary) }
                    request.stream.codec?.let { Text("Codec: $it", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary) }
                    request.stream.audioInfo?.let { Text("Audio: $it", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary) }
                    request.stream.formattedSize?.let { Text("Size: $it", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary) }
                    Spacer(Modifier.height(6.dp))
                    Text("Aspect Ratio: ${aspectMode.label}", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                    Spacer(Modifier.height(14.dp))
                    GlassButton(
                        text = "Close",
                        onClick = { activeSheet = PlayerSheet.NONE },
                        modifier = Modifier.focusRequester(sheetFirstFocusRequester)
                    )
                }
            }
            PlayerSheet.NONE -> {}
        }
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
