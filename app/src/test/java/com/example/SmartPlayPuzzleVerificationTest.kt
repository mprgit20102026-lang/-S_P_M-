package com.example

import com.example.domain.catalog.WorldCatalog
import com.example.domain.engine.AdaptiveRuleEngine
import com.example.domain.engine.PuzzleVerifier
import com.example.domain.model.AgeGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartPlayPuzzleVerificationTest {

    @Test
    fun `world catalog contains exactly 12 interconnected zones and 36 main stages`() {
        assertEquals(12, WorldCatalog.zones.size)
        val mainStages = WorldCatalog.stages.filter { !it.isAdaptive }
        assertEquals(36, mainStages.size)
        assertTrue(WorldCatalog.achievements.isNotEmpty())
        assertTrue(WorldCatalog.tournaments.isNotEmpty())
    }

    @Test
    fun `every stage across all 12 zones and all 5 age groups generates a verified solvable puzzle`() {
        AgeGroup.entries.forEach { ageGroup ->
            WorldCatalog.stages.forEach { stage ->
                val puzzle = AdaptiveRuleEngine.generatePuzzleForStage(
                    stage = stage,
                    ageGroup = ageGroup,
                    skillMetrics = emptyList(),
                    seed = 42L
                )
                val verification = PuzzleVerifier.verify(puzzle)
                assertTrue(
                    "Invalid puzzle for zone=${stage.zoneNumber}, stage=${stage.stageId}, age=${ageGroup.id}: ${verification.reason}",
                    verification.isValid
                )
            }
        }
    }

    @Test
    fun `mirror matrix reflection math is symmetric across vertical and horizontal axes`() {
        val seed = setOf(0, 5, 9) // (0,0), (1,1), (2,1) in 4x4
        val vertical = PuzzleVerifier.computeMirrorCells(seed, 4, 4, "VERTICAL")
        assertEquals(setOf(3, 6, 10), vertical)
        val restored = PuzzleVerifier.computeMirrorCells(vertical, 4, 4, "VERTICAL")
        assertEquals(seed, restored)

        val horizontal = PuzzleVerifier.computeMirrorCells(seed, 4, 4, "HORIZONTAL")
        assertEquals(setOf(12, 9, 5), horizontal)
    }

    @Test
    fun `path grid BFS detects connected and disconnected paths accurately`() {
        val connected = setOf(0, 1, 5, 9, 13, 14, 15)
        assertTrue(PuzzleVerifier.isConnected(0, 15, connected, 4, 4))

        val broken = setOf(0, 1, 5, 13, 14, 15) // missing cell 9
        assertFalse(PuzzleVerifier.isConnected(0, 15, broken, 4, 4))
    }
}
