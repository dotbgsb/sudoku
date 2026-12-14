package com.bgsb.sudoku.ui.screens

import com.bgsb.sudoku.ui.components.LocalBoardStyle
import com.bgsb.sudoku.ui.components.Timer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import com.bgsb.sudoku.ui.rewardText
import com.bgsb.sudoku.ui.name
import com.bgsb.sudoku.ui.text
import androidx.compose.ui.res.stringResource
import com.bgsb.sudoku.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.bgsb.sudoku.AppModel
import com.bgsb.sudoku.audio.Sfx
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.game.Game
import com.bgsb.sudoku.ui.components.Board
import com.bgsb.sudoku.ui.components.Cell
import com.bgsb.sudoku.ui.components.Frame
import com.bgsb.sudoku.ui.components.Key
import com.bgsb.sudoku.ui.components.KeyStyle
import com.bgsb.sudoku.ui.components.Lcd
import com.bgsb.sudoku.ui.components.LocalFeedback
import com.bgsb.sudoku.ui.components.Mark
import com.bgsb.sudoku.ui.components.SevenSeg
import com.bgsb.sudoku.ui.components.Tag
import com.bgsb.sudoku.ui.components.TagStyle
import com.bgsb.sudoku.ui.components.TextKey
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.components.clock
import com.bgsb.sudoku.ui.components.hardShadow
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type
import kotlinx.coroutines.delay

@Composable
fun GameScreen(model: AppModel) {
    val game = model.game ?: return
    val c = LocalColors.current
    val feedback = LocalFeedback.current
    val s = model.settings
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(game) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(1000)
                if (!game.complete) game.elapsed++
            }
        }
    }

    fun act(sfx: Sfx?) {
        if (sfx == null) return
        feedback(sfx)
        model.saveGame()
        if (sfx == Sfx.WIN) {
            model.finish()
            if (model.win?.unlocked?.isNotEmpty() == true) feedback(Sfx.UNLOCK)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextKey("<", { model.back() }, style = KeyStyle.GHOST, height = 40.dp)
                Spacer(Modifier.width(10.dp))
                Tag(game.difficulty.text(), TagStyle.ACCENT)
                Spacer(Modifier.weight(1f))
                if (s.showTimer) {
                    val open = game.givens.count { it == 0 }
                    val filled = (0 until 81).count { game.givens[it] == 0 && game.values[it] != 0 && !game.wrong(it) }
                    Timer(game.elapsed, s.timerStyle, if (open == 0) 1f else filled.toFloat() / open)
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .hardShadow(c.shadow)
            ) {
                CompositionLocalProvider(LocalBoardStyle provides s.boardStyle) {
                Board(
                    rows = 9,
                    cols = 9,
                    cell = { i -> cellFor(game, i, s.highlightPeers, s.highlightSame, s.highlightMistakes) },
                    modifier = Modifier.padding(0.dp),
                    onTap = { i ->
                        feedback(Sfx.TAP)
                        game.select(i)
                    },
                )
                }
            }

            Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                val hint = game.hint
                if (hint != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(c.surface2)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Txt("?", Type.key.copy(fontSize = 18.sp), c.accent)
                        Spacer(Modifier.width(10.dp))
                        Txt(hint.text(), Type.small, c.fg)
                    }
                } else {
                    Txt(
                        if (game.notesMode) "// " + stringResource(R.string.notes_on) else stringResource(R.string.mistakes_hints, game.mistakes, game.hints),
                        Type.small,
                        c.fgDim,
                        Modifier.padding(top = 12.dp),
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextKey(stringResource(R.string.undo), { act(game.undo()) }, Modifier.weight(1f), enabled = game.canUndo, sfx = null)
                TextKey(stringResource(R.string.erase), { act(game.erase()) }, Modifier.weight(1f), sfx = null)
                TextKey(stringResource(R.string.notes), { game.notesMode = !game.notesMode }, Modifier.weight(1f), style = if (game.notesMode) KeyStyle.PAD else KeyStyle.KEY, led = game.notesMode)
                TextKey(stringResource(R.string.hint), { act(game.hint()) }, Modifier.weight(1f), style = KeyStyle.ACCENT, sfx = null)
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (d in 1..9) {
                    val left = game.remaining(d)
                    Key(
                        onClick = { act(game.input(d, s.autoRemoveNotes)) },
                        modifier = Modifier.weight(1f),
                        style = KeyStyle.PAD,
                        enabled = left > 0,
                        height = 62.dp,
                        sfx = null,
                    ) { ink ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Txt("$d", Type.key.copy(fontSize = 24.sp, fontWeight = if (game.notesMode) FontWeight.Normal else FontWeight.Bold), if (game.notesMode) c.note else ink)
                            Txt("$left", Type.small.copy(fontSize = 9.sp), ink.copy(alpha = 0.55f))
                        }
                    }
                }
            }
            }
        }

        val win = model.win
        AnimatedVisibility(win != null, enter = fadeIn() + slideInVertically { it / 8 }, exit = fadeOut()) {
            if (win != null) WinOverlay(model, game)
        }
    }
}

private fun cellFor(game: Game, i: Int, peers: Boolean, same: Boolean, mistakes: Boolean): Cell {
    val sel = game.selected
    val hint = game.hint
    val value = game.values[i]
    val selValue = if (sel >= 0) game.values[sel] else 0
    val mark = when {
        hint != null && hint.cell == i -> Mark.TARGET
        i == sel -> Mark.FOCUS
        hint?.unit != null && i in Sudoku.units[hint.unit] -> Mark.UNIT
        same && selValue != 0 && value == selValue -> Mark.SAME
        peers && sel >= 0 && i in Sudoku.peers[sel] -> Mark.PEER
        else -> Mark.NONE
    }
    val glow = if (same && selValue != 0) Sudoku.bit(selValue) else 0
    return Cell(
        value = value,
        notes = game.notes[i],
        given = game.given(i),
        wrong = mistakes && game.wrong(i),
        mark = mark,
        glow = glow,
    )
}

@Composable
private fun WinOverlay(model: AppModel, game: Game) {
    val win = model.win ?: return
    val c = LocalColors.current
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable(remember { MutableInteractionSource() }, null) {}
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Frame(Modifier.fillMaxWidth(), head = stringResource(R.string.result), headAccent = game.difficulty.text(), frameColor = c.accent, shadowColor = c.accentDeep) {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Txt(stringResource(R.string.solved).uppercase(), Type.display, c.fg)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Lcd { SevenSeg(clock(win.time), 34.dp) }
                    Spacer(Modifier.width(12.dp))
                    if (win.best) Tag(stringResource(R.string.new_best), TagStyle.LIME)
                }
                Txt(stringResource(R.string.mistakes_hints, win.mistakes, win.hints), Type.body, c.fgDim)
                if (win.unlocked.isNotEmpty()) {
                    Txt(stringResource(R.string.unlocked).uppercase(), Type.kicker, c.accent)
                    win.unlocked.forEach { a ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tag(a.kind.text(), TagStyle.ACCENT)
                            Spacer(Modifier.width(8.dp))
                            Txt("${a.name()} → ${a.rewardText()}", Type.small, c.fg)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextKey(stringResource(R.string.home), { model.closeGame() }, Modifier.weight(1f))
                    TextKey(stringResource(R.string.next), {
                        val d = game.difficulty
                        model.closeGame()
                        model.newGame(d)
                    }, Modifier.weight(1f), style = KeyStyle.ACCENT)
                }
            }
        }
    }
}
