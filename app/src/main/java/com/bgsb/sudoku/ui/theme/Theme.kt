package com.bgsb.sudoku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bgsb.sudoku.R
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.data.Settings
import com.bgsb.sudoku.data.ThemeMode

object Bgsb {
    val mustard = Color(0xFFE1AD01)
    val black = Color(0xFF000000)
    val red = Color(0xFFFF3B1F)
    val green = Color(0xFF2FA35A)
    val blue = Color(0xFF2F6BD8)
    val lime = Color(0xFFD4FF3A)
    val white = Color(0xFFF4F3EF)

    val frame = 2.dp
    val keyRadius = 6.dp
    val panelRadius = 14.dp
    val drop = 6.dp
    val press = 3.dp

    val mono = FontFamily(
        Font(R.font.space_mono_regular, FontWeight.Normal),
        Font(R.font.space_mono_bold, FontWeight.Bold),
    )
    val display = FontFamily(Font(R.font.anton_regular, FontWeight.Normal))
}

@Immutable
data class Colors(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val fg: Color,
    val fgDim: Color,
    val line: Color,
    val frame: Color,
    val shadow: Color,
    val accent: Color,
    val accentDeep: Color,
    val onAccent: Color,
    val key: Color,
    val keyShadow: Color,
    val keyInk: Color,
    val pad: Color,
    val padShadow: Color,
    val padInk: Color,
    val error: Color,
    val ok: Color,
    val note: Color,
    val lcd: Color,
    val lcdOff: Color,
)

fun colors(dark: Boolean, settings: Settings): Colors {
    val palette = Rewards.palettes.firstOrNull { it.id == settings.palette } ?: Rewards.palettes.first()
    val accent = Color(palette.accent)
    val deep = Color(palette.deep)
    val noteSetting = Rewards.noteColors.firstOrNull { it.id == settings.noteColor }
    val onAccent = if (accent.luminance() > 0.35f) Bgsb.black else Bgsb.white
    return if (dark) {
        val fgDim = Color(0xFF8A8985)
        Colors(
            dark = true,
            bg = Bgsb.black,
            surface = Color(0xFF0D0E0F),
            surface2 = Color(0xFF16171A),
            surface3 = Color(0xFF222326),
            fg = Color(0xFFECEAE4),
            fgDim = fgDim,
            line = Color(0xFF2E2F33),
            frame = Color(0xFF2E2F33),
            shadow = deep,
            accent = accent,
            accentDeep = deep,
            onAccent = onAccent,
            key = Color(0xFF26272A),
            keyShadow = Color(0xFF050506),
            keyInk = Color(0xFFECEAE4),
            pad = Color(0xFFDDDDD7),
            padShadow = Color(0xFF5E5F5B),
            padInk = Color(0xFF111111),
            error = Bgsb.red,
            ok = Bgsb.green,
            note = noteColor(noteSetting?.color, fgDim, accent),
            lcd = accent,
            lcdOff = accent.copy(alpha = 0.12f),
        )
    } else {
        val fgDim = Color(0xFF6A645A)
        Colors(
            dark = false,
            bg = Color(0xFFE7E1D2),
            surface = Color(0xFFF3EFE4),
            surface2 = Color(0xFFE7E1D2),
            surface3 = Color(0xFFD9D1BE),
            fg = Color(0xFF111111),
            fgDim = fgDim,
            line = Color(0xFFCFC7B6),
            frame = Color(0xFF111111),
            shadow = Color(0xFF111111),
            accent = deep,
            accentDeep = deep,
            onAccent = if (deep.luminance() > 0.35f) Bgsb.black else Bgsb.white,
            key = Color(0xFF2A2A2A),
            keyShadow = Color(0xFF0F0F0F),
            keyInk = Color(0xFFE6E4DE),
            pad = Color(0xFFFBF9F3),
            padShadow = Color(0xFFB4AE9F),
            padInk = Color(0xFF111111),
            error = Color(0xFFD62A10),
            ok = Color(0xFF1F8A47),
            note = noteColor(noteSetting?.color, fgDim, deep),
            lcd = accent,
            lcdOff = accent.copy(alpha = 0.12f),
        )
    }
}

private fun noteColor(value: Long?, dim: Color, accent: Color): Color = when (value) {
    null -> dim
    0L -> accent
    else -> Color(value)
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

val LocalColors = staticCompositionLocalOf { colors(true, Settings()) }

object Type {
    val display = TextStyle(fontFamily = Bgsb.display, fontSize = 56.sp, lineHeight = 52.sp, letterSpacing = (-0.01).em)
    val heading = TextStyle(fontFamily = Bgsb.display, fontSize = 32.sp, lineHeight = 32.sp)
    val body = TextStyle(fontFamily = Bgsb.mono, fontSize = 14.sp, lineHeight = 22.sp)
    val small = TextStyle(fontFamily = Bgsb.mono, fontSize = 12.sp, lineHeight = 18.sp)
    val kicker = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.2.em)
    val key = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.06.em)
}

@Composable
fun SudokuTheme(settings: Settings, content: @Composable () -> Unit) {
    val dark = when (settings.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.SCREEN -> true
        ThemeMode.PAPER -> false
    }
    val c = colors(dark, settings)
    val scheme = if (dark) {
        darkColorScheme(primary = c.accent, onPrimary = c.onAccent, background = c.bg, surface = c.surface, onSurface = c.fg, onBackground = c.fg)
    } else {
        lightColorScheme(primary = c.accent, onPrimary = c.onAccent, background = c.bg, surface = c.surface, onSurface = c.fg, onBackground = c.fg)
    }
    CompositionLocalProvider(LocalColors provides c) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
