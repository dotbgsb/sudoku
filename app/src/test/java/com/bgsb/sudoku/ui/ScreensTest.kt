package com.bgsb.sudoku.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bgsb.sudoku.MainActivity
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
class ScreensTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("build/screens/$name.png")
    }

    private fun open(text: String) {
        rule.onNodeWithText(text, ignoreCase = true).performClick()
        rule.waitForIdle()
    }

    private fun startGame(level: String) {
        open(level)
        rule.waitUntil(10_000) { rule.onAllNodesWithText("UNDO").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun home() = shot("01-home")

    @Test
    fun game() {
        startGame("MEDIUM")
        shot("02-game")
        open("HINT")
        shot("03-game-hint")
        open("NOTES")
        shot("04-game-notes")
    }

    @Test
    fun settings() {
        open("SETTINGS")
        shot("05-settings")
        open("DARK")
        shot("06-settings-dark")
        rule.activity.onBackPressedDispatcher.onBackPressed()
        shot("07-home-dark")
        startGame("HARD")
        shot("08-game-dark")
    }

    @Test
    fun extras() {
        open("EXTRAS")
        shot("09-extras")
        open("ACHIEVEMENTS")
        shot("10-achievements")
    }

    @Test
    fun author() {
        open("EXTRAS")
        open("MESSAGE FROM THE AUTHOR")
        shot("11-author")
    }

    @Test
    fun learn() {
        open("LEARN")
        shot("12-learn")
    }
}
