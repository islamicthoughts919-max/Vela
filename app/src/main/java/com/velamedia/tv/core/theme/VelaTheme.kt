package com.velamedia.tv.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.velamedia.tv.core.models.UserSettings

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

@Immutable
data class VelaTokens(
    val background: Color,
    val backgroundSecondary: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val danger: Color,
    val warning: Color,
    val success: Color,
    val cardRadius: Dp,
    val panelRadius: Dp,
    val surfaceAlpha: Float,
    val borderAlpha: Float,
    val animationsEnabled: Boolean,
    val backgroundDimming: Float,
    val compactDensity: Boolean
)

val DefaultVelaTokens = VelaTokens(
    background = Color(0xFF090D15),
    backgroundSecondary = Color(0xFF101725),
    glassSurface = Color(0xFF1A2739).copy(alpha = 0.68f),
    glassSurfaceElevated = Color(0xFF22334B).copy(alpha = 0.80f),
    glassBorder = Color.White.copy(alpha = 0.12f),
    glassHighlight = Color.White.copy(alpha = 0.18f),
    accentPrimary = Color(0xFF75DED2),
    accentSecondary = Color(0xFF8CA8FF),
    textPrimary = Color(0xFFF5F7FB),
    textSecondary = Color(0xFF9AA7B8),
    textMuted = Color(0xFF6B7A90),
    danger = Color(0xFFFF6B7A),
    warning = Color(0xFFFFC86B),
    success = Color(0xFF6CE5B1),
    cardRadius = 16.dp,
    panelRadius = 22.dp,
    surfaceAlpha = 0.68f,
    borderAlpha = 0.12f,
    animationsEnabled = true,
    backgroundDimming = 0.55f,
    compactDensity = false
)

val LocalVelaTokens = staticCompositionLocalOf { DefaultVelaTokens }

object VelaTheme {
    val tokens: VelaTokens
        @Composable get() = LocalVelaTokens.current
}

private val VelaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.8).sp
    ),
    displayMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun VelaTvTheme(
    settings: UserSettings = UserSettings(),
    content: @Composable () -> Unit
) {
    val bg = if (settings.darkAmoledTheme) Color(0xFF04060B) else Color(0xFF090D15)
    val bgSec = if (settings.darkAmoledTheme) Color(0xFF0B101A) else Color(0xFF101725)
    val surfaceAlpha = settings.glassIntensity.surfaceAlpha
    val borderAlpha = settings.glassIntensity.borderAlpha
    val accentPrimary = Color(settings.accentPreset.primaryHex)
    val accentSecondary = Color(settings.accentPreset.secondaryHex)
    val radius = settings.cornerRadius.radiusDp.dp

    val tokens = VelaTokens(
        background = bg,
        backgroundSecondary = bgSec,
        glassSurface = Color(0xFF1A2739).copy(alpha = surfaceAlpha),
        glassSurfaceElevated = Color(0xFF213147).copy(alpha = (surfaceAlpha + 0.14f).coerceAtMost(0.92f)),
        glassBorder = Color.White.copy(alpha = borderAlpha),
        glassHighlight = Color.White.copy(alpha = (borderAlpha + 0.08f).coerceAtMost(0.28f)),
        accentPrimary = accentPrimary,
        accentSecondary = accentSecondary,
        textPrimary = Color(0xFFF5F7FB),
        textSecondary = Color(0xFF9AA7B8),
        textMuted = Color(0xFF6B7A90),
        danger = Color(0xFFFF6B7A),
        warning = Color(0xFFFFC86B),
        success = Color(0xFF6CE5B1),
        cardRadius = radius,
        panelRadius = (radius + 6.dp),
        surfaceAlpha = surfaceAlpha,
        borderAlpha = borderAlpha,
        animationsEnabled = settings.animationsEnabled,
        backgroundDimming = settings.backgroundDimming,
        compactDensity = settings.contentDensity.name == "COMPACT"
    )

    val colorScheme = darkColorScheme(
        primary = accentPrimary,
        onPrimary = Color(0xFF061518),
        secondary = accentSecondary,
        onSecondary = Color(0xFF081226),
        background = bg,
        onBackground = Color(0xFFF5F7FB),
        surface = bgSec,
        onSurface = Color(0xFFF5F7FB),
        surfaceVariant = Color(0xFF1A2739),
        onSurfaceVariant = Color(0xFF9AA7B8),
        outline = Color.White.copy(alpha = borderAlpha),
        error = Color(0xFFFF6B7A),
        onError = Color(0xFF260509)
    )

    val shapes = Shapes(
        small = RoundedCornerShape(radius * 0.6f),
        medium = RoundedCornerShape(radius),
        large = RoundedCornerShape(radius + 6.dp)
    )

    CompositionLocalProvider(LocalVelaTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VelaTypography,
            shapes = shapes,
            content = content
        )
    }
}
