package com.example.game

import java.util.PriorityQueue
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class Tube(
    val units: List<WaterColor> = emptyList() // index 0 = bottom, last = top
) {
    val size: Int get() = units.size
    val isEmpty: Boolean get() = units.isEmpty()
    val isFull: Boolean get() = units.size >= WaterSortEngine.TUBE_CAPACITY
    val topColor: WaterColor? get() = units.lastOrNull()

    val topRunLength: Int
        get() {
            val top = topColor ?: return 0
            var count = 0
            for (i in units.indices.reversed()) {
                if (units[i] == top) count++ else break
            }
            return count
        }

    val isCompleted: Boolean
        get() = units.size == WaterSortEngine.TUBE_CAPACITY && units.all { it == units[0] }

    val isMonochrome: Boolean
        get() = units.isNotEmpty() && units.all { it == units[0] }
}

data class MoveRecord(
    val fromIndex: Int,
    val toIndex: Int,
    val color: WaterColor,
    val amount: Int
)

data class GeneratedLevel(
    val levelNumber: Int,
    val difficulty: DifficultyTier,
    val tubes: List<Tube>,
    val parMoves: Int
)

object WaterSortEngine {
    const val TUBE_CAPACITY = 4
    const val TOTAL_LEVELS = 1050

    fun canPour(from: Tube, to: Tube): Boolean {
        if (from.isEmpty || to.isFull) return false
        val fromTop = from.topColor ?: return false
        val toTop = to.topColor
        return toTop == null || toTop == fromTop
    }

    fun pourAmount(from: Tube, to: Tube): Int {
        if (!canPour(from, to)) return 0
        return min(from.topRunLength, TUBE_CAPACITY - to.size)
    }

    fun applyMove(tubes: List<Tube>, fromIndex: Int, toIndex: Int): Pair<List<Tube>, MoveRecord>? {
        if (fromIndex == toIndex) return null
        if (fromIndex !in tubes.indices || toIndex !in tubes.indices) return null
        val from = tubes[fromIndex]
        val to = tubes[toIndex]
        val amount = pourAmount(from, to)
        if (amount <= 0) return null
        val color = from.topColor ?: return null

        val newFrom = Tube(from.units.dropLast(amount))
        val newTo = Tube(to.units + List(amount) { color })
        val updated = tubes.toMutableList().apply {
            this[fromIndex] = newFrom
            this[toIndex] = newTo
        }
        return updated to MoveRecord(fromIndex, toIndex, color, amount)
    }

    fun isSolved(tubes: List<Tube>): Boolean {
        return tubes.all { it.isEmpty || it.isCompleted }
    }

    fun hasAnyValidMove(tubes: List<Tube>): Boolean {
        for (i in tubes.indices) {
            if (tubes[i].isEmpty || tubes[i].isCompleted) continue
            for (j in tubes.indices) {
                if (i != j && canPour(tubes[i], tubes[j])) {
                    // Avoid reporting pointless monochrome -> empty as productive unless needed
                    if (!(tubes[i].isMonochrome && tubes[j].isEmpty)) {
                        return true
                    }
                }
            }
        }
        // Fallback check if any legal move exists at all
        for (i in tubes.indices) {
            for (j in tubes.indices) {
                if (i != j && canPour(tubes[i], tubes[j])) return true
            }
        }
        return false
    }

    fun calculateStars(moves: Int, parMoves: Int): Int {
        return when {
            moves <= parMoves + 3 -> 3
            moves <= parMoves + 9 -> 2
            else -> 1
        }
    }

    fun starProgressFraction(tubes: List<Tube>, moves: Int, parMoves: Int): Float {
        val completedTubes = tubes.count { it.isCompleted }.toFloat()
        val totalColorTubes = tubes.count { !it.isEmpty }.coerceAtLeast(1)
        // Blend completion ratio with move efficiency
        val sortedUnits = tubes.sumOf { tube ->
            if (tube.isEmpty) 0 else {
                val base = tube.units.first()
                var sameFromBottom = 0
                for (u in tube.units) {
                    if (u == base) sameFromBottom++ else break
                }
                sameFromBottom
            }
        }
        val totalUnits = tubes.sumOf { it.size }.coerceAtLeast(1)
        val unitProgress = sortedUnits.toFloat() / totalUnits.toFloat()
        val movePenalty = ((moves - parMoves).coerceAtLeast(0) * 0.015f).coerceAtMost(0.35f)
        return (0.25f + unitProgress * 0.75f - movePenalty + (completedTubes / totalColorTubes) * 0.1f)
            .coerceIn(0.08f, 1.0f)
    }

