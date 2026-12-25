package com.example.domain.engine

import com.example.domain.model.PuzzleInstance
import com.example.domain.model.PuzzleMechanic
import java.util.ArrayDeque

/**
 * Verifies mathematical correctness, solvability, and option integrity for every puzzle
 * before it is ever shown to the player.
 */
object PuzzleVerifier {

    data class VerificationResult(
        val isValid: Boolean,
        val reason: String = "OK"
    )

    fun verify(puzzle: PuzzleInstance): VerificationResult {
        return when (puzzle.mechanic) {
            PuzzleMechanic.CHOICE_RULE -> verifyChoice(puzzle)
            PuzzleMechanic.RULE_SHIFT_CHOICE -> verifyRuleShift(puzzle)
            PuzzleMechanic.MULTI_SUM_NODES -> verifyMultiSum(puzzle)
            PuzzleMechanic.MIRROR_MATRIX -> verifyMirror(puzzle)
            PuzzleMechanic.MEMORY_CONSTELLATION -> verifyMemory(puzzle)
            PuzzleMechanic.PATH_SWITCH_GRID -> verifyPathGrid(puzzle)
        }
    }

    private fun verifyChoice(p: PuzzleInstance): VerificationResult {
        if (p.options.size < 2) return VerificationResult(false, "Need at least 2 options")
        if (p.options.map { it.id }.toSet().size != p.options.size) {
            return VerificationResult(false, "Duplicate option IDs")
        }
        val optionIds = p.options.map { it.id }.toSet()
        if (p.correctOptionIds.isEmpty() || !optionIds.containsAll(p.correctOptionIds)) {
            return VerificationResult(false, "Correct option ID missing from options")
        }
        return VerificationResult(true)
    }

    private fun verifyRuleShift(p: PuzzleInstance): VerificationResult {
        val phaseOne = verifyChoice(p)
        if (!phaseOne.isValid) return phaseOne
        val p2Opts = p.phaseTwoOptions
        if (p2Opts.size < 2) return VerificationResult(false, "Phase 2 needs at least 2 options")
        val p2Ids = p2Opts.map { it.id }.toSet()
        if (p2Ids.size != p2Opts.size) return VerificationResult(false, "Duplicate phase 2 option IDs")
        if (p.phaseTwoCorrectOptionIds.isEmpty() || !p2Ids.containsAll(p.phaseTwoCorrectOptionIds)) {
            return VerificationResult(false, "Phase 2 correct option missing")
        }
        return VerificationResult(true)
    }

    private fun verifyMultiSum(p: PuzzleInstance): VerificationResult {
        if (p.nodeValues.size < 3) return VerificationResult(false, "Need at least 3 nodes")
        val solutionsExist = hasValidSubsetSum(
            values = p.nodeValues,
            target = p.targetSum,
            requiredCount = p.requiredNodeCount,
            parity = p.requireAllEvenOrOdd
        )
        return if (solutionsExist) VerificationResult(true)
        else VerificationResult(false, "No valid subset reaches target ${p.targetSum}")
    }

    fun isMultiSumSelectionValid(p: PuzzleInstance, selectedIndices: Set<Int>): Boolean {
        if (selectedIndices.isEmpty()) return false
        if (selectedIndices.any { it !in p.nodeValues.indices }) return false
        if (p.requiredNodeCount > 0 && selectedIndices.size != p.requiredNodeCount) return false
        val values = selectedIndices.map { p.nodeValues[it] }
        when (p.requireAllEvenOrOdd) {
            "EVEN" -> if (values.any { it % 2 != 0 }) return false
            "ODD" -> if (values.any { it % 2 == 0 }) return false
        }
        return values.sum() == p.targetSum
    }

    private fun hasValidSubsetSum(
        values: List<Int>,
        target: Int,
        requiredCount: Int,
        parity: String?
    ): Boolean {
        val eligible = values.filter {
            when (parity) {
                "EVEN" -> it % 2 == 0
                "ODD" -> it % 2 != 0
                else -> true
            }
        }
        val totalSubsets = 1 shl eligible.size.coerceAtMost(16)
        for (mask in 1 until totalSubsets) {
            val count = Integer.bitCount(mask)
            if (requiredCount > 0 && count != requiredCount) continue
            var sum = 0
            for (i in eligible.indices) {
                if ((mask and (1 shl i)) != 0) sum += eligible[i]
            }
            if (sum == target) return true
        }
        return false
    }

    private fun verifyMirror(p: PuzzleInstance): VerificationResult {
        val maxCells = p.gridRows * p.gridCols
        if (p.seedCells.isEmpty() || p.targetCells.isEmpty()) {
            return VerificationResult(false, "Empty mirror cells")
        }
        if (p.seedCells.any { it !in 0 until maxCells } || p.targetCells.any { it !in 0 until maxCells }) {
            return VerificationResult(false, "Mirror cell out of bounds")
        }
        val expected = computeMirrorCells(p.seedCells, p.gridRows, p.gridCols, p.mirrorAxis)
        return if (expected == p.targetCells) VerificationResult(true)
        else VerificationResult(false, "Mirror target mismatch")
    }

    fun computeMirrorCells(seed: Set<Int>, rows: Int, cols: Int, axis: String): Set<Int> {
        return seed.map { index ->
            val r = index / cols
            val c = index % cols
            if (axis == "HORIZONTAL") {
                val mr = (rows - 1) - r
                mr * cols + c
            } else {
                val mc = (cols - 1) - c
                r * cols + mc
            }
        }.toSet()
    }

    private fun verifyMemory(p: PuzzleInstance): VerificationResult {
        val maxCells = p.gridRows * p.gridCols
        if (p.targetCells.isEmpty()) return VerificationResult(false, "Empty memory constellation")
        if (p.targetCells.any { it !in 0 until maxCells }) {
            return VerificationResult(false, "Memory cell out of bounds")
        }
        return VerificationResult(true)
    }

    private fun verifyPathGrid(p: PuzzleInstance): VerificationResult {
        val maxCells = p.gridRows * p.gridCols
        if (p.startCell !in 0 until maxCells || p.endCell !in 0 until maxCells) {
            return VerificationResult(false, "Start/end out of bounds")
        }
        if (p.startCell in p.blockedCells || p.endCell in p.blockedCells) {
            return VerificationResult(false, "Start or end cell is blocked")
        }
        val openCells = (0 until maxCells).toSet() - p.blockedCells
        return if (isConnected(p.startCell, p.endCell, openCells, p.gridRows, p.gridCols)) {
            VerificationResult(true)
        } else {
            VerificationResult(false, "No unblocked path exists from start to end")
        }
    }

    fun isConnected(
        start: Int,
        end: Int,
        activeCells: Set<Int>,
        rows: Int,
        cols: Int
    ): Boolean {
        if (start !in activeCells || end !in activeCells) return false
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<Int>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            if (curr == end) return true
            val r = curr / cols
            val c = curr % cols
            val neighbors = buildList {
                if (r > 0) add((r - 1) * cols + c)
                if (r < rows - 1) add((r + 1) * cols + c)
                if (c > 0) add(r * cols + (c - 1))
                if (c < cols - 1) add(r * cols + (c + 1))
            }
            for (next in neighbors) {
                if (next in activeCells && visited.add(next)) {
                    queue.add(next)
                }
            }
        }
        return false
    }
}
