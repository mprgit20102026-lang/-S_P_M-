package com.example.domain.engine

import com.example.core.i18n.BiText
import com.example.data.local.SkillMetricEntity
import com.example.domain.catalog.WorldCatalog
import com.example.domain.model.AgeGroup
import com.example.domain.model.PuzzleInstance
import com.example.domain.model.PuzzleMechanic
import com.example.domain.model.PuzzleOption
import com.example.domain.model.SkillDomain
import com.example.domain.model.StageDefinition
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Fully offline Adaptive Intelligence Engine.
 * - Calibrates difficulty based on player's AgeGroup + Room skill mastery scores.
 * - Generates mathematically verified puzzles across all 6 unified Rule Core mechanics.
 * - Produces real bilingual cognitive insights after each stage.
 */
object AdaptiveRuleEngine {

    fun computeDifficulty(
        zoneNumber: Int,
        ageGroup: AgeGroup,
        skillMetrics: List<SkillMetricEntity>,
        targetSkill: SkillDomain
    ): Int {
        val mastery = skillMetrics.firstOrNull { it.skillId == targetSkill.id }?.masteryScore ?: 0.5f
        val base = 1.0f + ((zoneNumber - 1) / 3.0f) // 1..4.6
        val adapted = base * ageGroup.complexityFactor + (mastery - 0.5f) * 1.2f
        return adapted.roundToInt().coerceIn(1, 5)
    }

    fun generatePuzzleForStage(
        stage: StageDefinition,
        ageGroup: AgeGroup,
        skillMetrics: List<SkillMetricEntity>,
        seed: Long = stage.stageId.hashCode().toLong()
    ): PuzzleInstance {
        val difficulty = computeDifficulty(stage.zoneNumber, ageGroup, skillMetrics, stage.skill)
        val rng = Random(seed + if (stage.isAdaptive) System.currentTimeMillis() / 1000L else stage.zoneNumber * 97L)
        val zone = WorldCatalog.zoneByNumber(stage.zoneNumber)

        val candidate = when (stage.mechanic) {
            PuzzleMechanic.CHOICE_RULE -> buildChoicePuzzle(stage, difficulty, ageGroup, rng)
            PuzzleMechanic.MULTI_SUM_NODES -> buildMultiSumPuzzle(stage, difficulty, ageGroup, rng)
            PuzzleMechanic.MIRROR_MATRIX -> buildMirrorPuzzle(stage, difficulty, ageGroup, rng)
            PuzzleMechanic.MEMORY_CONSTELLATION -> buildMemoryPuzzle(stage, difficulty, ageGroup, rng)
            PuzzleMechanic.PATH_SWITCH_GRID -> buildPathPuzzle(stage, difficulty, rng)
            PuzzleMechanic.RULE_SHIFT_CHOICE -> buildRuleShiftPuzzle(stage, difficulty, ageGroup, rng)
        }

        val check = PuzzleVerifier.verify(candidate)
        return if (check.isValid) {
            candidate
        } else {
            // Safe mathematically proven fallback
            buildGuaranteedFallback(stage, difficulty, zone.lawSummary)
        }
    }

    fun buildAdaptiveInsight(
        passed: Boolean,
        skill: SkillDomain,
        wrongAttempts: Int,
        hintsUsed: Int,
        difficulty: Int
    ): BiText {
        return when {
            passed && wrongAttempts == 0 && hintsUsed == 0 -> BiText(
                "قراءة متقنة في ${skill.title.ar}! اكتشفت القاعدة مباشرة دون تلميحات عند المستوى $difficulty — سيرفع النظام التحدي التالي بلطف.",
                "Sharp deduction in ${skill.title.en}! You uncovered the law directly with zero hints at Level $difficulty — the next chamber will gently step up."
            )
            passed && wrongAttempts == 0 -> BiText(
                "استثمار ذكي للتلميح في ${skill.title.ar}. أظهرت فهماً متزناً للقانون، ومع تكرار التدريب ستعتمد أكثر على ملاحظتك الأولى.",
                "Thoughtful use of hints in ${skill.title.en}. Your grasp of the law is solid; future chambers will invite even more independent discovery."
            )
            passed -> BiText(
                "تطور رائع! تعلّمت من المحاولات السابقة في ${skill.title.ar} وصححت فرضيتك حتى وصلت للبرهان الصحيح.",
                "Strong adaptation! You refined your hypothesis after testing in ${skill.title.en} and reached the verified proof."
            )
            else -> BiText(
                "لا بأس بالتجربة! رصد النظام حاجة لوضوح أكثر في ${skill.title.ar}. ستبدأ المحاولة القادمة بإرشاد بصري أوضح.",
                "Valuable exploration! The engine noted room for clarity in ${skill.title.en} and will soften the next framing accordingly."
            )
        }
    }

