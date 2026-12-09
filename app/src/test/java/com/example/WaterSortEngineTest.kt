package com.example

import com.example.game.DifficultyTier
import com.example.game.Tube
import com.example.game.WaterColor
import com.example.game.WaterSortEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterSortEngineTest {

    @Test
    fun pourRulesEnforceSameTopColorOrEmptyAndCapacity4() {
        val t1 = Tube(listOf(WaterColor.RED, WaterColor.BLUE, WaterColor.BLUE))
        val t2 = Tube(listOf(WaterColor.YELLOW, WaterColor.BLUE))
        val empty = Tube()
        val full = Tube(List(4) { WaterColor.BLUE })
        val mismatch = Tube(listOf(WaterColor.RED))

        assertTrue(WaterSortEngine.canPour(t1, t2))
        assertEquals(2, WaterSortEngine.pourAmount(t1, t2))
        assertTrue(WaterSortEngine.canPour(t1, empty))
        assertFalse(WaterSortEngine.canPour(t1, full))
        assertFalse(WaterSortEngine.canPour(t1, mismatch))
        assertFalse(WaterSortEngine.canPour(empty, t1))
    }

    @Test
    fun applyMoveMovesContiguousTopRunAndDetectsSolved() {
        val tubes = listOf(
            Tube(listOf(WaterColor.RED, WaterColor.RED, WaterColor.BLUE)),
            Tube(listOf(WaterColor.BLUE, WaterColor.BLUE, WaterColor.BLUE)),
            Tube(listOf(WaterColor.RED, WaterColor.RED))
        )
        val step1 = WaterSortEngine.applyMove(tubes, 0, 1)
        assertNotNull(step1)
        val after1 = step1!!.first
        assertEquals(listOf(WaterColor.RED, WaterColor.RED), after1[0].units)
        assertTrue(after1[1].isCompleted)

        val step2 = WaterSortEngine.applyMove(after1, 0, 2)
        assertNotNull(step2)
        assertTrue(WaterSortEngine.isSolved(step2!!.first))
    }

    @Test
    fun generateClassicLevels1To1050HaveValidDistributionAndTwoEmptyTubes() {
        val sampleLevels = listOf(1, 2, 10, 53, 150, 151, 242, 401, 751, 1000, 1050)
        for (lvl in sampleLevels) {
            val generated = WaterSortEngine.generateLevel(lvl)
            assertEquals(lvl, generated.levelNumber)
            val emptyCount = generated.tubes.count { it.isEmpty }
            assertEquals("Level $lvl should have 2 empty tubes", 2, emptyCount)

            val counts = generated.tubes.flatMap { it.units }.groupingBy { it }.eachCount()
            assertTrue("Level $lvl should have colors", counts.isNotEmpty())
            counts.forEach { (color, count) ->
                assertEquals("Level $lvl color $color must have 4 units", 4, count)
            }
            assertFalse("Level $lvl should not start solved", WaterSortEngine.isSolved(generated.tubes))
        }
        assertEquals(DifficultyTier.EASY, DifficultyTier.forLevel(53))
        assertEquals(DifficultyTier.MEDIUM, DifficultyTier.forLevel(242))
        assertEquals(DifficultyTier.HARD, DifficultyTier.forLevel(500))
        assertEquals(DifficultyTier.EXPERT, DifficultyTier.forLevel(1000))
    }

    @Test
    fun hintSolverFindsWinningMove() {
        val tubes = listOf(
            Tube(listOf(WaterColor.CYAN, WaterColor.CYAN, WaterColor.PINK)),
            Tube(listOf(WaterColor.PINK, WaterColor.PINK, WaterColor.PINK)),
            Tube(listOf(WaterColor.CYAN, WaterColor.CYAN)),
            Tube()
        )
        val hint = WaterSortEngine.findBestHintMove(tubes)
        assertNotNull(hint)
        val applied = WaterSortEngine.applyMove(tubes, hint!!.fromIndex, hint.toIndex)
        assertNotNull(applied)
    }

    @Test
    fun deadlockReturnsNullHint() {
        val deadlocked = listOf(
            Tube(listOf(WaterColor.RED, WaterColor.BLUE, WaterColor.RED, WaterColor.BLUE)),
            Tube(listOf(WaterColor.BLUE, WaterColor.RED, WaterColor.BLUE, WaterColor.RED))
        )
        assertFalse(WaterSortEngine.hasAnyValidMove(deadlocked))
        assertNull(WaterSortEngine.findBestHintMove(deadlocked))
    }
}
