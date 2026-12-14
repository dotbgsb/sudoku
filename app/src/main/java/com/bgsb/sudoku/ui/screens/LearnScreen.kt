package com.bgsb.sudoku.ui.screens

import com.bgsb.sudoku.ui.rewardText
import com.bgsb.sudoku.ui.text
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.bgsb.sudoku.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bgsb.sudoku.AppModel
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.ui.components.Board
import com.bgsb.sudoku.ui.components.Cell
import com.bgsb.sudoku.ui.components.Frame
import com.bgsb.sudoku.ui.components.KeyStyle
import com.bgsb.sudoku.ui.components.Mark
import com.bgsb.sudoku.ui.components.Page
import com.bgsb.sudoku.ui.components.SectionTitle
import com.bgsb.sudoku.ui.components.Tag
import com.bgsb.sudoku.ui.components.TagStyle
import com.bgsb.sudoku.ui.components.TextKey
import com.bgsb.sudoku.ui.components.Txt
import com.bgsb.sudoku.ui.components.hardShadow
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

private class Diagram(val rows: Int, val cols: Int, val thick: Int, val cells: (Int) -> Cell)

private class Lesson(val tag: String, val title: Int, val text: Int, val diagram: Diagram? = null)

private fun notes(vararg d: Int) = d.fold(0) { m, x -> m or Sudoku.bit(x) }

private val rules = Diagram(9, 9, 3) { i ->
    val r = i / 9
    val col = i % 9
    val mark = when {
        i == 40 -> Mark.TARGET
        r == 4 || col == 4 || (r in 3..5 && col in 3..5) -> Mark.UNIT
        else -> Mark.NONE
    }
    Cell(0, mark = mark)
}

private val nakedSingle = Diagram(9, 9, 3) { i ->
    val given = mapOf(36 to 1, 37 to 2, 43 to 3, 4 to 4, 13 to 5, 76 to 6, 30 to 7, 50 to 8)
    val v = given[i] ?: 0
    val mark = when {
        i == 40 -> Mark.TARGET
        v != 0 -> Mark.SAME
        else -> Mark.NONE
    }
    if (i == 40) Cell(0, notes = notes(9), given = false, mark = mark, glow = notes(9)) else Cell(v, mark = mark)
}

private val hiddenSingle = Diagram(9, 9, 3) { i ->
    val given = mapOf(14 to 5, 25 to 5, 55 to 5, 38 to 5, 9 to 3, 19 to 8, 11 to 6, 18 to 2)
    val v = given[i] ?: 0
    val mark = when {
        i == 0 -> Mark.TARGET
        v == 5 -> Mark.SAME
        i in Sudoku.units[18] -> Mark.UNIT
        else -> Mark.NONE
    }
    if (i == 0) Cell(0, notes = notes(5), given = false, mark = mark, glow = notes(5)) else Cell(v, mark = mark)
}

private val nakedPair = Diagram(1, 9, 3) { i ->
    when (i) {
        0 -> Cell(0, notes(2, 7), false, mark = Mark.FOCUS)
        1 -> Cell(0, notes(2, 7), false, mark = Mark.FOCUS)
        2 -> Cell(1)
        3 -> Cell(0, notes(2, 5, 8), false, strike = notes(2))
        4 -> Cell(3)
        5 -> Cell(0, notes(4, 7, 8), false, strike = notes(7))
        6 -> Cell(6)
        7 -> Cell(0, notes(2, 4, 5), false, strike = notes(2))
        else -> Cell(9)
    }
}

private val pointing = Diagram(3, 9, 3) { i ->
    val box = i % 9 < 3
    val m = if (box) Mark.UNIT else Mark.NONE
    when (i) {
        0 -> Cell(0, notes(4, 8), false, mark = Mark.FOCUS, glow = notes(4))
        1 -> Cell(0, notes(4, 6), false, mark = Mark.FOCUS, glow = notes(4))
        2 -> Cell(5, mark = m)
        3 -> Cell(3)
        4 -> Cell(0, notes(1, 4), false, strike = notes(4))
        5 -> Cell(7)
        6 -> Cell(2)
        7 -> Cell(0, notes(4, 9), false, strike = notes(4))
        8 -> Cell(0, notes(1, 6, 9), false)
        9 -> Cell(1, mark = m)
        10 -> Cell(2, mark = m)
        11 -> Cell(0, notes(6, 8), false, mark = m)
        18 -> Cell(7, mark = m)
        19 -> Cell(9, mark = m)
        20 -> Cell(3, mark = m)
        else -> Cell(0)
    }
}

private val lessons = listOf(
    Lesson(
        "01", R.string.lesson_rules, R.array.lesson_rules_text,
        rules,
    ),
    Lesson(
        "02", R.string.lesson_controls, R.array.lesson_controls_text,
    ),
    Lesson(
        "03", R.string.lesson_naked, R.array.lesson_naked_text,
        nakedSingle,
    ),
    Lesson(
        "04", R.string.lesson_hidden, R.array.lesson_hidden_text,
        hiddenSingle,
    ),
    Lesson(
        "05", R.string.lesson_pair, R.array.lesson_pair_text,
        nakedPair,
    ),
    Lesson(
        "06", R.string.lesson_pointing, R.array.lesson_pointing_text,
        pointing,
    ),
    Lesson(
        "07", R.string.lesson_xwing, R.array.lesson_xwing_text,
    ),
    Lesson(
        "08", R.string.lesson_tips, R.array.lesson_tips_text,
    ),
)

@Composable
fun LearnScreen(model: AppModel) {
    val c = LocalColors.current
    Page("03 // " + stringResource(R.string.kicker_tutorial), stringResource(R.string.learn), { model.back() }) {
        Txt("// " + stringResource(R.string.learn_intro), Type.small, c.fgDim)
        lessons.forEach { lesson ->
            SectionTitle(lesson.tag, stringResource(lesson.title))
            Frame {
                lesson.diagram?.let { d ->
                    Board(
                        d.rows, d.cols, d.cells,
                        Modifier
                            .fillMaxWidth()
                            .hardShadow(c.shadow, 4.dp),
                        thickEvery = d.thick,
                    )
                    Spacer(Modifier.height(14.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stringArrayResource(lesson.text).forEach { line ->
                        Row {
                            Txt(">", Type.body, c.accent, Modifier.width(18.dp))
                            Txt(line, Type.body, c.fg)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (model.stats.tutorialDone) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(stringResource(R.string.done), TagStyle.LIME)
                Spacer(Modifier.width(8.dp))
                Txt(stringResource(R.string.tutorial_finished), Type.small, c.fgDim)
            }
        } else {
            TextKey(stringResource(R.string.finished_tutorial), { model.tutorialDone() }, Modifier.fillMaxWidth(), style = KeyStyle.ACCENT, height = 52.dp)
        }
        model.unlockedNotice.forEach { a ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(stringResource(R.string.unlocked), TagStyle.ACCENT)
                Spacer(Modifier.width(8.dp))
                Txt("${a.kind.text()}: ${a.rewardText()}", Type.small, c.fg)
            }
        }
    }
}
