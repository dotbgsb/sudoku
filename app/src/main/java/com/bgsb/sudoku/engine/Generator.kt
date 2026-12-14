package com.bgsb.sudoku.engine

import kotlin.random.Random

enum class Difficulty(val label: String, val clues: IntRange, val levels: IntRange) {
    EASY("easy", 36..40, 1..2),
    MEDIUM("medium", 30..34, 2..2),
    HARD("hard", 26..30, 3..3),
    SPECIALIST("specialist", 22..27, 4..5),
}

data class Puzzle(val difficulty: Difficulty, val givens: IntArray, val solution: IntArray)

object Generator {
    fun generate(difficulty: Difficulty, random: Random = Random.Default, attempts: Int = 60): Puzzle {
        var best: Pair<Int, Puzzle>? = null
        repeat(attempts) {
            val solution = Sudoku.fullGrid(random)
            val givens = dig(solution, difficulty.clues.random(random), random)
            val level = Logic(givens).grade()
            val puzzle = Puzzle(difficulty, givens, solution)
            if (level in difficulty.levels && givens.count { it != 0 } in difficulty.clues) return puzzle
            val distance = when {
                level < difficulty.levels.first -> difficulty.levels.first - level
                level > difficulty.levels.last -> level - difficulty.levels.last
                else -> 0
            }
            val current = best
            if (current == null || distance < current.first) best = distance to puzzle
        }
        return best!!.second
    }

    private fun dig(solution: IntArray, target: Int, random: Random): IntArray {
        val grid = solution.copyOf()
        var clues = 81
        val order = (0 until 41).shuffled(random)
        for (i in order) {
            if (clues <= target) break
            val j = 80 - i
            val a = grid[i]
            val b = grid[j]
            grid[i] = 0
            grid[j] = 0
            val removed = if (i == j) 1 else 2
            if (clues - removed < target - 1 || Sudoku.countSolutions(grid, 2) != 1) {
                grid[i] = a
                grid[j] = b
            } else {
                clues -= removed
            }
        }
        return grid
    }
}
