package com.bgsb.sudoku.data

import com.bgsb.sudoku.engine.Difficulty

enum class RewardKind { PALETTE, NOTES, SOUND, BOARD, TIMER }

data class Palette(val id: String, val accent: Long, val deep: Long)

data class NoteColor(val id: String, val color: Long?)

data class SoundPack(val id: String)

data class Achievement(
    val id: String,
    val kind: RewardKind,
    val reward: String,
    val goal: Int,
    val progress: (Stats) -> Int,
)

object Rewards {
    val palettes = listOf(
        Palette("mustard", 0xFFE1AD01, 0xFFB88C00),
        Palette("flip", 0xFFFF5B14, 0xFFC94310),
        Palette("cobalt", 0xFF4F86F0, 0xFF2F6BD8),
        Palette("signal", 0xFFFF3B1F, 0xFFC92A12),
        Palette("lcd", 0xFF39D98A, 0xFF1F9C5E),
        Palette("lime", 0xFFD4FF3A, 0xFF7E9A12),
        Palette("lavender", 0xFFB59CFF, 0xFF7A5CE0),
        Palette("ice", 0xFF7FE3F0, 0xFF2A9FB0),
    )

    val noteColors = listOf(
        NoteColor("dim", null),
        NoteColor("accent", 0L),
        NoteColor("blue", 0xFF4F86F0),
        NoteColor("green", 0xFF2FA35A),
        NoteColor("red", 0xFFFF3B1F),
        NoteColor("acid", 0xFFB5E61D),
    )

    val soundPacks = listOf(
        SoundPack("click"),
        SoundPack("pads"),
        SoundPack("chip"),
        SoundPack("typewriter"),
        SoundPack("glass"),
    )

    val boards = listOf("classic", "tiles", "minimal", "blueprint", "screen")

    val timers = listOf("seg", "mono", "flipclock", "nixie", "bar")

    val defaults = setOf("mustard", "dim", "click", "classic", "seg")

    val achievements = listOf(
        Achievement("first", RewardKind.NOTES, "accent", 1) { it.total },
        Achievement("warmup", RewardKind.PALETTE, "flip", 5) { it.solvedAtLeast(Difficulty.EASY) },
        Achievement("regular", RewardKind.SOUND, "pads", 10) { it.solvedAtLeast(Difficulty.MEDIUM) },
        Achievement("hardboiled", RewardKind.PALETTE, "cobalt", 5) { it.solvedAtLeast(Difficulty.HARD) },
        Achievement("specialist", RewardKind.PALETTE, "signal", 1) { it.solvedAtLeast(Difficulty.SPECIALIST) },
        Achievement("veteran", RewardKind.PALETTE, "lime", 10) { it.solvedAtLeast(Difficulty.SPECIALIST) },
        Achievement("flawless", RewardKind.NOTES, "green", 1) { it.flawless },
        Achievement("nohelp", RewardKind.NOTES, "blue", 1) { it.noHintMediumPlus },
        Achievement("pure", RewardKind.PALETTE, "lavender", 1) { it.pureSpecialist },
        Achievement("speedrun", RewardKind.SOUND, "chip", 1) { if (it.best(Difficulty.EASY) in 1..299) 1 else 0 },
        Achievement("fasthands", RewardKind.NOTES, "red", 1) { if (it.best(Difficulty.HARD) in 1..899) 1 else 0 },
        Achievement("notetaker", RewardKind.NOTES, "acid", 10) { it.notesGames },
        Achievement("student", RewardKind.SOUND, "typewriter", 1) { if (it.tutorialDone) 1 else 0 },
        Achievement("habit", RewardKind.PALETTE, "ice", 7) { it.days.size },
        Achievement("marathon", RewardKind.PALETTE, "lcd", 50) { it.total },
        Achievement("grinder", RewardKind.BOARD, "tiles", 25) { it.solvedAtLeast(Difficulty.HARD) },
        Achievement("minimalist", RewardKind.BOARD, "minimal", 1) { it.noNotesHardPlus },
        Achievement("dedicated", RewardKind.BOARD, "blueprint", 30) { it.days.size },
        Achievement("master", RewardKind.BOARD, "screen", 25) { it.solvedAtLeast(Difficulty.SPECIALIST) },
        Achievement("clockwork", RewardKind.TIMER, "mono", 1) { if (it.best(Difficulty.MEDIUM) in 1..599) 1 else 0 },
        Achievement("streak", RewardKind.TIMER, "flipclock", 3) { it.bestStreak },
        Achievement("nightowl", RewardKind.TIMER, "nixie", 1) { it.night },
        Achievement("zen", RewardKind.TIMER, "bar", 5) { it.zen },
        Achievement("century", RewardKind.SOUND, "glass", 100) { it.total },
    )

    fun unlocked(stats: Stats): List<Achievement> = achievements.filter { it.progress(stats) >= it.goal }

    fun owned(stats: Stats): Set<String> = defaults + unlocked(stats).map { it.reward }
}
