package com.bgsb.sudoku.ui.screens

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.CompositionLocalProvider
import com.bgsb.sudoku.ui.timerName
import com.bgsb.sudoku.ui.boardName
import com.bgsb.sudoku.ui.components.Mark
import com.bgsb.sudoku.ui.components.LocalBoardStyle
import com.bgsb.sudoku.ui.components.Timer
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.ui.components.hardShadow
import com.bgsb.sudoku.ui.components.Cell
import com.bgsb.sudoku.ui.components.Board
import com.bgsb.sudoku.ui.soundName
import com.bgsb.sudoku.ui.noteName
import com.bgsb.sudoku.ui.paletteName
import com.bgsb.sudoku.ui.about
import com.bgsb.sudoku.ui.Languages
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.res.stringResource
import com.bgsb.sudoku.R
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
import androidx.compose.ui.text.style.TextAlign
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
    Page("01 // " + stringResource(R.string.kicker_options), stringResource(R.string.settings), { model.back() }) {
        SectionTitle("01", stringResource(R.string.look))
        Frame {
            Label(stringResource(R.string.theme))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    TextKey(
                        when (m) {
                            ThemeMode.SYSTEM -> stringResource(R.string.theme_auto)
                            ThemeMode.SCREEN -> stringResource(R.string.theme_dark)
                            ThemeMode.PAPER -> stringResource(R.string.theme_light)
                        },
                        { set(s.copy(theme = m)) },
                        Modifier.weight(1f),
                        style = if (s.theme == m) KeyStyle.ACCENT else KeyStyle.KEY,
                        height = 42.dp,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Label(stringResource(R.string.palette))
            Swatches(
                items = Rewards.palettes.map { Swatch(it.id, paletteName(it.id), Color(it.accent)) },
                selected = s.palette,
                owned = owned,
                onPick = { set(s.copy(palette = it)) },
            )
            Spacer(Modifier.height(18.dp))
            Label(stringResource(R.string.note_color))
            val c = LocalColors.current
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 14.dp)) {
                Box(Modifier.size(64.dp).hardShadow(c.shadow, 3.dp)) {
                    Board(1, 1, { Cell(0, notes = listOf(1, 3, 5, 7, 9).fold(0) { m, d -> m or Sudoku.bit(d) }) }, thickEvery = 1)
                }
                Spacer(Modifier.width(14.dp))
                Txt(stringResource(R.string.note_color_about), Type.small, c.fgDim, Modifier.weight(1f))
            }
            Swatches(
                items = Rewards.noteColors.map {
                    Swatch(it.id, noteName(it.id), when (it.color) { null -> c.fgDim; 0L -> c.accent; else -> Color(it.color) })
                },
                selected = s.noteColor,
                owned = owned,
                onPick = { set(s.copy(noteColor = it)) },
            )
            Spacer(Modifier.height(18.dp))
            Label(stringResource(R.string.board))
            Box(Modifier.padding(bottom = 14.dp).width(150.dp).hardShadow(c.shadow, 3.dp)) {
                CompositionLocalProvider(LocalBoardStyle provides s.boardStyle) {
                    Board(3, 3, { i -> previewCells[i] }, thickEvery = 0)
                }
            }
            Choices(Rewards.boards, s.boardStyle, owned, { boardName(it) }) { set(s.copy(boardStyle = it)) }
            Spacer(Modifier.height(18.dp))
            Label(stringResource(R.string.timer))
            Box(Modifier.padding(bottom = 14.dp).heightIn(min = 52.dp), contentAlignment = Alignment.CenterStart) {
                Timer(754, s.timerStyle, 0.6f)
            }
            Choices(Rewards.timers, s.timerStyle, owned, { timerName(it) }) { set(s.copy(timerStyle = it)) }
        }

        SectionTitle("02", stringResource(R.string.sound))
        Frame {
            Switch(stringResource(R.string.sound), s.sound) { set(s.copy(sound = it)) }
            Switch(stringResource(R.string.vibration), s.haptics) { set(s.copy(haptics = it)) }
            Spacer(Modifier.height(10.dp))
            Label(stringResource(R.string.sound_pack))
            val feedback = LocalFeedback.current
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Rewards.soundPacks.forEach { p ->
                    val have = p.id in owned
                    val source = Rewards.achievements.firstOrNull { it.reward == p.id }
                    TextKey(
                        if (have) soundName(p.id) else stringResource(R.string.locked_item, soundName(p.id)),
                        {
                            if (have) {
                                set(s.copy(soundPack = p.id))
                                model.sounds.play(p.id, Sfx.START)
                            } else feedback(Sfx.ERROR)
                        },
                        Modifier.fillMaxWidth(),
                        style = if (s.soundPack == p.id) KeyStyle.ACCENT else KeyStyle.KEY,
                        enabled = true,
                        height = 42.dp,
                        led = if (have) s.soundPack == p.id else null,
                        sfx = null,
                    )
                    if (!have && source != null) Txt("// " + stringResource(R.string.unlock_with, source.about()), Type.small, LocalColors.current.fgDim)
                }
            }
        }

        SectionTitle("03", stringResource(R.string.game))
        Frame {
            Switch(stringResource(R.string.show_timer), s.showTimer) { set(s.copy(showTimer = it)) }
            Switch(stringResource(R.string.show_mistakes), s.highlightMistakes) { set(s.copy(highlightMistakes = it)) }
            Switch(stringResource(R.string.highlight_same), s.highlightSame) { set(s.copy(highlightSame = it)) }
            Switch(stringResource(R.string.highlight_peers), s.highlightPeers) { set(s.copy(highlightPeers = it)) }
            Switch(stringResource(R.string.clear_notes), s.autoRemoveNotes) { set(s.copy(autoRemoveNotes = it)) }
        }

        SectionTitle("04", stringResource(R.string.language))
        Frame {
            val activity = LocalActivity.current
            val pick: (String) -> Unit = { tag ->
                if (tag != s.language) {
                    set(s.copy(language = tag))
                    activity?.recreate()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LangKey(stringResource(R.string.language_system), s.language == "") { pick("") }
                Languages.all.forEach { (tag, name) -> LangKey(name, s.language == tag) { pick(tag) } }
            }
        }
    }
}

