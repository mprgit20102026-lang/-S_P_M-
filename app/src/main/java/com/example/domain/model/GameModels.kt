package com.example.domain.model

import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BiText

enum class AgeGroup(
    val id: String,
    val label: BiText,
    val ageRange: String,
    val description: BiText,
    val complexityFactor: Float,
    val baseAttempts: Int,
    val hintGrace: Boolean
) {
    KIDS(
        id = "kids",
        label = BiText("الأطفال", "Kids"),
        ageRange = "6–11",
        description = BiText("ألغاز واضحة وتلميحات لطيفة وبصرية", "Clear visual puzzles with warm hints"),
        complexityFactor = 0.72f,
        baseAttempts = 5,
        hintGrace = true
    ),
    TEENS(
        id = "teens",
        label = BiText("المراهقون", "Teens"),
        ageRange = "12–17",
        description = BiText("تحديات متصاعدة تنمّي الاستنتاج والإبداع", "Growing challenges for logic and creativity"),
        complexityFactor = 0.92f,
        baseAttempts = 4,
        hintGrace = true
    ),
    YOUTH(
        id = "youth",
        label = BiText("الشباب", "Youth"),
        ageRange = "18–25",
        description = BiText("قوانين متشابكة وتحليل استراتيجي أعمق", "Layered laws and deeper strategic deduction"),
        complexityFactor = 1.08f,
        baseAttempts = 3,
        hintGrace = false
    ),
    ADULTS(
        id = "adults",
        label = BiText("البالغون", "Adults"),
        ageRange = "26–59",
        description = BiText("توازن متقدم بين المنطق والرياضيات والأنماط", "Advanced balance of logic, math, and patterns"),
        complexityFactor = 1.15f,
        baseAttempts = 3,
        hintGrace = false
    ),
    SENIORS(
        id = "seniors",
        label = BiText("كبار السن", "Seniors"),
        ageRange = "60+",
        description = BiText("إيقاع هادئ ووضوح عالٍ لتنشيط الذاكرة والفهم", "Calm pacing & crisp clarity for memory & insight"),
        complexityFactor = 0.85f,
        baseAttempts = 5,
        hintGrace = true
    );

    companion object {
        fun fromId(id: String): AgeGroup = entries.firstOrNull { it.id == id } ?: ADULTS
    }
}

enum class SkillDomain(val id: String, val title: BiText) {
    PATTERN("pattern", BiText("اكتشاف الأنماط", "Pattern Recognition")),
    LOGIC("logic", BiText("الاستنتاج المنطقي", "Logical Deduction")),
    MATH("math", BiText("العلاقات الرياضية", "Mathematical Insight")),
    MEMORY("memory", BiText("ذاكرة الظلال", "Working Memory")),
    SPATIAL("spatial", BiText("التفكير المكاني", "Spatial Strategy")),
    CREATIVE("creative", BiText("المرونة الإبداعية", "Creative Adaptation"))
}

enum class PuzzleMechanic {
    CHOICE_RULE,      // Discover the hidden rule and pick the valid next symbol/number/statement
    MULTI_SUM_NODES,  // Multi-solution: select nodes whose combination satisfies the law (e.g. target sum + parity)
    MIRROR_MATRIX,    // Reconstruct the symmetric reflection of glowing runes on a grid
    MEMORY_CONSTELLATION, // Observe briefly, then recall the exact constellation coordinates
    PATH_SWITCH_GRID, // Route an unbroken light spark from Source to Core across switchable nodes
    RULE_SHIFT_CHOICE // Mid-stage adaptive twist: after phase 1, the rule flips or evolves!
}

data class ZoneDefinition(
    val number: Int,
    val title: BiText,
    val subtitle: BiText,
    val storyIntro: BiText,
    val lawTitle: BiText,
    val lawSummary: BiText,
    val primarySkill: SkillDomain,
    val secondarySkill: SkillDomain,
    val primaryMechanic: PuzzleMechanic,
    val accentHex: Long,
    val mapXFraction: Float,
    val mapYFraction: Float
)

data class StageDefinition(
    val stageId: String,
    val zoneNumber: Int,
    val stageIndex: Int, // 1..3 main stages, 0 = adaptive mastery generator
    val title: BiText,
    val storyRole: BiText,
    val mechanic: PuzzleMechanic,
    val skill: SkillDomain,
    val isAdaptive: Boolean = false
)

data class PuzzleOption(
    val id: String,
    val label: String,
    val subLabel: String = ""
)

data class PuzzleInstance(
    val id: String,
    val stageId: String,
    val zoneNumber: Int,
    val mechanic: PuzzleMechanic,
    val skill: SkillDomain,
    val difficultyLevel: Int, // 1..5
    val title: BiText,
    val prompt: BiText,
    val lawClue: BiText,
    val hintText: BiText,
    val discoveredRuleText: BiText,
    val isMultiSolution: Boolean = false,
    // Choice / Rule-shift fields
    val displayTokens: List<String> = emptyList(),
    val options: List<PuzzleOption> = emptyList(),
    val correctOptionIds: Set<String> = emptySet(),
    val phaseTwoPrompt: BiText? = null,
    val phaseTwoTokens: List<String> = emptyList(),
    val phaseTwoOptions: List<PuzzleOption> = emptyList(),
    val phaseTwoCorrectOptionIds: Set<String> = emptySet(),
    // Multi-sum nodes fields
    val nodeValues: List<Int> = emptyList(),
    val targetSum: Int = 0,
    val requiredNodeCount: Int = 0, // 0 means any count
    val requireAllEvenOrOdd: String? = null, // "EVEN", "ODD", or null
    // Grid fields (Mirror Matrix / Memory Constellation / Path Switch)
    val gridRows: Int = 4,
    val gridCols: Int = 4,
    val seedCells: Set<Int> = emptySet(),
    val targetCells: Set<Int> = emptySet(),
    val startCell: Int = 0,
    val endCell: Int = 15,
    val blockedCells: Set<Int> = emptySet(),
    val mirrorAxis: String = "VERTICAL", // "VERTICAL" or "HORIZONTAL"
    val previewDurationMs: Long = 2200L
)

data class GameSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val mindfulReminderEnabled: Boolean = true,
    val activeProfileId: String = ""
)

data class AchievementDef(
    val id: String,
    val title: BiText,
    val description: BiText,
    val targetCount: Int,
    val category: String // "stages", "stars", "laws", "score", "duel", "tournament"
)

data class TournamentBracket(
    val id: String,
    val title: BiText,
    val subtitle: BiText,
    val rounds: Int,
    val difficultyFloor: Int,
    val zones: List<Int>
)

data class StageResultSummary(
    val stageId: String,
    val zoneNumber: Int,
    val stageTitle: BiText,
    val passed: Boolean,
    val stars: Int,
    val scoreEarned: Int,
    val accuracyPercent: Int,
    val hintsUsed: Int,
    val wrongAttempts: Int,
    val discoveredLawText: BiText,
    val adaptiveFeedback: BiText,
    val nextStageId: String?,
    val isAdaptiveReplay: Boolean = false,
    val isTournamentRound: Boolean = false
)

enum class AppScreen {
    SPLASH,
    AUTH,
    AGE_SELECT,
    HOME,
    WORLD_MAP,
    ZONE_STAGES,
    GAMEPLAY,
    RESULTS,
    CODEX,
    ACHIEVEMENTS,
    TOURNAMENTS,
    MULTIPLAYER,
    PROFILE,
    SETTINGS,
    ABOUT
}
