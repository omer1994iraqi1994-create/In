package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class InfinityColors(
    val glassSurface: Color,
    val glassElevated: Color,
    val glassBorder: Color,
    val glassBorderAccent: Color,
    val gradientTop: Color,
    val gradientBottom: Color,
    val safeGreen: Color,
    val safeContainer: Color,
    val warnAmber: Color,
    val warnContainer: Color,
    val dangerRose: Color,
    val dangerContainer: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalInfinityColors = staticCompositionLocalOf {
    InfinityColors(
        glassSurface = SoftIndigoCard,
        glassElevated = SoftIndigoCardElevated,
        glassBorder = CleanCardBorder,
        glassBorderAccent = CleanAccentBorder,
        gradientTop = CleanWhiteBackground,
        gradientBottom = CleanWhiteBackground,
        safeGreen = EmeraldSafeLight,
        safeContainer = Color(0xFFD1FAE5),
        warnAmber = AmberWarnLight,
        warnContainer = Color(0xFFFEF3C7),
        dangerRose = RoseDangerLight,
        dangerContainer = Color(0xFFFEE2E2),
        mutedText = SlateMutedText,
        isDark = false
    )
}

private val RecoveryDarkScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = DeepVioletContainer,
    onPrimaryContainer = OnVioletContainerDark,
    secondary = LuminousCyan,
    onSecondary = Color(0xFF042235),
    secondaryContainer = DeepCyanContainer,
    onSecondaryContainer = OnCyanContainerDark,
    tertiary = EmeraldSafe,
    onTertiary = Color(0xFF03231A),
    background = VoidObsidian,
    onBackground = TextPrimaryDark,
    surface = DeepIndigoSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = GlassCardDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFF333B6B),
    outlineVariant = Color(0xFF21264A),
    error = RoseDanger,
    onError = Color(0xFF3A0614),
    errorContainer = RoseContainerDark,
    onErrorContainer = Color(0xFFFFD8DE)
)

private val RecoveryLightScheme = lightColorScheme(
    primary = BrandRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = BrandRoyalBlueContainer,
    onPrimaryContainer = OnBrandBlueContainer,
    secondary = BrandRoyalBlueDark,
    onSecondary = Color.White,
    secondaryContainer = SoftIndigoCard,
    onSecondaryContainer = InkCharcoalText,
    tertiary = EmeraldSafeLight,
    onTertiary = Color.White,
    background = CleanWhiteBackground,
    onBackground = InkCharcoalText,
    surface = CleanWhiteBackground,
    onSurface = InkCharcoalText,
    surfaceVariant = SoftIndigoCard,
    onSurfaceVariant = SlateSecondaryText,
    outline = CleanCardBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = RoseDangerLight,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

@Composable
fun RecoveryAiTheme(
    darkTheme: Boolean = false,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RecoveryDarkScheme else RecoveryLightScheme
    val infinityColors = if (darkTheme) {
        InfinityColors(
            glassSurface = GlassCardDark.copy(alpha = 0.88f),
            glassElevated = GlassCardElevatedDark.copy(alpha = 0.94f),
            glassBorder = GlassStrokeDark,
            glassBorderAccent = GlassStrokeCyan,
            gradientTop = VoidObsidian,
            gradientBottom = Color(0xFF0A0D22),
            safeGreen = EmeraldSafe,
            safeContainer = EmeraldContainerDark,
            warnAmber = AmberWarn,
            warnContainer = AmberContainerDark,
            dangerRose = RoseDanger,
            dangerContainer = RoseContainerDark,
            mutedText = TextMutedDark,
            isDark = true
        )
    } else {
        InfinityColors(
            glassSurface = SoftIndigoCard,
            glassElevated = CleanWhiteBackground,
            glassBorder = CleanCardBorder,
            glassBorderAccent = CleanAccentBorder,
            gradientTop = CleanWhiteBackground,
            gradientBottom = CleanWhiteBackground,
            safeGreen = EmeraldSafeLight,
            safeContainer = Color(0xFFD1FAE5),
            warnAmber = AmberWarnLight,
            warnContainer = Color(0xFFFEF3C7),
            dangerRose = RoseDangerLight,
            dangerContainer = Color(0xFFFEE2E2),
            mutedText = SlateMutedText,
            isDark = false
        )
    }

    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalInfinityColors provides infinityColors,
        LocalLayoutDirection provides direction
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isArabic),
            shapes = AppShapes,
            content = content
        )
    }
}