    fun generateLevel(levelNumber: Int): GeneratedLevel {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        val difficulty = DifficultyTier.forLevel(clamped)
        val colorCount = when {
            clamped == 1 -> 3
            clamped <= 5 -> 4
            clamped <= 25 -> 5
            clamped <= 150 -> 6 // Includes Classic 53 (6 colors + 2 empty = 8 tubes)
            clamped <= 260 -> 8 // Includes Classic 242 (8 colors + 2 empty = 10 tubes)
            clamped <= 400 -> 8
            clamped <= 580 -> 9
            clamped <= 750 -> 10
            clamped <= 900 -> 11
            else -> 12
        }
        val emptyCount = 2

        for (attempt in 0 until 25) {
            val seed = clamped.toLong() * 2654435761L + attempt.toLong() * 1597334677L + 1013904223L
            val rng = Random(seed)
            val candidate = createMixedBoard(colorCount, emptyCount, clamped, rng)
            if (candidate != null) {
                val solvedMoves = solveMinimumMoves(candidate, maxVisited = 3500)
                val parMoves = solvedMoves ?: (colorCount * 4 + 2)
                return GeneratedLevel(
                    levelNumber = clamped,
                    difficulty = difficulty,
                    tubes = candidate,
                    parMoves = max(colorCount * 3, parMoves)
                )
            }
        }

        // Guaranteed deterministic fallback via reverse-pour construction
        val rng = Random(clamped.toLong() * 999983L + 7919L)
        val fallback = createReversePourBoard(colorCount, emptyCount, rng)
        return GeneratedLevel(
            levelNumber = clamped,
            difficulty = difficulty,
            tubes = fallback,
            parMoves = colorCount * 4 + 2
        )
    }

    private fun createMixedBoard(
        colorCount: Int,
        emptyCount: Int,
        levelNumber: Int,
        rng: Random
    ): List<Tube>? {
        val palette = selectPalette(colorCount, levelNumber, rng)
        val pool = mutableListOf<WaterColor>()
        for (c in palette) {
            repeat(TUBE_CAPACITY) { pool.add(c) }
        }
        pool.shuffle(rng)

        val tubes = mutableListOf<Tube>()
        for (i in 0 until colorCount) {
            val slice = pool.subList(i * TUBE_CAPACITY, (i + 1) * TUBE_CAPACITY).toList()
            val tube = Tube(slice)
            if (tube.isCompleted) return null
            tubes.add(tube)
        }
        repeat(emptyCount) { tubes.add(Tube()) }

        // Ensure not trivially solvable or missing mixing
        val distinctColorsInBottom = tubes.take(colorCount).mapNotNull { it.units.firstOrNull() }.distinct().size
        if (distinctColorsInBottom < min(3, colorCount)) return null

        // Verify solvability with fast heuristic search
        val moves = solveMinimumMoves(tubes, maxVisited = 2200)
        return if (moves != null) tubes else null
    }

    private fun createReversePourBoard(
        colorCount: Int,
        emptyCount: Int,
        rng: Random
    ): List<Tube> {
        val palette = WaterColor.entries.take(colorCount)
        val working = palette.map { c -> MutableList(TUBE_CAPACITY) { c } }.toMutableList()
        repeat(emptyCount) { working.add(mutableListOf()) }

        // Perform valid reverse-pour shuffles while keeping 2 empty tubes at the end
        val steps = colorCount * 18
        repeat(steps) {
            val nonEmptyIndices = working.indices.filter { working[it].isNotEmpty() }
            if (nonEmptyIndices.isEmpty()) return@repeat
            val srcIdx = nonEmptyIndices[rng.nextInt(nonEmptyIndices.size)]
            val src = working[srcIdx]
            val color = src.last()
            val canDrain = src.size == 1 || src[src.size - 2] == color

            val dstCandidates = working.indices.filter { idx ->
                idx != srcIdx &&
                    working[idx].size < TUBE_CAPACITY &&
                    (working[idx].isEmpty() || working[idx].last() != color) &&
                    canDrain
            }
            if (dstCandidates.isNotEmpty()) {
                val dstIdx = dstCandidates[rng.nextInt(dstCandidates.size)]
                working[srcIdx].removeAt(working[srcIdx].lastIndex)
                working[dstIdx].add(color)
            }
        }

        // Consolidate until at least 2 tubes are empty
        var guard = 0
        while (working.count { it.isEmpty() } < emptyCount && guard < 200) {
            guard++
            val nonEmpty = working.indices.filter { working[it].isNotEmpty() }.sortedBy { working[it].size }
            val srcIdx = nonEmpty.firstOrNull() ?: break
            val src = working[srcIdx]
            val targets = nonEmpty.filter { it != srcIdx && working[it].size + src.size <= TUBE_CAPACITY }
            if (targets.isNotEmpty()) {
                val dstIdx = targets.first()
                working[dstIdx].addAll(src)
                src.clear()
            } else {
                // Move one item at a time
                val dstIdx = nonEmpty.firstOrNull { it != srcIdx && working[it].size < TUBE_CAPACITY } ?: break
                working[dstIdx].add(src.removeAt(src.lastIndex))
            }
        }

        val nonEmptyTubes = working.filter { it.isNotEmpty() }.map { Tube(it.toList()) }.toMutableList()
        while (nonEmptyTubes.size < colorCount + emptyCount) {
            nonEmptyTubes.add(Tube())
        }
        return nonEmptyTubes
    }

