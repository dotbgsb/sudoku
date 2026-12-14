package com.bgsb.sudoku

import java.time.LocalTime
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bgsb.sudoku.audio.Sfx
import com.bgsb.sudoku.audio.Sounds
import com.bgsb.sudoku.data.Achievement
import com.bgsb.sudoku.data.Rewards
import com.bgsb.sudoku.data.Settings
import com.bgsb.sudoku.data.Stats
import com.bgsb.sudoku.data.Storage
import com.bgsb.sudoku.engine.Difficulty
import com.bgsb.sudoku.engine.Generator
import com.bgsb.sudoku.game.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class Screen { HOME, GAME, SETTINGS, EXTRAS, ACHIEVEMENTS, AUTHOR, LEARN }

data class Win(val time: Long, val best: Boolean, val mistakes: Int, val hints: Int, val unlocked: List<Achievement>)

class AppModel(app: Application) : AndroidViewModel(app) {
    private val storage = Storage(app)
    val sounds = Sounds(app)

    var settings by mutableStateOf(storage.settings())
        private set
    var stats by mutableStateOf(storage.stats())
        private set
    var game by mutableStateOf<Game?>(storage.game()?.let { Game(it) })
        private set
    var generating by mutableStateOf<Difficulty?>(null)
        private set
    var win by mutableStateOf<Win?>(null)
    var pending by mutableStateOf<Difficulty?>(null)
    var unlockedNotice by mutableStateOf<List<Achievement>>(emptyList())

    private val audible = setOf(Sfx.START, Sfx.WIN, Sfx.ERROR, Sfx.UNLOCK)

    private val stack = mutableStateListOf(Screen.HOME)
    val screen: Screen get() = stack.last()

    init {
        viewModelScope.launch(Dispatchers.IO) { sounds.preload(settings.soundPack) }
    }

    fun go(s: Screen) {
        stack.add(s)
    }

    fun back(): Boolean {
        if (stack.size <= 1) return false
        if (screen == Screen.GAME) saveGame()
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun home() {
        saveGame()
        stack.clear()
        stack.add(Screen.HOME)
    }

    fun feedback(sfx: Sfx) {
        if (settings.sound && sfx in audible) sounds.play(settings.soundPack, sfx)
    }

    fun update(s: Settings) {
        val packChanged = s.soundPack != settings.soundPack
        settings = s
        storage.save(s)
        if (packChanged) viewModelScope.launch(Dispatchers.IO) { sounds.preload(s.soundPack) }
    }

    fun newGame(d: Difficulty) {
        if (generating != null) return
        generating = d
        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) { Generator.generate(d) }
            game = Game.fresh(puzzle)
            saveGame()
            generating = null
            win = null
            go(Screen.GAME)
            feedback(Sfx.START)
        }
    }

    fun pick(d: Difficulty) {
        if (game?.complete == false) pending = d else newGame(d)
    }

    fun resume() {
        if (game != null) go(Screen.GAME)
    }

    fun saveGame() {
        val g = game ?: return
        if (g.complete) storage.save(null) else storage.save(g.save())
    }

    fun finish() {
        val g = game ?: return
        if (win != null) return
        val before = Rewards.unlocked(stats).map { it.id }.toSet()
        val i = g.difficulty.ordinal
        val oldBest = stats.best[i]
        val isBest = oldBest == 0L || g.elapsed < oldBest
        val streak = if (g.mistakes == 0) stats.streak + 1 else 0
        val next = stats.copy(
            solved = stats.solved.toMutableList().also { it[i]++ },
            best = stats.best.toMutableList().also { if (isBest) it[i] = g.elapsed },
            flawless = stats.flawless + if (g.mistakes == 0) 1 else 0,
            noHintMediumPlus = stats.noHintMediumPlus + if (g.hints == 0 && g.difficulty >= Difficulty.MEDIUM) 1 else 0,
            pureSpecialist = stats.pureSpecialist + if (g.hints == 0 && g.mistakes == 0 && g.difficulty == Difficulty.SPECIALIST) 1 else 0,
            notesGames = stats.notesGames + if (g.usedNotes) 1 else 0,
            days = stats.days + LocalDate.now().toString(),
            streak = streak,
            bestStreak = maxOf(stats.bestStreak, streak),
            night = stats.night + if (LocalTime.now().hour < 5) 1 else 0,
            noNotesHardPlus = stats.noNotesHardPlus + if (!g.usedNotes && g.difficulty >= Difficulty.HARD) 1 else 0,
            zen = stats.zen + if (!settings.showTimer) 1 else 0,
        )
        stats = next
        storage.save(next)
        storage.save(null)
        val unlocked = Rewards.unlocked(next).filter { it.id !in before }
        win = Win(g.elapsed, isBest, g.mistakes, g.hints, unlocked)
    }

    fun closeGame() {
        win = null
        game = null
        home()
    }

    fun tutorialDone() {
        if (stats.tutorialDone) return
        val before = Rewards.unlocked(stats).map { it.id }.toSet()
        stats = stats.copy(tutorialDone = true)
        storage.save(stats)
        unlockedNotice = Rewards.unlocked(stats).filter { it.id !in before }
        if (unlockedNotice.isNotEmpty()) feedback(Sfx.UNLOCK)
    }

    fun markSeen() {
        val ids = Rewards.unlocked(stats).map { it.id }.toSet()
        if (ids != stats.seen) {
            stats = stats.copy(seen = ids)
            storage.save(stats)
        }
    }

    val newAchievements: Int get() = Rewards.unlocked(stats).count { it.id !in stats.seen }

    val owned: Set<String> get() = Rewards.owned(stats)
}
