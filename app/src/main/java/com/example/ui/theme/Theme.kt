package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class TumbaCustomColors(
    val bgMain: Color,
    val bgSidebar: Color,
    val bgCard: Color,
    val bgElevated: Color,
    val bgHover: Color,
    val borderColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val danger: Color,
    val dangerBg: Color,
    val isLight: Boolean = false,
    /** Kept for source compatibility; the 1.2.3 identity uses one flat brand hue. */
    val accentSecondary: Color = DarkAccent,
    /** Kept for reminders and time-sensitive accents. */
    val accentWarm: Color = DarkAccent,
    val success: Color = TumbaSuccessDark
) {
    val background: Color get() = bgMain
    val cardBackground: Color get() = bgCard
    val panelBackground: Color get() = bgElevated
    val border: Color get() = borderColor

    /** Flat accent brush. The redesign does not use gradients. */
    val brandBrush: Brush
        get() = Brush.linearGradient(listOf(accent, accent))

    val warmBrush: Brush
        get() = Brush.linearGradient(listOf(accentWarm, accentWarm))

    val surfaceWash: Brush
        get() = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
}

typealias TumbaColors = TumbaCustomColors

private val DarkColors = TumbaCustomColors(
    bgMain = DarkBg,
    bgSidebar = DarkSurface,
    bgCard = DarkSurface,
    bgElevated = DarkSurfaceAlt,
    bgHover = DarkSurfaceAlt,
    borderColor = DarkSurfaceAlt,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextSecondary,
    accent = DarkAccent,
    danger = TumbaDangerDark,
    dangerBg = Color(0x33C97C6B),
    isLight = false,
    accentSecondary = DarkAccent,
    accentWarm = DarkAccent,
    success = TumbaSuccessDark
)

private val LightColors = TumbaCustomColors(
    bgMain = LightBg,
    bgSidebar = LightSurface,
    bgCard = LightSurface,
    bgElevated = LightSurfaceAlt,
    bgHover = LightSurfaceAlt,
    borderColor = LightSurfaceAlt,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextSecondary,
    accent = LightAccent,
    danger = TumbaDangerLight,
    dangerBg = Color(0x33A4584A),
    isLight = true,
    accentSecondary = LightAccent,
    accentWarm = LightAccent,
    success = TumbaSuccessLight
)

val LocalTumbaColors = staticCompositionLocalOf { DarkColors }

fun getAccentColor(accentName: String, isLight: Boolean = false): Color =
    if (isLight) LightAccent else DarkAccent

fun getSecondaryAccentColor(accentName: String, isLight: Boolean = false): Color =
    getAccentColor(accentName, isLight)

/** Normalises legacy saved values such as "dim" onto the two supported themes. */
fun normalizeThemeName(themeName: String): String =
    if (themeName.equals("light", ignoreCase = true)) "light" else "dark"

/** Smoothly animates every surface/text token during a theme switch. */
@Composable
private fun animatePalette(target: TumbaCustomColors): TumbaCustomColors {
    val spec = tween<Color>(durationMillis = 220)
    @Composable
    fun animate(value: Color, label: String) =
        animateColorAsState(targetValue = value, animationSpec = spec, label = label).value

    return TumbaCustomColors(
        bgMain = animate(target.bgMain, "bgMain"),
        bgSidebar = animate(target.bgSidebar, "bgSidebar"),
        bgCard = animate(target.bgCard, "bgCard"),
        bgElevated = animate(target.bgElevated, "bgElevated"),
        bgHover = animate(target.bgHover, "bgHover"),
        borderColor = animate(target.borderColor, "border"),
        textPrimary = animate(target.textPrimary, "textPrimary"),
        textSecondary = animate(target.textSecondary, "textSecondary"),
        textMuted = animate(target.textMuted, "textMuted"),
        accent = animate(target.accent, "accent"),
        danger = animate(target.danger, "danger"),
        dangerBg = animate(target.dangerBg, "dangerBg"),
        isLight = target.isLight,
        accentSecondary = animate(target.accentSecondary, "accentSecondary"),
        accentWarm = animate(target.accentWarm, "accentWarm"),
        success = animate(target.success, "success")
    )
}

@Composable
fun TumbaTheme(
    themeName: String = "dark",
    accentName: String = "silver",
    language: String = "uk",
    content: @Composable () -> Unit
) {
    val isLight = normalizeThemeName(themeName) == "light"
    val strings = getStringsForLanguage(language)
    val palette = animatePalette(if (isLight) LightColors else DarkColors)

    val colorScheme = if (isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = LightBg,
            secondary = palette.accent,
            onSecondary = LightBg,
            tertiary = palette.accent,
            background = palette.bgMain,
            surface = palette.bgCard,
            surfaceVariant = palette.bgElevated,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderColor,
            error = palette.danger
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = DarkBg,
            secondary = palette.accent,
            onSecondary = DarkBg,
            tertiary = palette.accent,
            background = palette.bgMain,
            surface = palette.bgCard,
            surfaceVariant = palette.bgElevated,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderColor,
            error = palette.danger
        )
    }

    CompositionLocalProvider(
        LocalTumbaColors provides palette,
        LocalTumbaStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
