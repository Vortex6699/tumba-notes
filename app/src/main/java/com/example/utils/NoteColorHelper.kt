package com.example.utils

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

object NoteColorHelper {
    val tones = listOf("#0D0D0D", "#171717", "#202020", "#292929")
    val labels = listOf("#FFFFFF", "#A3A3A3", "#737373", "#292929")
    fun getPalette(isLight: Boolean) = if (isLight) listOf("#FFFFFF", "#F5F5F5", "#EAEAEA", "#D4D4D4") else tones
    fun getEffectiveNoteBg(rawColor: String, isLight: Boolean, defaultCardBg: Color): Color {
        val palette = getPalette(isLight)
        return if (rawColor.uppercase() in palette) Color(android.graphics.Color.parseColor(rawColor)) else defaultCardBg
    }
    fun label(rawColor: String, fallback: Color): Color =
        if (rawColor.uppercase() in labels.take(3)) Color(android.graphics.Color.parseColor(rawColor)) else fallback
    fun getTextColorForBackground(bgColor: Color) = if (bgColor.red > 0.5f) LightTextPrimary else DarkTextPrimary
    fun getSecondaryTextColorForBackground(bgColor: Color) = if (bgColor.red > 0.5f) LightTextSecondary else DarkTextSecondary
}
