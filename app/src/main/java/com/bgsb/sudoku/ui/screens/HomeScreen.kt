package com.bgsb.sudoku.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import com.bgsb.sudoku.ui.components.Tag
import com.bgsb.sudoku.ui.components.TagStyle
import com.bgsb.sudoku.ui.components.TextKey
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.components.clock
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

@Composable
fun HomeScreen(model: AppModel) {
    val c = LocalColors.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt(".bgsb", Type.body.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), c.lcd)
            Spacer(Modifier.weight(1f))
            TextKey("settings", { model.go(Screen.SETTINGS) }, style = KeyStyle.GHOST, height = 38.dp)
        }
        Column {
            Txt("SUDOKU.", Type.display.copy(fontSize = 84.sp, lineHeight = 78.sp), c.fg)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag("free", TagStyle.LIME)
                Txt("// no ads. no account. nothing.", Type.small, c.fgDim)
            }
        }

        val saved = model.game?.takeIf { !it.complete }
        if (saved != null) {
            Frame(head = "saved game", headAccent = saved.difficulty.label) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Lcd { SevenSeg(clock(saved.elapsed), 30.dp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Txt("PROGRESS", Type.kicker, c.fgDim)
                        Spacer(Modifier.height(6.dp))
                        val filled = (0 until 81).count { saved.values[it] != 0 && !saved.given(it) }
                        val open = saved.givens.count { it == 0 }
                        Meter(filled, open, segments = 9)
                    }
                }
                Spacer(Modifier.height(14.dp))
                TextKey("continue", { model.resume() }, Modifier.fillMaxWidth(), style = KeyStyle.ACCENT, height = 52.dp)
            }
        }

        SectionTitle("01", "quick play")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Difficulty.entries.forEach { d -> DifficultyKey(model, d) }
        }

        SectionTitle("02", "more")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextKey("learn", { model.go(Screen.LEARN) }, Modifier.weight(1f), style = KeyStyle.KEY)
            val fresh = model.newAchievements
            TextKey(if (fresh > 0) "extras ($fresh)" else "extras", { model.go(Screen.EXTRAS) }, Modifier.weight(1f), style = KeyStyle.KEY, led = if (fresh > 0) true else null)
        }

        Spacer(Modifier.height(8.dp))
        Txt("// v0.1 · bring good sh*t back", Type.small, c.fgDim)
    }
}

@Composable
private fun DifficultyKey(model: AppModel, d: Difficulty) {
    val c = LocalColors.current
    val busy = model.generating
    val blink by rememberInfiniteTransition(label = "gen").animateFloat(1f, 0.2f, infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "blink")
    val best = model.stats.best(d)
    Key(
        onClick = { model.newGame(d) },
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
            Txt(d.label.uppercase(), Type.key.copy(fontSize = 16.sp), ink)
            Spacer(Modifier.weight(1f))
            Box(Modifier.alpha(if (busy == d) blink else 1f)) {
                Txt(
                    when {
                        busy == d -> "building..."
                        best > 0 -> "best ${clock(best)}"
                        else -> "${model.stats.solved[d.ordinal]} solved"
                    },
                    Type.small,
                    ink.copy(alpha = 0.65f),
                )
            }
        }
    }
}

