package com.bgsb.sudoku.data

import com.bgsb.sudoku.engine.Difficulty
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode { SYSTEM, SCREEN, PAPER }

@Serializable
data class Settings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val palette: String = "mustard",
    val noteColor: String = "dim",
    val soundPack: String = "click",
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val showTimer: Boolean = true,
    val highlightMistakes: Boolean = true,
    val highlightSame: Boolean = true,
    val highlightPeers: Boolean = true,
    val autoRemoveNotes: Boolean = true,
    val language: String = "",
    val boardStyle: String = "classic",
    val timerStyle: String = "seg",
)

@Serializable
data class Stats(
    val solved: List<Int> = List(4) { 0 },
    val best: List<Long> = List(4) { 0L },
    val flawless: Int = 0,
    val noHintMediumPlus: Int = 0,
    val pureSpecialist: Int = 0,
    val notesGames: Int = 0,
    val days: Set<String> = emptySet(),
    val tutorialDone: Boolean = false,
    val seen: Set<String> = emptySet(),
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val night: Int = 0,
    val noNotesHardPlus: Int = 0,
    val zen: Int = 0,
) {
    val total get() = solved.sum()

    fun solvedAtLeast(d: Difficulty) = solved.drop(d.ordinal).sum()

    fun best(d: Difficulty) = best[d.ordinal]
}

@Serializable
data class SavedGame(
    val difficulty: Difficulty,
    val givens: List<Int>,
    val solution: List<Int>,
    val values: List<Int>,
    val notes: List<Int>,
    val mistakes: Int = 0,
    val hints: Int = 0,
    val elapsed: Long = 0,
    val usedNotes: Boolean = false,
)
