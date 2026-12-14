package com.bgsb.sudoku.data

import com.bgsb.sudoku.engine.Difficulty

enum class RewardKind(val label: String) { PALETTE("palette"), NOTES("note color"), SOUND("sound pack") }

data class Palette(val id: String, val name: String, val accent: Long, val deep: Long)

data class NoteColor(val id: String, val name: String, val color: Long?)

data class SoundPack(val id: String, val name: String, val about: String)

data class Achievement(
    val id: String,
    val title: String,
    val about: String,
    val kind: RewardKind,
    val reward: String,
    val goal: Int,
    val progress: (Stats) -> Int,
)

object Rewards {
    val palettes = listOf(
        Palette("mustard", "mustard", 0xFFE1AD01, 0xFFB88C00),
        Palette("flip", "flip orange", 0xFFFF5B14, 0xFFC94310),
        Palette("cobalt", "cobalt", 0xFF4F86F0, 0xFF2F6BD8),
        Palette("signal", "signal red", 0xFFFF3B1F, 0xFFC92A12),
        Palette("lcd", "lcd green", 0xFF39D98A, 0xFF1F9C5E),
        Palette("lime", "lime", 0xFFD4FF3A, 0xFF7E9A12),
        Palette("lavender", "lavender", 0xFFB59CFF, 0xFF7A5CE0),
        Palette("ice", "ice", 0xFF7FE3F0, 0xFF2A9FB0),
    )

    val noteColors = listOf(
        NoteColor("dim", "dim", null),
        NoteColor("accent", "accent", 0L),
        NoteColor("blue", "blue", 0xFF4F86F0),
        NoteColor("green", "green", 0xFF2FA35A),
        NoteColor("red", "red", 0xFFFF3B1F),
        NoteColor("acid", "acid", 0xFFB5E61D),
    )

    val soundPacks = listOf(
        SoundPack("click", "click", "short clean ticks"),
        SoundPack("pads", "pads", "drum pads from the flip sampler"),
        SoundPack("chip", "chip", "8-bit square waves"),
        SoundPack("typewriter", "typewriter", "metal keys and a bell"),
        SoundPack("glass", "glass", "soft bells"),
    )

    val defaults = setOf("mustard", "dim", "click")

    val achievements = listOf(
        Achievement("first", "first steps", "solve 1 sudoku", RewardKind.NOTES, "accent", 1) { it.total },
        Achievement("warmup", "warming up", "solve 5 sudokus on easy or higher", RewardKind.PALETTE, "flip", 5) { it.solvedAtLeast(Difficulty.EASY) },
        Achievement("regular", "regular", "solve 10 sudokus on medium or higher", RewardKind.SOUND, "pads", 10) { it.solvedAtLeast(Difficulty.MEDIUM) },
        Achievement("hardboiled", "hard boiled", "solve 5 sudokus on hard or higher", RewardKind.PALETTE, "cobalt", 5) { it.solvedAtLeast(Difficulty.HARD) },
        Achievement("specialist", "specialist", "solve 1 sudoku on specialist", RewardKind.PALETTE, "signal", 1) { it.solvedAtLeast(Difficulty.SPECIALIST) },
        Achievement("veteran", "veteran", "solve 10 sudokus on specialist", RewardKind.PALETTE, "lime", 10) { it.solvedAtLeast(Difficulty.SPECIALIST) },
        Achievement("flawless", "flawless", "solve a sudoku with 0 mistakes", RewardKind.NOTES, "green", 1) { it.flawless },
        Achievement("nohelp", "no help needed", "solve medium or higher with 0 hints", RewardKind.NOTES, "blue", 1) { it.noHintMediumPlus },
        Achievement("pure", "pure", "solve specialist with 0 mistakes and 0 hints", RewardKind.PALETTE, "lavender", 1) { it.pureSpecialist },
        Achievement("speedrun", "speedrun", "solve easy in under 5 minutes", RewardKind.SOUND, "chip", 1) { if (it.best(Difficulty.EASY) in 1..299) 1 else 0 },
        Achievement("fasthands", "fast hands", "solve hard in under 15 minutes", RewardKind.NOTES, "red", 1) { if (it.best(Difficulty.HARD) in 1..899) 1 else 0 },
        Achievement("notetaker", "note taker", "use notes in 10 solved sudokus", RewardKind.NOTES, "acid", 10) { it.notesGames },
        Achievement("student", "student", "finish the tutorial", RewardKind.SOUND, "typewriter", 1) { if (it.tutorialDone) 1 else 0 },
        Achievement("habit", "habit", "solve sudokus on 7 different days", RewardKind.PALETTE, "ice", 7) { it.days.size },
        Achievement("marathon", "marathon", "solve 50 sudokus", RewardKind.PALETTE, "lcd", 50) { it.total },
        Achievement("century", "century", "solve 100 sudokus", RewardKind.SOUND, "glass", 100) { it.total },
    )

    fun unlocked(stats: Stats): List<Achievement> = achievements.filter { it.progress(stats) >= it.goal }

    fun owned(stats: Stats): Set<String> = defaults + unlocked(stats).map { it.reward }

    fun rewardName(a: Achievement): String = when (a.kind) {
        RewardKind.PALETTE -> palettes.first { it.id == a.reward }.name
        RewardKind.NOTES -> noteColors.first { it.id == a.reward }.name
        RewardKind.SOUND -> soundPacks.first { it.id == a.reward }.name
    }
}
