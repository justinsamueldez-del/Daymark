package com.daymark.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.daymark.app.data.DaymarkSettings

data class DaymarkPalette(
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentSoft: Color,
    val coral: Color,
    val isDark: Boolean
) {
    companion object {
        fun from(settings: DaymarkSettings, systemDark: Boolean = true): DaymarkPalette {
            val dark = when (settings.theme) {
                "LIGHT" -> false
                "SYSTEM" -> systemDark
                else -> true
            }
            val accent = when (settings.accent) {
                "BLUE" -> Color(0xFF9FC7FF)
                "VIOLET" -> Color(0xFFC6B1FF)
                "AMBER" -> Color(0xFFFFD18A)
                "ROSE" -> Color(0xFFFFAFC0)
                else -> Color(0xFF9CE6D0)
            }
            return if (dark) DaymarkPalette(
                background = Color(0xFF09111B),
                backgroundAlt = Color(0xFF10232B),
                surface = Color(0xFF172533),
                surfaceRaised = Color(0xFF1D3040),
                border = Color(0x557E9BA7),
                text = Color(0xFFF2F6F5),
                muted = Color(0xFFA2B2B9),
                accent = accent,
                accentSoft = accent.copy(alpha = 0.16f),
                coral = Color(0xFFFFA99F),
                isDark = true
            ) else DaymarkPalette(
                background = Color(0xFFF2F6F4),
                backgroundAlt = Color(0xFFE3EFEC),
                surface = Color(0xFFFFFFFF),
                surfaceRaised = Color(0xFFEAF1EF),
                border = Color(0x33708382),
                text = Color(0xFF132321),
                muted = Color(0xFF637570),
                accent = accent,
                accentSoft = accent.copy(alpha = 0.25f),
                coral = Color(0xFFBF625A),
                isDark = false
            )
        }
    }
}

@Composable
fun DaymarkTheme(settings: DaymarkSettings, content: @Composable (DaymarkPalette) -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val basePalette = remember(settings.theme, settings.accent, systemDark) { DaymarkPalette.from(settings, systemDark) }
    val duration = if (settings.motion == "REDUCED") 0 else 420
    val animatedBackground = animateColorAsState(basePalette.background, tween(duration), label = "theme-background").value
    val animatedBackgroundAlt = animateColorAsState(basePalette.backgroundAlt, tween(duration), label = "theme-background-alt").value
    val animatedSurface = animateColorAsState(basePalette.surface, tween(duration), label = "theme-surface").value
    val animatedAccent = animateColorAsState(basePalette.accent, tween(duration), label = "theme-accent").value
    val palette = basePalette.copy(
        background = animatedBackground,
        backgroundAlt = animatedBackgroundAlt,
        surface = animatedSurface,
        accent = animatedAccent,
        accentSoft = animatedAccent.copy(alpha = if (basePalette.isDark) 0.16f else 0.25f)
    )
    val colors = if (palette.isDark) darkColorScheme(
        primary = palette.accent,
        onPrimary = Color(0xFF0A1718),
        background = palette.background,
        onBackground = palette.text,
        surface = palette.surface,
        onSurface = palette.text,
        secondary = palette.muted,
        error = palette.coral
    ) else lightColorScheme(
        primary = palette.accent,
        onPrimary = Color(0xFF10201D),
        background = palette.background,
        onBackground = palette.text,
        surface = palette.surface,
        onSurface = palette.text,
        secondary = palette.muted,
        error = palette.coral
    )
    MaterialTheme(colorScheme = colors) { content(palette) }
}
