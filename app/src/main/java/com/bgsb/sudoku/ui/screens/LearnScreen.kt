package com.bgsb.sudoku.ui.screens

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

private class Lesson(val tag: String, val title: String, val text: List<String>, val diagram: Diagram? = null)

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
        "01", "the rules",
        listOf(
            "Fill the grid so every row, every column and every 3x3 box has the numbers 1 to 9.",
            "A number can appear only once in its row, once in its column and once in its box.",
            "Every puzzle in this app has exactly one solution. You never need to guess.",
        ),
        rules,
    ),
    Lesson(
        "02", "the controls",
        listOf(
            "Tap a cell, then tap a number. The small digit under each number shows how many are left.",
            "NOTES switches to pencil marks: small candidate numbers you can keep in a cell.",
            "ERASE clears a cell. UNDO steps back. Nothing is limited.",
            "HINT explains the next logical step and highlights where to look. Press it again to place the number.",
        ),
    ),
    Lesson(
        "03", "naked single",
        listOf(
            "Look at one empty cell and list what its row, column and box already have.",
            "Here the row has 1, 2, 3, the column has 4, 5, 6 and the box has 7, 8. Only 9 is left, so the cell is 9.",
        ),
        nakedSingle,
    ),
    Lesson(
        "04", "hidden single",
        listOf(
            "Pick one number and one box, then ask: where can this number go?",
            "The 5s in rows 2 and 3 and in columns 2 and 3 block every other cell in the top left box. The 5 must go in the corner.",
            "This is the most useful technique in the game. Scan each number from 1 to 9 across all boxes.",
        ),
        hiddenSingle,
    ),
    Lesson(
        "05", "naked pair",
        listOf(
            "Two cells in a row have only the same two candidates: 2 and 7.",
            "One of them is 2 and the other is 7, so no other cell in that row can be 2 or 7. Cross them out.",
            "The same idea works with three cells and three numbers (a naked triple).",
        ),
        nakedPair,
    ),
    Lesson(
        "06", "pointing pair",
        listOf(
            "In the left box, 4 can only go in the top row.",
            "So the 4 of that row must be inside this box. Remove 4 from the rest of the row.",
            "It also works the other way: if a row allows a number only inside one box, remove it from the rest of that box.",
        ),
        pointing,
    ),
    Lesson(
        "07", "x-wing",
        listOf(
            "Find a number that has exactly two possible cells in one row, and the same two columns in another row.",
            "Those four cells form a rectangle. The number takes two opposite corners, so you can remove it from the rest of both columns.",
            "You need this on specialist puzzles. Use notes to see it.",
        ),
    ),
    Lesson(
        "08", "tips",
        listOf(
            "Start with the numbers that already appear the most. They have the fewest places left.",
            "Scan for hidden singles before you write notes. Notes on an empty board slow you down.",
            "When you write notes, write all of them for a cell. Half notes cause mistakes.",
            "Stuck? Look for a box, row or column with only two or three empty cells.",
            "Never guess. If two options both look right, there is a step you have not seen yet.",
            "Take a break. A fresh look finds the step you missed.",
        ),
    ),
)

@Composable
fun LearnScreen(model: AppModel) {
    val c = LocalColors.current
    Page("03 // tutorial", "learn", { model.back() }) {
        Txt("// how to play, and how to get better. no pressure.", Type.small, c.fgDim)
        lessons.forEach { lesson ->
            SectionTitle(lesson.tag, lesson.title)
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
                    lesson.text.forEach { line ->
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
                Tag("done", TagStyle.LIME)
                Spacer(Modifier.width(8.dp))
                Txt("tutorial finished", Type.small, c.fgDim)
            }
        } else {
            TextKey("i finished the tutorial", { model.tutorialDone() }, Modifier.fillMaxWidth(), style = KeyStyle.ACCENT, height = 52.dp)
        }
        model.unlockedNotice.forEach { a ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag("unlocked", TagStyle.ACCENT)
                Spacer(Modifier.width(8.dp))
                Txt("${a.kind.label}: ${Rewards.rewardName(a)}", Type.small, c.fg)
            }
        }
    }
}
