package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// TUMBA NOTES 1.2.3 — Minimal Paper
//
// Two complete palettes only. Every legacy colour name is kept as an alias so
// older screens and saved settings keep compiling, but they now resolve to the
// graphite/amber system instead of the retired violet/aqua branding.
// ---------------------------------------------------------------------------

// Dark — graphite & amber
val DarkBg = Color(0xFF121212)
val DarkSurface = Color(0xFF1A1A1A)
val DarkSurfaceAlt = Color(0xFF292929)
val DarkAccent = Color(0xFFD6A56C)
val DarkTextPrimary = Color(0xFFE8E4DC)
val DarkTextSecondary = Color(0xFFA1A1AA)

// Light — warm paper
val LightBg = Color(0xFFF5F1E8)
val LightSurface = Color(0xFFEAE5DA)
val LightSurfaceAlt = Color(0xFFD4CBBE)
val LightAccent = Color(0xFF88745E)
val LightTextPrimary = Color(0xFF25231F)
val LightTextSecondary = Color(0xFF81796F)

// Muted status colours that still belong to the same earth-tone family.
val TumbaDangerDark = Color(0xFFC97C6B)
val TumbaDangerLight = Color(0xFFA4584A)
val TumbaSuccessDark = Color(0xFF8FA98F)
val TumbaSuccessLight = Color(0xFF5F7358)

// ---------------------------------------------------------------------------
// Compatibility aliases. Nothing below introduces a second hue family.
// ---------------------------------------------------------------------------

val TumbaViolet = DarkAccent
val TumbaVioletDeep = LightAccent
val TumbaAqua = DarkAccent
val TumbaAquaDeep = LightAccent
val TumbaAmber = DarkAccent
val TumbaAmberDeep = LightAccent
val TumbaRose = TumbaDangerDark
val TumbaMint = TumbaSuccessDark

// Obsidian (dark) aliases
val ObsidianBg = DarkBg
val ObsidianSurface = DarkSurface
val ObsidianCard = DarkSurface
val ObsidianElevated = DarkSurfaceAlt
val ObsidianHover = DarkSurfaceAlt
val ObsidianBorder = DarkSurfaceAlt
val ObsidianTextPrimary = DarkTextPrimary
val ObsidianTextSecondary = DarkTextSecondary
val ObsidianTextMuted = DarkTextSecondary

// Slate (legacy "dim" theme) aliases — the dim theme now folds into dark.
val SlateBg = DarkBg
val SlateSurface = DarkSurface
val SlateCard = DarkSurface
val SlateElevated = DarkSurfaceAlt
val SlateBorder = DarkSurfaceAlt
val SlateTextPrimary = DarkTextPrimary
val SlateTextSecondary = DarkTextSecondary

// Paper (light) aliases
val PaperBg = LightBg
val PaperSurface = LightSurface
val PaperCard = LightSurface
val PaperElevated = LightSurfaceAlt
val PaperHover = LightSurfaceAlt
val PaperBorder = LightSurfaceAlt
val PaperTextPrimary = LightTextPrimary
val PaperTextSecondary = LightTextSecondary
val PaperTextMuted = LightTextSecondary

// Legacy accent-name aliases. They intentionally resolve to the one brand hue.
val AccentSilver = DarkAccent
val AccentTitanium = DarkAccent
val AccentPlatinum = DarkAccent
val AccentGold = DarkAccent
val AccentIce = DarkAccent
val LightAccentCharcoal = LightAccent
val LightAccentTitanium = LightAccent
val LightAccentPlatinum = LightAccent
val LightAccentGold = LightAccent
val LightAccentIce = LightAccent

// Legacy helpers now return flat colour brushes. No gradients in the UI.
val GraphiteRed = TumbaDangerDark
val GraphiteRedBg = Color(0x33C97C6B)
val GraphiteGreen = TumbaSuccessDark
val GraphiteAmber = DarkAccent

fun brandGradient(accent: Color = DarkAccent, secondary: Color = DarkAccent): Brush =
    Brush.linearGradient(listOf(accent, secondary))

fun heroGradient(accent: Color = DarkAccent, isLight: Boolean = false): Brush =
    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))

fun noteAccentGradient(accent: Color, secondary: Color): Brush =
    Brush.verticalGradient(listOf(accent, accent))