    private fun buildChoicePuzzle(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val zone = WorldCatalog.zoneByNumber(stage.zoneNumber)
        return when (stage.zoneNumber) {
            4 -> buildCipherChoice(stage, difficulty, rng)
            6 -> buildProbabilityChoice(stage, difficulty, ageGroup, rng)
            10 -> buildLogicCourtChoice(stage, difficulty, rng)
            else -> buildSequenceChoice(stage, difficulty, ageGroup, rng, zone.lawSummary)
        }
    }

    private fun buildSequenceChoice(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random,
        lawSummary: BiText
    ): PuzzleInstance {
        val variant = (stage.zoneNumber + stage.stageIndex + if (stage.isAdaptive) rng.nextInt(3) else 0) % 4
        val (tokens, answer, distractors, clue, hint, rule) = when {
            variant == 0 || ageGroup == AgeGroup.KIDS && difficulty <= 2 -> {
                val start = rng.nextInt(2, 7)
                val step = rng.nextInt(2, 5 + difficulty)
                val seq = List(4) { start + it * step }
                val ans = start + 4 * step
                ChoicePack(
                    tokens = seq.map { it.toString() } + "?",
                    answer = ans.toString(),
                    distractors = listOf((ans + step).toString(), (ans - 1).toString(), (ans + 2).toString()),
                    clue = BiText("راقب الفارق الثابت بين كل رقمين متتاليين", "Observe the steady step between neighbors"),
                    hint = BiText("كل خطوة تضيف +$step إلى الرقم الذي يسبقها.", "Each step adds +$step to the previous number."),
                    rule = BiText("التسلسل يتبع زيادة ثابتة قدرها +$step.", "The sequence grows by a constant step of +$step.")
                )
            }
            variant == 1 -> {
                val start = rng.nextInt(1, 5)
                val d0 = 2
                val s0 = start
                val s1 = s0 + d0
                val s2 = s1 + (d0 + 2)
                val s3 = s2 + (d0 + 4)
                val ans = s3 + (d0 + 6)
                ChoicePack(
                    tokens = listOf("$s0", "$s1", "$s2", "$s3", "?"),
                    answer = "$ans",
                    distractors = listOf("${ans - 2}", "${ans + 2}", "${ans + 4}"),
                    clue = BiText("القانون ليس في الأرقام نفسها بل في الفروق بينها", "Look at the differences between differences"),
                    hint = BiText("الفروق هي: +2، +4، +6 ... ما الفرق التالي؟", "Gaps are: +2, +4, +6 ... what is the next gap?"),
                    rule = BiText("الفارق يزداد بمقدار +2 في كل انتقال (+8 هنا).", "Each jump increases by +2 (+8 for the final step).")
                )
            }
            variant == 2 -> {
                val a = rng.nextInt(1, 4)
                val b = a + rng.nextInt(1, 3)
                val c = a + b
                val d = b + c
                val ans = c + d
                ChoicePack(
                    tokens = listOf("$a", "$b", "$c", "$d", "?"),
                    answer = "$ans",
                    distractors = listOf("${ans - 1}", "${d + d}", "${ans + a}"),
                    clue = BiText("كل عنصر يجمع طاقة العنصرين قبله مباشرة", "Each node combines the energy of the two before it"),
                    hint = BiText("جرّب جمع $c + $d.", "Try adding $c + $d."),
                    rule = BiText("قاعدة المجموع التراكمي: كل رقم يساوي مجموع الرقمين السابقين.", "Additive resonance: each number equals the sum of the prior two.")
                )
            }
            else -> {
                val base = rng.nextInt(2, 4)
                val seq = listOf(base, base * 2 + 1, (base * 2 + 1) * 2 + 1, ((base * 2 + 1) * 2 + 1) * 2 + 1)
                val ans = seq.last() * 2 + 1
                ChoicePack(
                    tokens = listOf("${seq[0]}", "${seq[1]}", "${seq[2]}", "?"),
                    answer = "${seq[3]}",
                    distractors = listOf("${seq[3] - 1}", "${seq[2] * 2}", "${ans}"),
                    clue = BiText("مضاعفة ثم إضافة نبضة واحدة!", "Double, then add a single pulse!"),
                    hint = BiText("اضرب ${seq[2]} في 2 ثم أضف 1.", "Multiply ${seq[2]} by 2, then add 1."),
                    rule = BiText("القانون المزدوج: (العدد × 2) + 1.", "Dual pulse law: (value × 2) + 1.")
                )
            }
        }

        val options = (listOf(answer) + distractors.distinct().filter { it != answer }.take(3))
            .shuffled(rng)
            .mapIndexed { idx, value -> PuzzleOption(id = "opt_$idx", label = value) }
        val correctId = options.first { it.label == answer }.id

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.CHOICE_RULE,
            skill = stage.skill,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("أكمل الشرارة المفقودة بعد اكتشاف قانون العلاقة:", "Restore the missing spark by discovering the rule:"),
            lawClue = clue,
            hintText = hint,
            discoveredRuleText = if (stage.stageIndex == 3) lawSummary else rule,
            displayTokens = tokens,
            options = options,
            correctOptionIds = setOf(correctId)
        )
    }

    private fun buildCipherChoice(stage: StageDefinition, difficulty: Int, rng: Random): PuzzleInstance {
        val pairs = listOf(
            Triple(
                listOf("◆ = 3", "● = 5", "◆● = 8", "●● = 10", "◆◆● = ?"),
                "11",
                listOf("9", "12", "13")
            ),
            Triple(
                listOf("▲● = 7", "▲ = 4", "■ = 2", "●■ = 5", "▲■● = ?"),
                "9",
                listOf("8", "10", "11")
            ),
            Triple(
                listOf("★ + ★ = 8", "★ + ◆ = 7", "◆ + ● = 9", "● = ?"),
                "6",
                listOf("4", "5", "7")
            )
        )
        val chosen = pairs[(stage.stageIndex + rng.nextInt(pairs.size)) % pairs.size]
        val options = (listOf(chosen.second) + chosen.third)
            .shuffled(rng)
            .mapIndexed { i, v -> PuzzleOption("cipher_$i", v) }
        val correctId = options.first { it.label == chosen.second }.id
        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.CHOICE_RULE,
            skill = SkillDomain.LOGIC,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("فُك شفرة الصمت لاستخراج القيمة الحقيقية:", "Decode the silent glyphs to find the exact value:"),
            lawClue = BiText("استبدل كل رمز بقيمته الرقمية خطوة بخطوة", "Substitute each glyph with its value step by step"),
            hintText = BiText("ابدأ بالمعادلة التي تحتوي على رمز واحد متكرر أو قيم معروفة.", "Start from the relation with the fewest unknown glyphs."),
            discoveredRuleText = BiText("تحويل الرموز إلى علاقات رياضية بسيطة يكشف الشفرة فوراً.", "Translating symbols into simple numeric balance unlocks any cipher."),
            displayTokens = chosen.first,
            options = options,
            correctOptionIds = setOf(correctId)
        )
    }

    private fun buildProbabilityChoice(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val scenarios = if (ageGroup == AgeGroup.KIDS) {
            listOf(
                Triple(
                    listOf("🔵 🔵 🔵", "🟡 🟡", "🟣"),
                    "أزرق / Blue (3/6)",
                    listOf("أصفر / Yellow (2/6)", "بنفسجي / Violet (1/6)", "متساوية / Equal")
                ),
                Triple(
                    listOf("⭐ ⭐", "⭐ ⭐", "● ●"),
                    "2 من 3 (2/3)",
                    listOf("1 من 3 (1/3)", "1 من 2 (1/2)", "3 من 4 (3/4)")
                )
            )
        } else {
            listOf(
                Triple(
                    listOf("3 كرات زرقاء", "2 ذهبيتان", "1 بنفسجية"),
                    "1/2 (50%)",
                    listOf("1/3 (33%)", "2/3 (67%)", "1/6 (17%)")
                ),
                Triple(
                    listOf("عملتان", "احتمال صورتين معاً؟"),
                    "1/4 (25%)",
                    listOf("1/2 (50%)", "1/3 (33%)", "3/4 (75%)")
                ),
                Triple(
                    listOf("حقيبة: 4 أحمر", "4 أزرق", "2 أخضر"),
                    "4/5 (80%) غير أخضر",
                    listOf("2/5 (40%)", "1/2 (50%)", "3/5 (60%)")
                )
            )
        }
        val pick = scenarios[(stage.stageIndex + rng.nextInt(scenarios.size)) % scenarios.size]
        val options = (listOf(pick.second) + pick.third)
            .shuffled(rng)
            .mapIndexed { i, v -> PuzzleOption("prob_$i", v) }
        val correctId = options.first { it.label == pick.second }.id

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.CHOICE_RULE,
            skill = SkillDomain.MATH,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("احسب الأرجحية الأدق داخل المختبر:", "Determine the exact probability inside the lab:"),
            lawClue = BiText("اقسم عدد الحالات المطلوبة على إجمالي الحالات الممكنة", "Divide favorable outcomes by total possible outcomes"),
            hintText = BiText("تأكد أولاً من عدّ جميع العناصر الكلية في التجربة.", "Count every possible outcome first before forming the ratio."),
            discoveredRuleText = BiText("الاحتمال الذكي يوازن بين عدد الفرص والمجموع الكلي.", "Measured odds compare favorable paths against the full outcome space."),
            displayTokens = pick.first,
            options = options,
            correctOptionIds = setOf(correctId)
        )
    }

    private fun buildLogicCourtChoice(stage: StageDefinition, difficulty: Int, rng: Random): PuzzleInstance {
        val cases = listOf(
            Triple(
                listOf("كل نجم ذهبي يضيء", "هذا الرمز نجم ذهبي"),
                "الرمز يضيء حتماً",
                listOf("الرمز لا يضيء", "المعطيات متناقضة", "لا يمكن المعرفة")
            ),
            Triple(
                listOf("أمر أ يفتح الباب", "الباب مغلق الآن"),
                "أمر أ لم يُنفَّذ",
                listOf("أمر أ نُفِّذ بنجاح", "الباب مكسور", "أمر آخر غير مطلوب")
            ),
            Triple(
                listOf("صندوق واحد فقط يحمل المفتاح", "ليس الأول ولا الثالث"),
                "المفتاح في الثاني",
                listOf("في الأول", "في الثالث", "غير موجود")
            )
        )
        val pick = cases[(stage.stageIndex + rng.nextInt(cases.size)) % cases.size]
        val options = (listOf(pick.second) + pick.third)
            .shuffled(rng)
            .mapIndexed { i, v -> PuzzleOption("logic_$i", v) }
        val correctId = options.first { it.label == pick.second }.id
        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.CHOICE_RULE,
            skill = SkillDomain.LOGIC,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("أصدر حكم محكمة المنطق بدون تناقض:", "Deliver the contradiction-free ruling:"),
            lawClue = BiText("اقبل ما يلزم حتماً من المقدمتين فقط", "Accept only what strictly follows from both premises"),
            hintText = BiText("استبعد كل نتيجة تصطدم مع إحدى الجملتين أعلاه.", "Eliminate any option that contradicts either premise."),
            discoveredRuleText = BiText("الاتساق المنطقي يقوم على الاستنتاج الحتمي واستبعاد التناقض.", "Logical consistency relies on necessary inference and removing contradictions."),
            displayTokens = pick.first,
            options = options,
            correctOptionIds = setOf(correctId)
        )
    }

    private fun buildMultiSumPuzzle(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val values = if (ageGroup == AgeGroup.KIDS) {
            listOf(2, 3, 4, 5, 6, 7, 8, 9).shuffled(rng)
        } else {
            val base = listOf(2, 4, 5, 6, 7, 8, 9, 10, 11, 12).shuffled(rng)
            base.take(8)
        }
        val evenOnly = stage.zoneNumber == 8 && difficulty >= 2 && values.count { it % 2 == 0 } >= 3
        val pool = if (evenOnly) values.filter { it % 2 == 0 } else values
        val chosenSubset = pool.take(3.coerceAtMost(pool.size))
        val target = chosenSubset.sum()
        val reqCount = if (difficulty >= 3 && !evenOnly) 3 else 0

        val clue = when {
            evenOnly -> BiText("اختر عقداً زوجية فقط تحقق المجموع $target", "Select ONLY even nodes summing to $target")
            reqCount > 0 -> BiText("اختر $reqCount عقد بالضبط لتحقيق المجموع $target", "Pick exactly $reqCount nodes summing to $target")
            else -> BiText("أكثر من تركيب صحيح! حقق المجموع $target بأي عدد من العقد", "Multiple solutions! Reach $target using any node combination")
        }

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.MULTI_SUM_NODES,
            skill = SkillDomain.CREATIVE,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("وازن عقد الزمن لتحقيق القيمة المطلوبة:", "Balance the time nodes to achieve the exact equilibrium:"),
            lawClue = clue,
            hintText = BiText("توجد عدة حلول صحيحة! جرّب البدء بالعقدة الأكبر (${chosenSubset.maxOrNull()}).", "Multiple paths work! Try starting with node ${chosenSubset.maxOrNull()}."),
            discoveredRuleText = BiText("حلول متعددة تصل إلى توازن واحد متى احترمت الشرط الرياضي.", "Many creative combinations can satisfy a single mathematical equilibrium."),
            isMultiSolution = true,
            nodeValues = values,
            targetSum = target,
            requiredNodeCount = reqCount,
            requireAllEvenOrOdd = if (evenOnly) "EVEN" else null
        )
    }

    private fun buildMirrorPuzzle(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val rows = 4
        val cols = 4
        val axis = if (stage.stageIndex % 2 == 0 && difficulty >= 2) "HORIZONTAL" else "VERTICAL"
        val seedCount = when {
            ageGroup == AgeGroup.KIDS -> 3
            difficulty <= 2 -> 4
            else -> 5
        }
        val candidates = if (axis == "VERTICAL") {
            listOf(0, 1, 4, 5, 8, 9, 12, 13)
        } else {
            listOf(0, 1, 2, 3, 4, 5, 6, 7)
        }
        val seed = candidates.shuffled(rng).take(seedCount).toSet()
        val target = PuzzleVerifier.computeMirrorCells(seed, rows, cols, axis)

        val axisName = if (axis == "VERTICAL") {
            BiText("عمودي (يمين ↔ يسار)", "Vertical (Left ↔ Right)")
        } else {
            BiText("أفقي (أعلى ↔ أسفل)", "Horizontal (Top ↔ Bottom)")
        }

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.MIRROR_MATRIX,
            skill = SkillDomain.SPATIAL,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("أكمل الانعكاس الدقيق للنجوم البنفسجية حول المحور:", "Construct the exact mirror reflection across the glowing axis:"),
            lawClue = BiText("محور الانعكاس: ${axisName.ar}", "Reflection Axis: ${axisName.en}"),
            hintText = BiText("المسافة بين كل خلية متوهجة والمحور تساوي مسافة صورتها تماماً.", "Each reflected star sits the same distance from the center axis."),
            discoveredRuleText = BiText("التماثل يعكس الإحداثيات بدقة هندسية حول محور واحد.", "Symmetry maps every coordinate with exact geometric balance across an axis."),
            gridRows = rows,
            gridCols = cols,
            seedCells = seed,
            targetCells = target,
            mirrorAxis = axis
        )
    }

    private fun buildMemoryPuzzle(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val rows = 4
        val cols = 4
        val count = when {
            ageGroup == AgeGroup.KIDS || ageGroup == AgeGroup.SENIORS -> 3 + (difficulty / 3)
            else -> (3 + difficulty).coerceIn(4, 7)
        }
        val previewMs = when (ageGroup) {
            AgeGroup.KIDS, AgeGroup.SENIORS -> 3400L
            else -> (2800L - (difficulty * 220L)).coerceAtLeast(1600L)
        }
        val target = (0 until rows * cols).shuffled(rng).take(count).toSet()

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.MEMORY_CONSTELLATION,
            skill = SkillDomain.MEMORY,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("احفظ كوكبة النجوم المضيئة ثم أعد رسمها بدقة:", "Memorize the glowing constellation, then restore it from memory:"),
            lawClue = BiText("عدد النجوم المطلوب تذكرها: $count", "Constellation stars to recall: $count"),
            hintText = BiText("اربط النجوم كأحرف أو مثلثات داخل ذهنك قبل أن تختفي.", "Link the lit nodes into one simple geometric shape in your mind."),
            discoveredRuleText = BiText("تجميع العناصر البصرية في نمط واحد يقوّي ذاكرة الظلال.", "Chunking visual stars into one silhouette strengthens working memory."),
            gridRows = rows,
            gridCols = cols,
            targetCells = target,
            previewDurationMs = previewMs
        )
    }

    private fun buildPathPuzzle(
        stage: StageDefinition,
        difficulty: Int,
        rng: Random
    ): PuzzleInstance {
        val rows = 4
        val cols = 4
        val start = 0
        val end = 15

        // Build a guaranteed open winding path first, then pick safe blockers outside it
        val safePath = mutableSetOf(0)
        var r = 0
        var c = 0
        while (r < rows - 1 || c < cols - 1) {
            val moveRight = when {
                r == rows - 1 -> true
                c == cols - 1 -> false
                else -> rng.nextBoolean()
            }
            if (moveRight) c++ else r++
            safePath.add(r * cols + c)
        }

        val blockerCandidates = (0 until rows * cols).toSet() - safePath
        val blockerCount = (2 + difficulty / 2).coerceIn(2, blockerCandidates.size.coerceAtMost(5))
        val blockers = blockerCandidates.shuffled(rng).take(blockerCount).toSet()

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.PATH_SWITCH_GRID,
            skill = SkillDomain.SPATIAL,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("وصّل تيار الضوء من المصدر الذهبي إلى النواة الزرقاء:", "Route an unbroken light bridge from the Gold Source to the Blue Core:"),
            lawClue = BiText("اضغط لفتح العقد المضيئة وتجاوز الحواجز الداكنة (حلول متعددة!)", "Tap to illuminate conduit tiles around barriers (multi-solution!)"),
            hintText = BiText("اتجه أفقياً أو عمودياً فقط — الوصل القطري لا ينقل التيار.", "Only horizontal or vertical neighbors carry the spark."),
            discoveredRuleText = BiText("المسارات المتعددة تصل الهدف حين تتصل العقد المتجاورة دون انقطاع.", "Connected orthogonal conduits always offer creative routes around obstacles."),
            isMultiSolution = true,
            gridRows = rows,
            gridCols = cols,
            startCell = start,
            endCell = end,
            blockedCells = blockers
        )
    }

    private fun buildRuleShiftPuzzle(
        stage: StageDefinition,
        difficulty: Int,
        ageGroup: AgeGroup,
        rng: Random
    ): PuzzleInstance {
        val base = rng.nextInt(2, 6)
        val p1Tokens = listOf("$base", "${base + 3}", "${base + 6}", "?")
        val p1Ans = "${base + 9}"
        val p1Opts = (listOf(p1Ans, "${base + 8}", "${base + 12}", "${base + 7}"))
            .shuffled(rng)
            .mapIndexed { i, v -> PuzzleOption("rs1_$i", v) }
        val p1Correct = p1Opts.first { it.label == p1Ans }.id

        // Phase 2 shifts the law from +3 addition to ×2 multiplication (or +4 for kids)
        val isKids = ageGroup == AgeGroup.KIDS && difficulty <= 2
        val p2Tokens: List<String>
        val p2Ans: String
        val p2Distractors: List<String>
        val p2Prompt: BiText
        if (isKids) {
            p2Tokens = listOf("2", "4", "6", "?")
            p2Ans = "8"
            p2Distractors = listOf("7", "9", "10")
            p2Prompt = BiText("تحول القانون! الآن تتناقص الخطوة ثم تثبت على الزوجي:", "Rule Shifted! Follow the new even-step pulse:")
        } else {
            val s = 3
            p2Tokens = listOf("$s", "${s * 2}", "${s * 4}", "?")
            p2Ans = "${s * 8}"
            p2Distractors = listOf("${s * 6}", "${s * 4 + 3}", "${s * 10}")
            p2Prompt = BiText("تحول القانون! لم يعد الجمع يحكم الأثير — بل المضاعفة:", "Rule Shifted! Addition has vanished — multiplication rules now:")
        }
        val p2Opts = (listOf(p2Ans) + p2Distractors)
            .shuffled(rng)
            .mapIndexed { i, v -> PuzzleOption("rs2_$i", v) }
        val p2Correct = p2Opts.first { it.label == p2Ans }.id

        return PuzzleInstance(
            id = "p_${stage.stageId}_$difficulty",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.RULE_SHIFT_CHOICE,
            skill = SkillDomain.CREATIVE,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("المرحلة 1/2: اكتشف القانون الأول للعبور:", "Phase 1/2: Uncover the initial law:"),
            lawClue = BiText("راقب كيف يتغير النمط عندما تنتقل إلى المرحلة الثانية", "Stay alert — the governing rule transforms in Phase 2"),
            hintText = BiText("في المرحلة الأولى أضف +3، وفي الثانية قارن النسبة لا الفرق.", "Phase 1 adds +3; Phase 2 shifts from difference to ratio."),
            discoveredRuleText = BiText("المرونة المعرفية هي القدرة على استبدال القانون القديم فور تبدّل الواقع.", "Cognitive flexibility means replacing an old rule the moment evidence shifts."),
            displayTokens = p1Tokens,
            options = p1Opts,
            correctOptionIds = setOf(p1Correct),
            phaseTwoPrompt = p2Prompt,
            phaseTwoTokens = p2Tokens,
            phaseTwoOptions = p2Opts,
            phaseTwoCorrectOptionIds = setOf(p2Correct)
        )
    }

    private fun buildGuaranteedFallback(
        stage: StageDefinition,
        difficulty: Int,
        lawSummary: BiText
    ): PuzzleInstance {
        return PuzzleInstance(
            id = "fallback_${stage.stageId}",
            stageId = stage.stageId,
            zoneNumber = stage.zoneNumber,
            mechanic = PuzzleMechanic.CHOICE_RULE,
            skill = stage.skill,
            difficultyLevel = difficulty,
            title = stage.title,
            prompt = BiText("أكمل النمط التالي:", "Complete the following pattern:"),
            lawClue = BiText("الزيادة الثابتة +2", "Steady step +2"),
            hintText = BiText("أضف 2 إلى العدد 8.", "Add 2 to 8."),
            discoveredRuleText = lawSummary,
            displayTokens = listOf("2", "4", "6", "8", "?"),
            options = listOf(
                PuzzleOption("f1", "10"),
                PuzzleOption("f2", "9"),
                PuzzleOption("f3", "11"),
                PuzzleOption("f4", "12")
            ),
            correctOptionIds = setOf("f1")
        )
    }

    private data class ChoicePack(
        val tokens: List<String>,
        val answer: String,
        val distractors: List<String>,
        val clue: BiText,
        val hint: BiText,
        val rule: BiText
    )
}