    private fun selectPalette(colorCount: Int, levelNumber: Int, rng: Random): List<WaterColor> {
        // For Classic 53 (6 colors) and similar signature levels, feature the iconic bright palette
        if (levelNumber == 53 && colorCount == 6) {
            return listOf(
                WaterColor.PINK,
                WaterColor.CYAN,
                WaterColor.YELLOW,
                WaterColor.GREEN,
                WaterColor.BLUE,
                WaterColor.ORANGE
            )
        }
        return WaterColor.entries.shuffled(rng).take(colorCount)
    }

    fun findBestHintMove(tubes: List<Tube>): MoveRecord? {
        if (isSolved(tubes)) return null
        val path = solvePath(tubes, maxVisited = 4500)
        if (!path.isNullOrEmpty()) return path.first()

        // Heuristic fallback among legal non-trivial moves
        val candidates = mutableListOf<Pair<MoveRecord, Int>>()
        for (i in tubes.indices) {
            val from = tubes[i]
            if (from.isEmpty || from.isCompleted) continue
            for (j in tubes.indices) {
                if (i == j) continue
                val to = tubes[j]
                if (!canPour(from, to)) continue
                if (from.isMonochrome && to.isEmpty) continue

                val amount = pourAmount(from, to)
                var score = 0
                if (!to.isEmpty) {
                    score += 50 + amount * 10
                    if (to.size + amount == TUBE_CAPACITY && to.isMonochrome) score += 100
                } else {
                    // Only move to empty if freeing a buried color
                    score += if (from.topRunLength < from.size) 20 else -20
                }
                candidates.add(MoveRecord(i, j, from.topColor!!, amount) to score)
            }
        }
        return candidates.maxByOrNull { it.second }?.first
    }

    private fun solveMinimumMoves(start: List<Tube>, maxVisited: Int): Int? {
        return solvePath(start, maxVisited)?.size
    }

    private data class SearchNode(
        val state: List<Tube>,
        val g: Int,
        val h: Int,
        val firstMove: MoveRecord?,
        val parent: SearchNode?,
        val move: MoveRecord?
    ) : Comparable<SearchNode> {
        override fun compareTo(other: SearchNode): Int = (g + h).compareTo(other.g + other.h)
    }

    private fun solvePath(start: List<Tube>, maxVisited: Int): List<MoveRecord>? {
        if (isSolved(start)) return emptyList()
        val startKey = canonicalKey(start)
        val visited = HashSet<String>(maxVisited)
        visited.add(startKey)

        val queue = PriorityQueue<SearchNode>()
        queue.add(SearchNode(start, 0, heuristic(start), null, null, null))

        var explored = 0
        while (queue.isNotEmpty() && explored < maxVisited) {
            val current = queue.poll() ?: break
            explored++

            if (isSolved(current.state)) {
                val result = mutableListOf<MoveRecord>()
                var cursor: SearchNode? = current
                while (cursor?.move != null) {
                    result.add(cursor.move)
                    cursor = cursor.parent
                }
                result.reverse()
                return result
            }

            var usedEmptyTarget = false
            for (i in current.state.indices) {
                val from = current.state[i]
                if (from.isEmpty || from.isCompleted) continue
                for (j in current.state.indices) {
                    if (i == j) continue
                    val to = current.state[j]
                    if (!canPour(from, to)) continue
                    if (from.isMonochrome && to.isEmpty) continue
                    if (to.isEmpty) {
                        if (usedEmptyTarget) continue
                        usedEmptyTarget = true
                    }
                    // Don't split a monochrome tube into a partial tube unless it completes it
                    val applied = applyMove(current.state, i, j) ?: continue
                    val nextState = applied.first
                    val move = applied.second
                    val key = canonicalKey(nextState)
                    if (visited.add(key)) {
                        val nextG = current.g + 1
                        val nextH = heuristic(nextState)
                        queue.add(
                            SearchNode(
                                state = nextState,
                                g = nextG,
                                h = nextH,
                                firstMove = current.firstMove ?: move,
                                parent = current,
                                move = move
                            )
                        )
                    }
                }
            }
        }
        return null
    }

    private fun heuristic(tubes: List<Tube>): Int {
        // Count color transitions inside each tube + non-empty incomplete tubes
        var h = 0
        for (tube in tubes) {
            if (tube.isEmpty || tube.isCompleted) continue
            h += 1
            for (k in 1 until tube.units.size) {
                if (tube.units[k] != tube.units[k - 1]) {
                    h += 2
                }
            }
        }
        return h
    }

    private fun canonicalKey(tubes: List<Tube>): String {
        return tubes.map { tube ->
            if (tube.isEmpty) "_" else tube.units.joinToString("") { ('A' + it.id).toString() }
        }.sorted().joinToString("|")
    }
}
