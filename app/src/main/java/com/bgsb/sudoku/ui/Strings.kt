package com.bgsb.sudoku.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bgsb.sudoku.R
import com.bgsb.sudoku.data.Achievement
import com.bgsb.sudoku.data.RewardKind
import com.bgsb.sudoku.engine.Difficulty
import com.bgsb.sudoku.game.Hint
import com.bgsb.sudoku.game.HintKind

object Languages {
    val all = listOf(
        "en" to "English",
        "zh" to "中文",
        "hi" to "हिन्दी",
        "es" to "Español",
        "fr" to "Français",
        "ar" to "العربية",
        "bn" to "বাংলা",
        "pt" to "Português",
        "ru" to "Русский",
        "in" to "Bahasa Indonesia",
    )
}

@StringRes
private fun diffRes(d: Difficulty) = when (d) {
    Difficulty.EASY -> R.string.diff_easy
    Difficulty.MEDIUM -> R.string.diff_medium
    Difficulty.HARD -> R.string.diff_hard
    Difficulty.SPECIALIST -> R.string.diff_specialist
}

private val palettes = mapOf(
    "mustard" to R.string.palette_mustard,
    "flip" to R.string.palette_flip,
    "cobalt" to R.string.palette_cobalt,
    "signal" to R.string.palette_signal,
    "lcd" to R.string.palette_lcd,
    "lime" to R.string.palette_lime,
    "lavender" to R.string.palette_lavender,
    "ice" to R.string.palette_ice,
)

private val notes = mapOf(
    "dim" to R.string.note_dim,
    "accent" to R.string.note_accent,
    "blue" to R.string.note_blue,
    "green" to R.string.note_green,
    "red" to R.string.note_red,
    "acid" to R.string.note_acid,
)

private val sounds = mapOf(
    "click" to R.string.sound_click,
    "pads" to R.string.sound_pads,
    "chip" to R.string.sound_chip,
    "typewriter" to R.string.sound_typewriter,
    "glass" to R.string.sound_glass,
)

private val boards = mapOf(
    "classic" to R.string.board_classic,
    "tiles" to R.string.board_tiles,
    "minimal" to R.string.board_minimal,
    "blueprint" to R.string.board_blueprint,
    "screen" to R.string.board_screen,
)

private val timers = mapOf(
    "seg" to R.string.timer_seg,
    "mono" to R.string.timer_mono,
    "flipclock" to R.string.timer_flip,
    "nixie" to R.string.timer_nixie,
    "bar" to R.string.timer_bar,
)

private val achievements = mapOf(
    "grinder" to (R.string.ach_grinder to R.string.ach_grinder_about),
    "minimalist" to (R.string.ach_minimalist to R.string.ach_minimalist_about),
    "dedicated" to (R.string.ach_dedicated to R.string.ach_dedicated_about),
    "master" to (R.string.ach_master to R.string.ach_master_about),
    "clockwork" to (R.string.ach_clockwork to R.string.ach_clockwork_about),
    "streak" to (R.string.ach_streak to R.string.ach_streak_about),
    "nightowl" to (R.string.ach_nightowl to R.string.ach_nightowl_about),
    "zen" to (R.string.ach_zen to R.string.ach_zen_about),
    "first" to (R.string.ach_first to R.string.ach_first_about),
    "warmup" to (R.string.ach_warmup to R.string.ach_warmup_about),
    "regular" to (R.string.ach_regular to R.string.ach_regular_about),
    "hardboiled" to (R.string.ach_hardboiled to R.string.ach_hardboiled_about),
    "specialist" to (R.string.ach_specialist to R.string.ach_specialist_about),
    "veteran" to (R.string.ach_veteran to R.string.ach_veteran_about),
    "flawless" to (R.string.ach_flawless to R.string.ach_flawless_about),
    "nohelp" to (R.string.ach_nohelp to R.string.ach_nohelp_about),
    "pure" to (R.string.ach_pure to R.string.ach_pure_about),
    "speedrun" to (R.string.ach_speedrun to R.string.ach_speedrun_about),
    "fasthands" to (R.string.ach_fasthands to R.string.ach_fasthands_about),
    "notetaker" to (R.string.ach_notetaker to R.string.ach_notetaker_about),
    "student" to (R.string.ach_student to R.string.ach_student_about),
    "habit" to (R.string.ach_habit to R.string.ach_habit_about),
    "marathon" to (R.string.ach_marathon to R.string.ach_marathon_about),
    "century" to (R.string.ach_century to R.string.ach_century_about),
)

@Composable
fun Difficulty.text() = stringResource(diffRes(this))

@Composable
fun paletteName(id: String) = stringResource(palettes.getValue(id))

@Composable
fun noteName(id: String) = stringResource(notes.getValue(id))

@Composable
fun soundName(id: String) = stringResource(sounds.getValue(id))

@Composable
fun boardName(id: String) = stringResource(boards.getValue(id))

@Composable
fun timerName(id: String) = stringResource(timers.getValue(id))

@Composable
fun RewardKind.text() = stringResource(
    when (this) {
        RewardKind.PALETTE -> R.string.kind_palette
        RewardKind.NOTES -> R.string.kind_notes
        RewardKind.SOUND -> R.string.kind_sound
        RewardKind.BOARD -> R.string.kind_board
        RewardKind.TIMER -> R.string.kind_timer
    }
)

@Composable
fun Achievement.name() = stringResource(achievements.getValue(id).first)

@Composable
fun Achievement.about() = stringResource(achievements.getValue(id).second)

@Composable
fun Achievement.rewardText() = when (kind) {
    RewardKind.PALETTE -> paletteName(reward)
    RewardKind.NOTES -> noteName(reward)
    RewardKind.SOUND -> soundName(reward)
    RewardKind.BOARD -> boardName(reward)
    RewardKind.TIMER -> timerName(reward)
}

@Composable
fun Hint.text() = stringResource(
    when (kind) {
        HintKind.WRONG -> R.string.hint_wrong
        HintKind.NAKED -> R.string.hint_naked
        HintKind.HIDDEN_ROW -> R.string.hint_hidden_row
        HintKind.HIDDEN_COL -> R.string.hint_hidden_col
        HintKind.HIDDEN_BOX -> R.string.hint_hidden_box
        HintKind.REVEAL -> R.string.hint_reveal
    },
    digit,
)
