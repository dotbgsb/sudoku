package com.bgsb.sudoku.ui

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bgsb.sudoku.MainActivity
import com.bgsb.sudoku.R
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
class LocalesTest {
    val rule = createAndroidComposeRule<MainActivity>()

    private val clean = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("bgsb.sudoku", Context.MODE_PRIVATE).edit().clear().commit()
                base.evaluate()
            }
        }
    }

    @get:Rule
    val chain: RuleChain = RuleChain.outerRule(clean).around(rule)

    private fun open(res: Int) {
        val node = rule.onNodeWithText(rule.activity.getString(res), ignoreCase = true)
        runCatching { node.performScrollTo() }
        node.performClick()
        rule.waitForIdle()
    }

    private fun tour(lang: String) {
        val dir = "build/screens/lang"
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("$dir/$lang-1-home.png")
        open(R.string.diff_medium)
        val resume = rule.activity.getString(R.string.resume_title)
        if (rule.onAllNodesWithText(resume, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()) {
            val label = rule.activity.getString(R.string.resume_new, rule.activity.getString(R.string.diff_medium))
            rule.onNodeWithText(label, ignoreCase = true).performClick()
        }
        rule.waitUntil(10_000) { rule.onAllNodesWithText(rule.activity.getString(R.string.undo), ignoreCase = true).fetchSemanticsNodes().isNotEmpty() }
        open(R.string.hint)
        rule.onRoot().captureRoboImage("$dir/$lang-2-game.png")
        rule.activity.onBackPressedDispatcher.onBackPressed()
        rule.waitForIdle()
        open(R.string.settings)
        rule.onRoot().captureRoboImage("$dir/$lang-3-settings.png")
        rule.activity.onBackPressedDispatcher.onBackPressed()
        open(R.string.extras)
        open(R.string.achievements)
        rule.onRoot().captureRoboImage("$dir/$lang-4-achievements.png")
    }

    @Test @Config(qualifiers = "+zh") fun zh() = tour("zh")
    @Test @Config(qualifiers = "+hi") fun hi() = tour("hi")
    @Test @Config(qualifiers = "+es") fun es() = tour("es")
    @Test @Config(qualifiers = "+fr") fun fr() = tour("fr")
    @Test @Config(qualifiers = "+ar") fun ar() = tour("ar")
    @Test @Config(qualifiers = "+bn") fun bn() = tour("bn")
    @Test @Config(qualifiers = "+pt") fun pt() = tour("pt")
    @Test @Config(qualifiers = "+ru") fun ru() = tour("ru")
    @Test @Config(qualifiers = "+in") fun id() = tour("in")
}
