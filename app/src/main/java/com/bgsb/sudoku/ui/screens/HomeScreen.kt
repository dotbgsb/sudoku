package com.bgsb.sudoku.ui.screens

import com.bgsb.sudoku.ui.text
import androidx.compose.ui.res.stringResource
import com.bgsb.sudoku.R
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bgsb.sudoku.AppModel
import com.bgsb.sudoku.Screen
import com.bgsb.sudoku.engine.Difficulty
import com.bgsb.sudoku.ui.components.Frame
import com.bgsb.sudoku.ui.components.Key
import com.bgsb.sudoku.ui.components.KeyStyle
import com.bgsb.sudoku.ui.components.Lcd
import com.bgsb.sudoku.ui.components.Led
import com.bgsb.sudoku.ui.components.Meter
import com.bgsb.sudoku.ui.components.SectionTitle
import com.bgsb.sudoku.ui.components.SevenSeg
import com.bgsb.sudoku.ui.components.TextKey
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.components.clock
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

@Composable
fun HomeScreen(model: AppModel) {
    val c = LocalColors.current
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Txt(".bgsb", Type.body.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), c.lcd)
        Txt(stringResource(R.string.title).uppercase(), Type.display.copy(fontSize = 84.sp, lineHeight = 78.sp), c.fg)

        val saved = model.game?.takeIf { !it.complete }
        if (saved != null) {
            Frame(head = stringResource(R.string.saved_game), headAccent = saved.difficulty.text()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Lcd { SevenSeg(clock(saved.elapsed), 30.dp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Txt(stringResource(R.string.progress).uppercase(), Type.kicker, c.fgDim)
                        Spacer(Modifier.height(6.dp))
                        val filled = (0 until 81).count { saved.values[it] != 0 && !saved.given(it) }
                        val open = saved.givens.count { it == 0 }
                        Meter(filled, open, segments = 9)
                    }
                }
                Spacer(Modifier.height(14.dp))
                TextKey(stringResource(R.string.continue_game), { model.resume() }, Modifier.fillMaxWidth(), style = KeyStyle.ACCENT, height = 52.dp)
            }
        }

        SectionTitle("01", stringResource(R.string.quick_play))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Difficulty.entries.forEach { d -> DifficultyKey(model, d) }
        }

        SectionTitle("02", stringResource(R.string.more))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextKey(stringResource(R.string.learn), { model.go(Screen.LEARN) }, Modifier.weight(1f), style = KeyStyle.KEY)
            val fresh = model.newAchievements
            TextKey(if (fresh > 0) stringResource(R.string.extras_count, fresh) else stringResource(R.string.extras), { model.go(Screen.EXTRAS) }, Modifier.weight(1f), style = KeyStyle.KEY, led = if (fresh > 0) true else null)
            TextKey(stringResource(R.string.settings), { model.go(Screen.SETTINGS) }, Modifier.weight(1f), style = KeyStyle.KEY)
        }

        Spacer(Modifier.height(8.dp))
        Txt("// " + stringResource(R.string.tagline), Type.small, c.lcd)
    }
    model.pending?.let { d -> ResumePrompt(model, d) }
    }
}

@Composable
private fun ResumePrompt(model: AppModel, d: Difficulty) {
    val c = LocalColors.current
    val saved = model.game ?: return
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable(remember { MutableInteractionSource() }, null) { model.pending = null }
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Frame(Modifier.fillMaxWidth().clickable(remember { MutableInteractionSource() }, null) {}, head = stringResource(R.string.saved_game), headAccent = saved.difficulty.text()) {
            Txt(stringResource(R.string.resume_title).uppercase(), Type.heading, c.fg)
            Spacer(Modifier.height(8.dp))
            Txt(stringResource(R.string.resume_body, saved.difficulty.text(), clock(saved.elapsed)), Type.body, c.fgDim)
            Spacer(Modifier.height(16.dp))
            TextKey(stringResource(R.string.resume_continue, saved.difficulty.text()), {
                model.pending = null
                model.resume()
            }, Modifier.fillMaxWidth(), style = KeyStyle.ACCENT, height = 52.dp)
            Spacer(Modifier.height(10.dp))
            TextKey(stringResource(R.string.resume_new, d.text()), {
                model.pending = null
                model.newGame(d)
            }, Modifier.fillMaxWidth(), height = 52.dp)
        }
    }
}

@Composable
private fun DifficultyKey(model: AppModel, d: Difficulty) {
    val c = LocalColors.current
    val busy = model.generating
    val blink by rememberInfiniteTransition(label = "gen").animateFloat(1f, 0.2f, infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "blink")
    val best = model.stats.best(d)
    Key(
        onClick = { model.pick(d) },
        modifier = Modifier.fillMaxWidth(),
        style = KeyStyle.PAD,
        enabled = busy == null || busy == d,
        height = 64.dp,
    ) { ink ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(4) { Led(it <= d.ordinal, color = if (it <= d.ordinal) c.accentDeep else ink) }
            }
            Spacer(Modifier.width(14.dp))
            Txt(d.text().uppercase(), Type.key.copy(fontSize = 16.sp), ink)
            Spacer(Modifier.weight(1f))
            Box(Modifier.alpha(if (busy == d) blink else 1f)) {
                Txt(
                    when {
                        busy == d -> stringResource(R.string.building)
                        best > 0 -> stringResource(R.string.best_time, clock(best))
                        else -> stringResource(R.string.solved_count, model.stats.solved[d.ordinal])
                    },
                    Type.small,
                    ink.copy(alpha = 0.65f),
                )
            }
        }
    }
}

