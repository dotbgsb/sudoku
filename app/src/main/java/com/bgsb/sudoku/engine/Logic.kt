package com.bgsb.sudoku.engine

import com.bgsb.sudoku.engine.Sudoku.bit
import com.bgsb.sudoku.engine.Sudoku.bits
import com.bgsb.sudoku.engine.Sudoku.units

enum class Technique(val level: Int) {
    NAKED_SINGLE(1),
    HIDDEN_SINGLE(2),
    LOCKED_CANDIDATES(3),
    NAKED_PAIR(3),
    HIDDEN_PAIR(4),
    NAKED_TRIPLE(4),
    X_WING(4),
}

data class Step(val technique: Technique, val cell: Int, val digit: Int, val unit: Int)

class Logic(puzzle: IntArray) {
    val grid = puzzle.copyOf()
    val cand = IntArray(81)

    init {
        for (i in 0 until 81) cand[i] = if (grid[i] == 0) Sudoku.candidates(grid, i) else 0
    }

    fun solved() = grid.none { it == 0 }

    fun place(i: Int, d: Int) {
        grid[i] = d
        cand[i] = 0
        val b = bit(d).inv()
        for (p in Sudoku.peers[i]) cand[p] = cand[p] and b
    }

    fun nakedSingle(): Step? {
        for (i in 0 until 81) {
            if (grid[i] == 0 && bits(cand[i]) == 1) {
                return Step(Technique.NAKED_SINGLE, i, Sudoku.lowest(cand[i]), Sudoku.cellUnits[i][0])
            }
        }
        return null
    }

    fun hiddenSingle(): Step? {
        for (u in units.indices) {
            for (d in 1..9) {
                val b = bit(d)
                var spot = -1
                var count = 0
                var present = false
                for (i in units[u]) {
                    if (grid[i] == d) present = true
                    if (cand[i] and b != 0) {
                        count++
                        spot = i
                    }
                }
                if (!present && count == 1) return Step(Technique.HIDDEN_SINGLE, spot, d, u)
            }
        }
        return null
    }

    fun lockedCandidates(): Boolean {
        var changed = false
        for (u in units.indices) {
            for (d in 1..9) {
                val b = bit(d)
                val spots = units[u].filter { cand[it] and b != 0 }
                if (spots.size < 2) continue
                for (other in Sudoku.cellUnits[spots[0]]) {
                    if (other == u) continue
                    if (spots.all { other in Sudoku.cellUnits[it] }) {
                        for (j in units[other]) {
                            if (j !in spots && cand[j] and b != 0) {
                                cand[j] = cand[j] and b.inv()
                                changed = true
                            }
                        }
                    }
                }
            }
        }
        return changed
    }

    fun nakedSubset(size: Int): Boolean {
        var changed = false
        for (u in units) {
            val open = u.filter { grid[it] == 0 && bits(cand[it]) in 2..size }
            fun combos(start: Int, picked: List<Int>, mask: Int) {
                if (picked.size == size) {
                    if (bits(mask) == size) {
                        for (j in u) {
                            if (grid[j] == 0 && j !in picked && cand[j] and mask != 0) {
                                cand[j] = cand[j] and mask.inv()
                                changed = true
                            }
                        }
                    }
                    return
                }
                for (k in start until open.size) {
                    val m = mask or cand[open[k]]
                    if (bits(m) <= size) combos(k + 1, picked + open[k], m)
                }
            }
            combos(0, emptyList(), 0)
        }
        return changed
    }

    fun hiddenPair(): Boolean {
        var changed = false
        for (u in units) {
            val where = Array(10) { d -> u.filter { cand[it] and bit(d) != 0 } }
            for (a in 1..9) for (b in a + 1..9) {
                if (where[a].size == 2 && where[a] == where[b]) {
                    val keep = bit(a) or bit(b)
                    for (i in where[a]) {
                        if (cand[i] and keep.inv() != 0) {
                            cand[i] = cand[i] and keep
                            changed = true
                        }
                    }
                }
            }
        }
        return changed
    }

    fun xWing(): Boolean {
        var changed = false
        for (byRow in listOf(true, false)) {
            for (d in 1..9) {
                val b = bit(d)
                val lines = (0 until 9).map { line ->
                    (0 until 9).filter { k ->
                        val i = if (byRow) line * 9 + k else k * 9 + line
                        cand[i] and b != 0
                    }
                }
                for (l1 in 0 until 9) for (l2 in l1 + 1 until 9) {
                    if (lines[l1].size == 2 && lines[l1] == lines[l2]) {
                        for (k in lines[l1]) {
                            for (other in 0 until 9) {
                                if (other == l1 || other == l2) continue
                                val i = if (byRow) other * 9 + k else k * 9 + other
                                if (cand[i] and b != 0) {
                                    cand[i] = cand[i] and b.inv()
                                    changed = true
                                }
                            }
                        }
                    }
                }
            }
        }
        return changed
    }

    fun grade(): Int {
        var level = 0
        while (!solved()) {
            if (cand.withIndex().any { (i, c) -> grid[i] == 0 && c == 0 }) return 9
            val step = nakedSingle() ?: hiddenSingle()
            if (step != null) {
                level = maxOf(level, step.technique.level)
                place(step.cell, step.digit)
                continue
            }
            level = when {
                lockedCandidates() || nakedSubset(2) -> maxOf(level, 3)
                hiddenPair() || nakedSubset(3) || xWing() -> maxOf(level, 4)
                else -> return 5
            }
        }
        return level
    }

    companion object {
        fun hint(grid: IntArray): Step? {
            val logic = Logic(grid)
            return logic.nakedSingle() ?: logic.hiddenSingle()
        }
    }
}
