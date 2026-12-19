package com.velamedia.tv.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.velamedia.tv.core.theme.VelaTheme

/**
 * Ambient deep charcoal / midnight frosted backdrop shared across primary screens.
 */
@Composable
fun VelaAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = VelaTheme.tokens
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.accentPrimary.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.14f),
                        radius = size.maxDimension * 0.55f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.accentSecondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.88f),
                        radius = size.maxDimension * 0.50f
                    )
                )
            },
        content = content
    )
}

/**
 * Crisp original VELA TV geometric prism mark rendered on Canvas.
 */
@Composable
fun VelaLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val tokens = VelaTheme.tokens
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.13f

        val outerPath = Path().apply {
            moveTo(w * 0.14f, h * 0.20f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.86f, h * 0.20f)
        }
        drawPath(
            path = outerPath,
            brush = Brush.linearGradient(
                colors = listOf(tokens.accentSecondary, tokens.accentPrimary),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val innerPath = Path().apply {
            moveTo(w * 0.31f, h * 0.20f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.69f, h * 0.20f)
        }
        drawPath(
            path = innerPath,
            brush = Brush.linearGradient(
                colors = listOf(tokens.accentPrimary.copy(alpha = 0.92f), Color.White.copy(alpha = 0.65f)),
                start = Offset(0f, 0f),
                end = Offset(w, h * 0.6f)
            ),
            style = Stroke(width = stroke * 0.62f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Primary translucent frosted-glass container surface with subtle top specular sheen.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(VelaTheme.tokens.panelRadius),
    elevated: Boolean = false,
    borderColor: Color = VelaTheme.tokens.glassBorder,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = VelaTheme.tokens
    val baseFill = if (elevated) tokens.glassSurfaceElevated else tokens.glassSurface
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseFill.copy(alpha = (baseFill.alpha + 0.06f).coerceAtMost(0.95f)),
                        baseFill
                    )
                )
            )
            .border(BorderStroke(borderWidth, borderColor), shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * TV-focusable frosted-glass card with zero-jank scale & accent border animation.
 */
@Composable
fun GlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: Shape = RoundedCornerShape(VelaTheme.tokens.cardRadius),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = VelaTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val animDuration = if (tokens.animationsEnabled) 180 else 0
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.985f
            isFocused -> 1.032f
            else -> 1f
        },
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "glassCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> tokens.accentPrimary.copy(alpha = 0.92f)
            selected -> tokens.accentSecondary.copy(alpha = 0.7f)
            else -> tokens.glassBorder
        },
        animationSpec = tween(durationMillis = animDuration),
        label = "glassCardBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> tokens.glassSurfaceElevated
            selected -> tokens.accentPrimary.copy(alpha = 0.14f)
            else -> tokens.glassSurface
        },
        animationSpec = tween(durationMillis = animDuration),
        label = "glassCardBg"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(if (isFocused) 1.75.dp else 1.dp, borderColor), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Primary/Secondary frosted-glass action button with 48.dp minimum touch target & TV focus feedback.
 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
    danger: Boolean = false
) {
    val tokens = VelaTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val animDuration = if (tokens.animationsEnabled) 170 else 0

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            isFocused -> 1.05f
            else -> 1f
        },
        animationSpec = tween(animDuration, easing = FastOutSlowInEasing),
        label = "btnScale"
    )

    val containerColor = when {
        danger && isFocused -> tokens.danger
        danger -> tokens.danger.copy(alpha = 0.22f)
        primary && isFocused -> tokens.accentPrimary
        primary -> tokens.accentPrimary.copy(alpha = 0.88f)
        isFocused -> tokens.glassSurfaceElevated
        else -> tokens.glassSurface
    }
    val contentColor = when {
        danger && isFocused -> Color(0xFF210306)
        danger -> tokens.danger
        primary -> Color(0xFF061518)
        else -> tokens.textPrimary
    }
    val borderColor = when {
        isFocused && primary -> Color.White.copy(alpha = 0.85f)
        isFocused && danger -> tokens.danger
        isFocused -> tokens.accentPrimary
        primary -> tokens.accentPrimary
        danger -> tokens.danger.copy(alpha = 0.45f)
        else -> tokens.glassBorder
    }

    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(if (isFocused) 2.dp else 1.dp, borderColor), shape)
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
            Spacer(Modifier.width(10.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val tokens = VelaTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(if (tokens.animationsEnabled) 150 else 0),
        label = "chipScale"
    )
    val bg = when {
        selected -> tokens.accentPrimary.copy(alpha = 0.22f)
        isFocused -> tokens.glassSurfaceElevated
        else -> tokens.glassSurface.copy(alpha = 0.55f)
    }
    val border = when {
        isFocused -> tokens.accentPrimary
        selected -> tokens.accentPrimary.copy(alpha = 0.65f)
        else -> tokens.glassBorder
    }
    val fg = when {
        selected || isFocused -> tokens.accentPrimary
        else -> tokens.textSecondary
    }
    val shape = CircleShape
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(bg)
            .border(BorderStroke(if (isFocused) 1.5.dp else 1.dp, border), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    danger: Boolean = false
) {
    val tokens = VelaTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = tween(if (tokens.animationsEnabled) 150 else 0),
        label = "iconBtnScale"
    )
    val bg = when {
        danger && isFocused -> tokens.danger
        active -> tokens.accentPrimary.copy(alpha = 0.24f)
        isFocused -> tokens.glassSurfaceElevated
        else -> tokens.glassSurface
    }
    val fg = when {
        danger && isFocused -> Color(0xFF210306)
        danger -> tokens.danger
        active || isFocused -> tokens.accentPrimary
        else -> tokens.textPrimary
    }
    val border = when {
        isFocused && danger -> tokens.danger
        isFocused -> tokens.accentPrimary
        active -> tokens.accentPrimary.copy(alpha = 0.55f)
        else -> tokens.glassBorder
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(bg)
            .border(BorderStroke(if (isFocused) 1.75.dp else 1.dp, border), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tokens.accentPrimary),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = fg, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun GlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: @Composable (() -> Unit)? = null
) {
    val tokens = VelaTheme.tokens
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val borderColor by animateColorAsState(
        targetValue = if (focused) tokens.accentPrimary else tokens.glassBorder,
        label = "fieldBorder"
    )
    Row(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (focused) tokens.glassSurfaceElevated else tokens.glassSurface)
            .border(BorderStroke(if (focused) 1.75.dp else 1.dp, borderColor), shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (focused) tokens.accentPrimary else tokens.textSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.textPrimary),
                cursorBrush = SolidColor(tokens.accentPrimary),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun GlassSettingsPanel(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = VelaTheme.tokens
    GlassPanel(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
        }
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
fun GlassDialog(
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassPanel(
            modifier = modifier
                .padding(horizontal = 40.dp, vertical = 24.dp)
                .widthIn(min = 380.dp, max = 560.dp),
            elevated = true,
            borderColor = VelaTheme.tokens.glassHighlight,
            contentPadding = PaddingValues(24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = VelaTheme.tokens.textPrimary
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun GlassModalSheet(
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.CenterEnd
    ) {
        GlassPanel(
            modifier = modifier
                .padding(24.dp)
                .widthIn(min = 340.dp, max = 460.dp)
                .pointerInput(Unit) { detectTapGestures { } },
            elevated = true,
            borderColor = VelaTheme.tokens.glassHighlight,
            contentPadding = PaddingValues(22.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium, color = VelaTheme.tokens.textPrimary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun GlassToast(
    message: String?,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        if (!message.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isError) Color(0xFF3A131A).copy(alpha = 0.94f) else tokens.glassSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (isError) tokens.danger.copy(alpha = 0.7f) else tokens.accentPrimary.copy(alpha = 0.55f)
                ),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isError) tokens.danger else tokens.textPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
fun GlassLoadingState(
    message: String = "Loading…",
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    Column(
        modifier = modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = tokens.accentPrimary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = tokens.textSecondary)
    }
}

@Composable
fun GlassEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    GlassPanel(
        modifier = modifier.widthIn(max = 580.dp),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(tokens.accentPrimary.copy(alpha = 0.14f))
                    .border(1.dp, tokens.accentPrimary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassButton(text = actionLabel, onClick = onAction, primary = true)
                    if (secondaryActionLabel != null && onSecondaryAction != null) {
                        GlassButton(text = secondaryActionLabel, onClick = onSecondaryAction)
                    }
                }
            }
        }
    }
}

@Composable
fun GlassErrorState(
    icon: ImageVector,
    title: String,
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    GlassPanel(
        modifier = modifier.widthIn(max = 560.dp),
        borderColor = tokens.danger.copy(alpha = 0.45f),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tokens.danger,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(text = title, style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Spacer(Modifier.height(20.dp))
                GlassButton(text = "Retry", onClick = onRetry, primary = true)
            }
        }
    }
}

@Composable
fun MetadataBadge(
    text: String,
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = VelaTheme.tokens
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (accent) tokens.accentPrimary.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            1.dp,
            if (accent) tokens.accentPrimary.copy(alpha = 0.45f) else tokens.glassBorder
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) tokens.accentPrimary else tokens.textPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}
