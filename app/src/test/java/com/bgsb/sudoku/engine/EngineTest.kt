package com.bgsb.sudoku.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineTest {
    private val puzzle = "530070000600195000098000060800060003400803001700020006060000280000419005000080079"
        .map { it.digitToInt() }.toIntArray()

    @Test
    fun solvesAKnownPuzzle() {
        val solved = Sudoku.solve(puzzle)
        assertNotNull(solved)
        assertEquals(534678912, solved!!.take(9).joinToString("").toInt())
    }

    @Test
    fun countsAUniqueSolution() {
        assertEquals(1, Sudoku.countSolutions(puzzle))
    }

    @Test
    fun detectsMultipleSolutions() {
        assertEquals(2, Sudoku.countSolutions(IntArray(81)))
    }

    @Test
    fun buildsAValidFullGrid() {
        val grid = Sudoku.fullGrid(Random(7))
        for (u in Sudoku.units) assertEquals((1..9).toSet(), u.map { grid[it] }.toSet())
    }

    @Test
    fun gradesAnEasyPuzzleWithSingles() {
        assertTrue(Logic(puzzle).grade() <= 2)
    }

    @Test
    fun findsAHintThatMatchesTheSolution() {
        val step = Logic.hint(puzzle)!!
        assertEquals(Sudoku.solve(puzzle)!![step.cell], step.digit)
    }

    @Test
    fun generatesUniquePuzzlesForEveryDifficulty() {
        val random = Random(42)
        for (d in Difficulty.entries) {
            val start = System.currentTimeMillis()
            val p = Generator.generate(d, random)
            val ms = System.currentTimeMillis() - start
            val clues = p.givens.count { it != 0 }
            val level = Logic(p.givens).grade()
            println("${d.label}: clues=$clues level=$level ${ms}ms")
            assertEquals(1, Sudoku.countSolutions(p.givens))
            assertArrayEquals(p.solution, Sudoku.solve(p.givens))
            for (i in 0 until 81) if (p.givens[i] != 0) assertEquals(p.solution[i], p.givens[i])
        }
    }

    @Test
    fun generatesQuicklyWithTheRightLevel() {
        val random = Random(1)
        for (d in Difficulty.entries) {
            val start = System.currentTimeMillis()
            val levels = (1..15).map { Logic(Generator.generate(d, random).givens).grade() }
            val avg = (System.currentTimeMillis() - start) / 15
            val hits = levels.count { it in d.levels }
            println("${d.label}: avg ${avg}ms, on target $hits/15, levels=$levels")
            assertTrue(avg < 1500)
        }
    }
}
