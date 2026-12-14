package com.bgsb.sudoku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bgsb.sudoku.AppModel
import com.bgsb.sudoku.R
import com.bgsb.sudoku.Screen
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.engine.Difficulty
import com.bgsb.sudoku.ui.components.Dashed
import com.bgsb.sudoku.ui.components.Frame
import com.bgsb.sudoku.ui.components.Key
import com.bgsb.sudoku.ui.components.KeyStyle
import com.bgsb.sudoku.ui.components.Led
import com.bgsb.sudoku.ui.components.Meter
import com.bgsb.sudoku.ui.components.Page
import com.bgsb.sudoku.ui.components.SectionTitle
import com.bgsb.sudoku.ui.components.Tag
import com.bgsb.sudoku.ui.components.TagStyle
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.components.clock
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

@Composable
fun ExtrasScreen(model: AppModel) {
    val c = LocalColors.current
    val unlocked = Rewards.unlocked(model.stats).size
    val fresh = model.newAchievements
    Page("02 // bonus", "extras", { model.back() }) {
        SectionTitle("01", "menu")
        MenuKey("achievements", "$unlocked of ${Rewards.achievements.size} unlocked", fresh > 0) { model.go(Screen.ACHIEVEMENTS) }
        MenuKey("message from the author", "why another sudoku?", null) { model.go(Screen.AUTHOR) }

        SectionTitle("02", "your stats")
        Frame(head = "record", headAccent = "${model.stats.total} solved") {
            Difficulty.entries.forEachIndexed { i, d ->
                if (i > 0) Dashed(Modifier.padding(vertical = 10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(d.label, Type.body.copy(fontWeight = FontWeight.Bold), c.accent, Modifier.width(110.dp))
                    Txt("${model.stats.solved[i]} solved", Type.small, c.fg, Modifier.weight(1f))
                    val best = model.stats.best[i]
                    Txt(if (best > 0) "best ${clock(best)}" else "best --:--", Type.small, c.fgDim)
                }
            }
        }
    }
}

@Composable
private fun MenuKey(title: String, sub: String, led: Boolean?, onClick: () -> Unit) {
    Key(onClick, Modifier.fillMaxWidth(), style = KeyStyle.PAD, height = 72.dp, led = led) { ink ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Txt(title.uppercase(), Type.key.copy(fontSize = 15.sp), ink)
                Txt(sub, Type.small, ink.copy(alpha = 0.6f))
            }
            Txt(">", Type.key.copy(fontSize = 18.sp), ink)
        }
    }
}

@Composable
fun AchievementsScreen(model: AppModel) {
    val c = LocalColors.current
    val stats = model.stats
    val seenBefore = remember { stats.seen }
    LaunchedEffect(Unit) { model.markSeen() }
    Page("02 // extras", "achievements", { model.back() }) {
        Txt("// play to unlock palettes, sound packs and note colors. nothing here is for sale.", Type.small, c.fgDim)
        Rewards.achievements.forEach { a ->
            val progress = a.progress(stats).coerceAtMost(a.goal)
            val done = progress >= a.goal
            val isNew = done && a.id !in seenBefore
            Frame(
                frameColor = if (done) c.accent else c.frame,
                shadowColor = if (done) c.accentDeep else c.shadow,
                padding = 14.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Led(done)
                    Spacer(Modifier.width(10.dp))
                    Txt(a.title.uppercase(), Type.key.copy(fontSize = 15.sp), if (done) c.fg else c.fgDim, Modifier.weight(1f))
                    if (isNew) Tag("new", TagStyle.LIME)
                }
                Spacer(Modifier.height(6.dp))
                Txt(a.about, Type.small, c.fgDim)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Meter(progress, a.goal, segments = 10)
                    Spacer(Modifier.width(10.dp))
                    Txt("$progress/${a.goal}", Type.small, c.fgDim, maxLines = 1)
                }
                Spacer(Modifier.height(10.dp))
                Tag("${a.kind.label}: ${Rewards.rewardName(a)}", if (done) TagStyle.ACCENT else TagStyle.OUTLINE)
            }
        }
    }
}

@Composable
fun AuthorScreen(model: AppModel) {
    val c = LocalColors.current
    Page("02 // extras", "the author", { model.back() }) {
        Frame(head = "message", headAccent = "from the author") {
            Txt(stringResource(R.string.author_title).uppercase(), Type.heading, c.fg)
            Spacer(Modifier.height(14.dp))
            Txt(stringResource(R.string.author_message), Type.body, c.fg)
            Spacer(Modifier.height(18.dp))
            Txt(stringResource(R.string.author_sign), Type.small, c.accent)
        }
        Txt("// .bgsb · bring good sh*t back", Type.small, c.fgDim)
    }
}
