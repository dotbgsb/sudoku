package com.bgsb.sudoku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bgsb.sudoku.AppModel
import com.bgsb.sudoku.audio.Sfx
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.data.Settings
import com.bgsb.sudoku.data.ThemeMode
import com.bgsb.sudoku.ui.components.Frame
import com.bgsb.sudoku.ui.components.KeyStyle
import com.bgsb.sudoku.ui.components.LocalFeedback
import com.bgsb.sudoku.ui.components.Page
import com.bgsb.sudoku.ui.components.SectionTitle
import com.bgsb.sudoku.ui.components.TextKey
import com.bgsb.sudoku.ui.components.Toggle
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.theme.Bgsb
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

@Composable
fun SettingsScreen(model: AppModel) {
    val s = model.settings
    val owned = model.owned
    val set: (Settings) -> Unit = { model.update(it) }
    Page("01 // options", "settings", { model.back() }) {
        SectionTitle("01", "look")
        Frame {
            Label("theme")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    TextKey(
                        when (m) {
                            ThemeMode.SYSTEM -> "auto"
                            ThemeMode.SCREEN -> "dark"
                            ThemeMode.PAPER -> "light"
                        },
                        { set(s.copy(theme = m)) },
                        Modifier.weight(1f),
                        style = if (s.theme == m) KeyStyle.ACCENT else KeyStyle.KEY,
                        height = 42.dp,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Label("palette")
            Swatches(
                items = Rewards.palettes.map { Swatch(it.id, it.name, Color(it.accent)) },
                selected = s.palette,
                owned = owned,
                onPick = { set(s.copy(palette = it)) },
            )
            Spacer(Modifier.height(18.dp))
            Label("note color")
            val c = LocalColors.current
            Swatches(
                items = Rewards.noteColors.map {
                    Swatch(it.id, it.name, when (it.color) { null -> c.fgDim; 0L -> c.accent; else -> Color(it.color) })
                },
                selected = s.noteColor,
                owned = owned,
                onPick = { set(s.copy(noteColor = it)) },
            )
        }

        SectionTitle("02", "sound")
        Frame {
            Switch("sound", s.sound) { set(s.copy(sound = it)) }
            Switch("vibration", s.haptics) { set(s.copy(haptics = it)) }
            Spacer(Modifier.height(10.dp))
            Label("sound pack")
            val feedback = LocalFeedback.current
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Rewards.soundPacks.forEach { p ->
                    val have = p.id in owned
                    val source = Rewards.achievements.firstOrNull { it.reward == p.id }
                    TextKey(
                        if (have) p.name else "${p.name} · locked",
                        {
                            if (have) {
                                set(s.copy(soundPack = p.id))
                                model.sounds.play(p.id, Sfx.PLACE)
                            } else feedback(Sfx.ERROR)
                        },
                        Modifier.fillMaxWidth(),
                        style = if (s.soundPack == p.id) KeyStyle.ACCENT else KeyStyle.KEY,
                        enabled = true,
                        height = 42.dp,
                        led = if (have) s.soundPack == p.id else null,
                        sfx = null,
                    )
                    if (!have && source != null) Txt("// ${source.about} to unlock", Type.small, LocalColors.current.fgDim)
                }
            }
        }

        SectionTitle("03", "game")
        Frame {
            Switch("show timer", s.showTimer) { set(s.copy(showTimer = it)) }
            Switch("show mistakes", s.highlightMistakes) { set(s.copy(highlightMistakes = it)) }
            Switch("highlight same numbers", s.highlightSame) { set(s.copy(highlightSame = it)) }
            Switch("highlight row, column, box", s.highlightPeers) { set(s.copy(highlightPeers = it)) }
            Switch("clear notes after a number", s.autoRemoveNotes) { set(s.copy(autoRemoveNotes = it)) }
        }
    }
}

@Composable
private fun Label(text: String) {
    Txt(text.uppercase(), Type.kicker, LocalColors.current.fgDim, Modifier.padding(bottom = 10.dp))
}

@Composable
private fun Switch(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(label, Type.body, modifier = Modifier.weight(1f))
        Toggle(value, onChange)
    }
}

private data class Swatch(val id: String, val name: String, val color: Color)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Swatches(items: List<Swatch>, selected: String, owned: Set<String>, onPick: (String) -> Unit) {
    val c = LocalColors.current
    val feedback = LocalFeedback.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { item ->
            val have = item.id in owned
            Column(
                Modifier
                    .width(64.dp)
                    .clickable {
                        if (have) {
                            feedback(Sfx.TAP)
                            onPick(item.id)
                        } else feedback(Sfx.ERROR)
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .then(if (item.id == selected) Modifier.border(Bgsb.frame, c.fg, CircleShape).padding(5.dp) else Modifier)
                        .clip(CircleShape)
                        .alpha(if (have) 1f else 0.3f)
                        .background(item.color),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!have) Txt("?", Type.key, Bgsb.black)
                }
                Spacer(Modifier.height(4.dp))
                Txt(item.name, Type.small, if (have) c.fg else c.fgDim, maxLines = 1)
            }
        }
    }
    if (items.any { it.id !in owned }) {
        Spacer(Modifier.height(8.dp))
        Txt("// locked colors come from achievements in extras", Type.small, c.fgDim)
    }
}
