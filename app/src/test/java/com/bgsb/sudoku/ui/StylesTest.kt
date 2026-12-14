package com.bgsb.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.data.Settings
import com.bgsb.sudoku.data.ThemeMode
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.ui.components.Board
import com.bgsb.sudoku.ui.components.Cell
import com.bgsb.sudoku.ui.components.LocalBoardStyle
import com.bgsb.sudoku.ui.components.Mark
import com.bgsb.sudoku.ui.components.Timer
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.SudokuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w900dp-h900dp-xhdpi")
class StylesTest {
    @get:Rule val rule = createComposeRule()

    private fun cell(i: Int) = when (i % 9) {
        0 -> Cell(5)
        1 -> Cell(0, notes = Sudoku.bit(2) or Sudoku.bit(7) or Sudoku.bit(9))
        2 -> Cell(8, given = false)
        3 -> Cell(0, mark = Mark.FOCUS)
        4 -> Cell(3, mark = Mark.PEER)
        5 -> Cell(0)
        6 -> Cell(9, given = false, wrong = true)
        7 -> Cell(4, given = false, mark = Mark.SAME)
        else -> Cell(1)
    }

    private fun gallery(theme: ThemeMode, name: String) {
        rule.setContent {
            SudokuTheme(Settings(theme = theme)) {
                Column(Modifier.background(LocalColors.current.bg).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Rewards.boards.forEach { b ->
                            CompositionLocalProvider(LocalBoardStyle provides b) {
                                Board(6, 6, ::cell, Modifier.width(160.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Rewards.timers.forEach { t -> Timer(754, t, 0.6f) }
                    }
                }
            }
        }
        rule.onRoot().captureRoboImage("build/screens/styles-$name.png")
    }

    @Test fun light() = gallery(ThemeMode.PAPER, "light")
    @Test fun dark() = gallery(ThemeMode.SCREEN, "dark")
}
