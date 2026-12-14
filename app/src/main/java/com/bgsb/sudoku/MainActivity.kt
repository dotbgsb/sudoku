package com.bgsb.sudoku

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import com.bgsb.sudoku.data.Storage
import java.util.Locale
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import com.bgsb.sudoku.ui.components.LocalFeedback
import com.bgsb.sudoku.ui.screens.AchievementsScreen
import com.bgsb.sudoku.ui.screens.AuthorScreen
import com.bgsb.sudoku.ui.screens.ExtrasScreen
import com.bgsb.sudoku.ui.screens.GameScreen
import com.bgsb.sudoku.ui.screens.HomeScreen
import com.bgsb.sudoku.ui.screens.LearnScreen
import com.bgsb.sudoku.ui.screens.SettingsScreen
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.SudokuTheme

class MainActivity : ComponentActivity() {
    private val model: AppModel by viewModels()

    override fun attachBaseContext(base: Context) {
        val tag = Storage(base).settings().language
        if (tag.isEmpty()) return super.attachBaseContext(base)
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        super.attachBaseContext(base.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            SudokuTheme(model.settings) {
                val view = LocalView.current
                val feedback: (com.bgsb.sudoku.audio.Sfx) -> Unit = { sfx ->
                    model.feedback(sfx)
                    if (model.settings.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
                LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { model.saveGame() }
                BackHandler(enabled = model.screen != Screen.HOME) { model.back() }
                CompositionLocalProvider(LocalFeedback provides feedback) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(LocalColors.current.bg)
                            .safeDrawingPadding()
                    ) {
                        AnimatedContent(
                            targetState = model.screen,
                            transitionSpec = {
                                (slideInHorizontally(tween(260)) { it / 6 } + fadeIn(tween(200))) togetherWith fadeOut(tween(120))
                            },
                            label = "screen",
                        ) { screen ->
                            when (screen) {
                                Screen.HOME -> HomeScreen(model)
                                Screen.GAME -> GameScreen(model)
                                Screen.SETTINGS -> SettingsScreen(model)
                                Screen.EXTRAS -> ExtrasScreen(model)
                                Screen.ACHIEVEMENTS -> AchievementsScreen(model)
                                Screen.AUTHOR -> AuthorScreen(model)
                                Screen.LEARN -> LearnScreen(model)
                            }
                        }
                    }
                }
            }
        }
    }
}
