package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = DeepIndigo,
    onPrimaryContainer = RoyalBlueLight,
    secondary = SaffronGold,
    onSecondary = Color(0xFF1F1200),
    secondaryContainer = Color(0xFF452700),
    onSecondaryContainer = WarmGold,
    tertiary = CyberViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2E1065),
    onTertiaryContainer = Color(0xFFE9D5FF),
    background = ObsidianCanvas,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianBorder,
    outlineVariant = Color(0x14FFFFFF),
    error = RoseAlert,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = DeepIndigo,
    secondary = SaffronGold,
    onSecondary = Color(0xFF1F1200),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = CyberViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    background = SoftIceCanvas,
    onBackground = LightTextPrimary,
    surface = PureWhiteCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = RoseAlert,
    onError = Color.White
)

@Immutable
data class SuperEduExtendedColors(
    val isDark: Boolean,
    val glassCardBg: Color,
    val glassBorder: Color,
    val emeraldSuccess: Color,
    val goldHighlight: Color,
    val amberFire: Color,
    val cyberViolet: Color,
    val magentaPulse: Color,
    val electricCyan: Color,
    val subtleText: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val navBarBg: Color
)

val LocalSuperEduColors = staticCompositionLocalOf {
    SuperEduExtendedColors(
        isDark = true,
        glassCardBg = ObsidianCardGlass,
        glassBorder = ObsidianBorder,
        emeraldSuccess = EmeraldNeon,
        goldHighlight = SaffronGold,
        amberFire = AmberFire,
        cyberViolet = CyberViolet,
        magentaPulse = MagentaPulse,
        electricCyan = ElectricCyan,
        subtleText = ObsidianTextSecondary,
        shimmerBase = Color(0xFF1E293B),
        shimmerHighlight = Color(0xFF334155),
        navBarBg = Color(0xE60F172A)
    )
}

private val SuperEduShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    val spec = tween<Color>(durationMillis = 300)
    return target.copy(
        primary = animateColorAsState(target.primary, spec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, spec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, spec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(target.secondary, spec, label = "secondary").value,
        background = animateColorAsState(target.background, spec, label = "background").value,
        onBackground = animateColorAsState(target.onBackground, spec, label = "onBackground").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        onSurface = animateColorAsState(target.onSurface, spec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, spec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant").value,
        outline = animateColorAsState(target.outline, spec, label = "outline").value
    )
}

@Composable
fun SuperEduTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = animateColorScheme(if (isDark) DarkColorScheme else LightColorScheme)
    val spec = tween<Color>(durationMillis = 300)
    val extendedColors = SuperEduExtendedColors(
        isDark = isDark,
        glassCardBg = animateColorAsState(if (isDark) ObsidianCardGlass else Color(0xF5FFFFFF), spec, label = "glassBg").value,
        glassBorder = animateColorAsState(if (isDark) ObsidianBorder else Color(0xFFE2E8F0), spec, label = "glassBorder").value,
        emeraldSuccess = EmeraldNeon,
        goldHighlight = SaffronGold,
        amberFire = AmberFire,
        cyberViolet = CyberViolet,
        magentaPulse = MagentaPulse,
        electricCyan = ElectricCyan,
        subtleText = animateColorAsState(if (isDark) ObsidianTextSecondary else LightTextSecondary, spec, label = "subtleText").value,
        shimmerBase = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
        shimmerHighlight = if (isDark) Color(0xFF334155) else Color(0xFFF8FAFC),
        navBarBg = animateColorAsState(if (isDark) Color(0xE8131C31) else Color(0xF2FFFFFF), spec, label = "navBg").value
    )

    CompositionLocalProvider(LocalSuperEduColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = SuperEduShapes,
            content = content
        )
    }
}
