package com.bgsb.sudoku.engine

import kotlin.random.Random

object Sudoku {
    const val ALL = 0x3FE

    val units: Array<IntArray> = Array(27) { u ->
        when {
            u < 9 -> IntArray(9) { u * 9 + it }
            u < 18 -> IntArray(9) { it * 9 + (u - 9) }
            else -> {
                val b = u - 18
                val r0 = (b / 3) * 3
                val c0 = (b % 3) * 3
                IntArray(9) { (r0 + it / 3) * 9 + c0 + it % 3 }
            }
        }
    }

    val cellUnits: Array<IntArray> = Array(81) { i ->
        intArrayOf(row(i), 9 + col(i), 18 + box(i))
    }

    val peers: Array<IntArray> = Array(81) { i ->
        val set = sortedSetOf<Int>()
        for (u in cellUnits[i]) for (j in units[u]) if (j != i) set.add(j)
        set.toIntArray()
    }

    fun row(i: Int) = i / 9
    fun col(i: Int) = i % 9
    fun box(i: Int) = (i / 27) * 3 + (i % 9) / 3

    fun bit(d: Int) = 1 shl d

    fun bits(mask: Int): Int = Integer.bitCount(mask)

    fun digits(mask: Int): List<Int> = (1..9).filter { mask and bit(it) != 0 }

    fun lowest(mask: Int): Int = Integer.numberOfTrailingZeros(mask)

    fun candidates(grid: IntArray, i: Int): Int {
        var used = 0
        for (p in peers[i]) used = used or bit(grid[p])
        return ALL and used.inv()
    }

    fun conflicts(grid: IntArray, i: Int): Boolean {
        val v = grid[i]
        if (v == 0) return false
        return peers[i].any { grid[it] == v }
    }

    fun countSolutions(puzzle: IntArray, limit: Int = 2): Int {
        val grid = puzzle.copyOf()
        val rows = IntArray(9)
        val cols = IntArray(9)
        val boxes = IntArray(9)
        for (i in 0 until 81) {
            val v = grid[i]
            if (v != 0) {
                val b = bit(v)
                if (rows[row(i)] and b != 0 || cols[col(i)] and b != 0 || boxes[box(i)] and b != 0) return 0
                rows[row(i)] = rows[row(i)] or b
                cols[col(i)] = cols[col(i)] or b
                boxes[box(i)] = boxes[box(i)] or b
            }
        }
        var count = 0
        fun search(): Boolean {
            var best = -1
            var bestMask = 0
            var bestBits = 10
            for (i in 0 until 81) {
                if (grid[i] != 0) continue
                val mask = ALL and (rows[row(i)] or cols[col(i)] or boxes[box(i)]).inv()
                val n = bits(mask)
                if (n < bestBits) {
                    best = i
                    bestMask = mask
                    bestBits = n
                    if (n <= 1) break
                }
            }
            if (best == -1) {
                count++
                return count >= limit
            }
            var m = bestMask
            val r = row(best)
            val c = col(best)
            val bx = box(best)
            while (m != 0) {
                val d = lowest(m)
                m = m and (m - 1)
                val b = bit(d)
                grid[best] = d
                rows[r] = rows[r] or b
                cols[c] = cols[c] or b
                boxes[bx] = boxes[bx] or b
                if (search()) return true
                rows[r] = rows[r] and b.inv()
                cols[c] = cols[c] and b.inv()
                boxes[bx] = boxes[bx] and b.inv()
                grid[best] = 0
            }
            return false
        }
        search()
        return count
    }

    fun solve(puzzle: IntArray): IntArray? {
        val grid = puzzle.copyOf()
        fun search(): Boolean {
            var best = -1
            var bestMask = 0
            var bestBits = 10
            for (i in 0 until 81) {
                if (grid[i] != 0) continue
                val mask = candidates(grid, i)
                val n = bits(mask)
                if (n < bestBits) {
                    best = i
                    bestMask = mask
                    bestBits = n
                    if (n <= 1) break
                }
            }
            if (best == -1) return true
            var m = bestMask
            while (m != 0) {
                val d = lowest(m)
                m = m and (m - 1)
                grid[best] = d
                if (search()) return true
            }
            grid[best] = 0
            return false
        }
        return if (search()) grid else null
    }

    fun fullGrid(random: Random): IntArray {
        val grid = IntArray(81)
        fun fill(i: Int): Boolean {
            if (i == 81) return true
            val options = digits(candidates(grid, i)).shuffled(random)
            for (d in options) {
                grid[i] = d
                if (fill(i + 1)) return true
            }
            grid[i] = 0
            return false
        }
        fill(0)
        return grid
    }
}