private val previewCells = listOf(
    Cell(5), Cell(0, notes = Sudoku.bit(2) or Sudoku.bit(7)), Cell(8, given = false),
    Cell(0, mark = Mark.FOCUS), Cell(3), Cell(0),
    Cell(9, given = false), Cell(0, notes = Sudoku.bit(1) or Sudoku.bit(4) or Sudoku.bit(6)), Cell(1),
)

@Composable
private fun Choices(ids: List<String>, selected: String, owned: Set<String>, name: @Composable (String) -> String, onPick: (String) -> Unit) {
    val feedback = LocalFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ids.forEach { id ->
            val have = id in owned
            val source = Rewards.achievements.firstOrNull { it.reward == id }
            TextKey(
                if (have) name(id) else stringResource(R.string.locked_item, name(id)),
                { if (have) onPick(id) else feedback(Sfx.ERROR) },
                Modifier.fillMaxWidth(),
                style = if (selected == id) KeyStyle.ACCENT else KeyStyle.KEY,
                height = 42.dp,
                led = if (have) selected == id else null,
            )
            if (!have && source != null) Txt("// " + stringResource(R.string.unlock_with, source.about()), Type.small, LocalColors.current.fgDim)
        }
    }
}

@Composable
private fun LangKey(name: String, active: Boolean, onClick: () -> Unit) {
    TextKey(name, onClick, Modifier.fillMaxWidth(), style = if (active) KeyStyle.ACCENT else KeyStyle.KEY, height = 42.dp, led = active)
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
                Txt(item.name, Type.small, if (have) c.fg else c.fgDim, align = TextAlign.Center, maxLines = 2)
            }
        }
    }
    if (items.any { it.id !in owned }) {
        Spacer(Modifier.height(8.dp))
        Txt("// " + stringResource(R.string.locked_colors), Type.small, c.fgDim)
    }
}
