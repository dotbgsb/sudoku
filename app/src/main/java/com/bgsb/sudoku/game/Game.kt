package com.bgsb.sudoku.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bgsb.sudoku.audio.Sfx
import com.bgsb.sudoku.data.SavedGame
import com.bgsb.sudoku.engine.Difficulty
import com.bgsb.sudoku.engine.Logic
import com.bgsb.sudoku.engine.Puzzle
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.engine.Technique

data class Hint(val cell: Int, val unit: Int?, val message: String, val fix: Int)

private data class Snap(val values: List<Int>, val notes: List<Int>)

class Game(saved: SavedGame) {
    val difficulty: Difficulty = saved.difficulty
    val givens: IntArray = saved.givens.toIntArray()
    val solution: IntArray = saved.solution.toIntArray()
    val values = mutableStateListOf<Int>().apply { addAll(saved.values) }
    val notes = mutableStateListOf<Int>().apply { addAll(saved.notes) }
    var selected by mutableIntStateOf(-1)
    var notesMode by mutableStateOf(false)
    var mistakes by mutableIntStateOf(saved.mistakes)
    var hints by mutableIntStateOf(saved.hints)
    var elapsed by mutableLongStateOf(saved.elapsed)
    var usedNotes by mutableStateOf(saved.usedNotes)
    var hint by mutableStateOf<Hint?>(null)
    private val history = ArrayDeque<Snap>()
    var canUndo by mutableStateOf(false)
        private set

    val complete: Boolean get() = (0 until 81).all { values[it] == solution[it] }

    fun given(i: Int) = givens[i] != 0

    fun wrong(i: Int) = values[i] != 0 && values[i] != solution[i]

    fun remaining(d: Int) = 9 - (0 until 81).count { values[it] == d && values[it] == solution[it] }

    private fun push() {
        history.addLast(Snap(values.toList(), notes.toList()))
        if (history.size > 300) history.removeFirst()
        canUndo = true
    }

    fun select(i: Int) {
        selected = i
        if (hint != null && hint!!.cell != i) hint = null
    }

    fun input(d: Int, autoRemoveNotes: Boolean): Sfx? {
        val i = selected
        if (i < 0 || given(i) || values[i] == solution[i] && values[i] != 0) return null
        hint = null
        if (notesMode) {
            if (values[i] != 0) return null
            push()
            notes[i] = notes[i] xor Sudoku.bit(d)
            usedNotes = true
            return Sfx.NOTE
        }
        if (values[i] == d) return null
        push()
        values[i] = d
        notes[i] = 0
        if (d != solution[i]) {
            mistakes++
            return Sfx.ERROR
        }
        if (autoRemoveNotes) {
            val b = Sudoku.bit(d).inv()
            for (p in Sudoku.peers[i]) notes[p] = notes[p] and b
        }
        return if (complete) Sfx.WIN else Sfx.PLACE
    }

    fun erase(): Sfx? {
        val i = selected
        if (i < 0 || given(i)) return null
        if (values[i] == 0 && notes[i] == 0) return null
        if (values[i] != 0 && values[i] == solution[i]) return null
        push()
        values[i] = 0
        notes[i] = 0
        hint = null
        return Sfx.ERASE
    }

    fun undo(): Sfx? {
        val snap = history.removeLastOrNull() ?: return null
        for (i in 0 until 81) {
            values[i] = snap.values[i]
            notes[i] = snap.notes[i]
        }
        canUndo = history.isNotEmpty()
        hint = null
        return Sfx.ERASE
    }

    fun hint(): Sfx? {
        val current = hint
        if (current != null) {
            push()
            values[current.cell] = current.fix
            notes[current.cell] = 0
            val b = Sudoku.bit(current.fix).inv()
            for (p in Sudoku.peers[current.cell]) notes[p] = notes[p] and b
            selected = current.cell
            hint = null
            return if (complete) Sfx.WIN else Sfx.PLACE
        }
        hints++
        val wrongCell = (0 until 81).firstOrNull { wrong(it) }
        if (wrongCell != null) {
            selected = wrongCell
            hint = Hint(wrongCell, null, "this ${values[wrongCell]} is wrong. press hint again to fix it.", solution[wrongCell])
            return Sfx.NOTE
        }
        val grid = IntArray(81) { values[it] }
        val step = Logic.hint(grid)
        if (step != null) {
            selected = step.cell
            val where = unitName(step.unit)
            val message = when (step.technique) {
                Technique.NAKED_SINGLE -> "naked single. only ${step.digit} fits here: every other number is already in its row, column or box."
                else -> "hidden single. ${step.digit} has only one place left in this $where."
            }
            hint = Hint(step.cell, if (step.technique == Technique.HIDDEN_SINGLE) step.unit else null, "$message press hint again to place it.", step.digit)
            return Sfx.NOTE
        }
        val target = selected.takeIf { it >= 0 && values[it] == 0 } ?: (0 until 81).first { values[it] == 0 }
        selected = target
        hint = Hint(target, null, "no simple step here. this cell is ${solution[target]}. press hint again to place it.", solution[target])
        return Sfx.NOTE
    }

    fun save() = SavedGame(
        difficulty = difficulty,
        givens = givens.toList(),
        solution = solution.toList(),
        values = values.toList(),
        notes = notes.toList(),
        mistakes = mistakes,
        hints = hints,
        elapsed = elapsed,
        usedNotes = usedNotes,
    )

    companion object {
        fun fresh(p: Puzzle) = Game(
            SavedGame(
                difficulty = p.difficulty,
                givens = p.givens.toList(),
                solution = p.solution.toList(),
                values = p.givens.toList(),
                notes = List(81) { 0 },
            )
        )

        fun unitName(u: Int) = when {
            u < 9 -> "row"
            u < 18 -> "column"
            else -> "box"
        }
    }
}
