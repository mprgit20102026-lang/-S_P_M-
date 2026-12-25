package com.example.domain.catalog

import com.example.core.i18n.BiText
import com.example.domain.model.AchievementDef
import com.example.domain.model.PuzzleMechanic
import com.example.domain.model.SkillDomain
import com.example.domain.model.StageDefinition
import com.example.domain.model.TournamentBracket
import com.example.domain.model.ZoneDefinition

object WorldCatalog {

    val zones: List<ZoneDefinition> = listOf(
        ZoneDefinition(
            number = 1,
            title = BiText("شرارة العقل", "Spark of the Mind"),
            subtitle = BiText("بداية اليقظة واكتشاف التسلسل", "Awakening & Hidden Sequences"),
            storyIntro = BiText(
                "حين صمت مرصد الأثير، بقيت شرارة واحدة تنبض بنمط منتظم. اكتشف كيف تتنفس الأرقام لتعيد إشعالها.",
                "When the Aether Observatory fell silent, a single spark pulsed in rhythm. Discover its law to rekindle the core."
            ),
            lawTitle = BiText("قانون النبض المتزايد", "Law of Growing Pulse"),
            lawSummary = BiText(
                "لا يختبئ النمط في القيمة نفسها، بل في الفرق الذي يربط كل خطوة بما قبلها.",
                "A pattern rarely hides in values alone — it lives in the changing distance between consecutive steps."
            ),
            primarySkill = SkillDomain.PATTERN,
            secondarySkill = SkillDomain.MATH,
            primaryMechanic = PuzzleMechanic.CHOICE_RULE,
            accentHex = 0xFF8B5CF6,
            mapXFraction = 0.22f,
            mapYFraction = 0.08f
        ),
        ZoneDefinition(
            number = 2,
            title = BiText("مدينة المتاهات", "City of Mazes"),
            subtitle = BiText("هندسة المسار والحلول المتعددة", "Spatial Routing & Multi-Paths"),
            storyIntro = BiText(
                "جسور من الضوء المقطوع تربط أحياء المدينة الصامتة. وصل المصدر بالبوابة — قد يوجد أكثر من طريق صحيح!",
                "Broken bridges of light link a quiet city. Route the spark from Source to Core — multiple valid paths may exist!"
            ),
            lawTitle = BiText("قانون التوصيل المفتوح", "Law of Open Conduit"),
            lawSummary = BiText(
                "المشكلة المكانية الذكية نادراً ما تملك طريقاً واحداً؛ التخطيط للخطوة التالية يكشف أقصر اتصال ممكن.",
                "Smart spatial challenges often reward multiple valid routes; looking two steps ahead unlocks clean flow."
            ),
            primarySkill = SkillDomain.SPATIAL,
            secondarySkill = SkillDomain.LOGIC,
            primaryMechanic = PuzzleMechanic.PATH_SWITCH_GRID,
            accentHex = 0xFF00D4FF,
            mapXFraction = 0.72f,
            mapYFraction = 0.14f
        ),
        ZoneDefinition(
            number = 3,
            title = BiText("عالم الانعكاس", "World of Reflection"),
            subtitle = BiText("التماثل والقلب البصري", "Symmetry & Mirror Matrices"),
            storyIntro = BiText(
                "في بحيرة الزجاج الأسود، لا تكتمل النجمة حتى ترى انعكاسها الدقيق على المحور المقابل.",
                "Above the obsidian mirror lake, no constellation stabilizes until its exact reflection awakens."
            ),
            lawTitle = BiText("قانون التناظر المزدوج", "Law of Dual Symmetry"),
            lawSummary = BiText(
                "كل موضع على جانب المحور يقابله ظل متوازن في البُعد المعاكس.",
                "Every illuminated point on one side of an axis demands a mirrored counterweight across the plane."
            ),
            primarySkill = SkillDomain.SPATIAL,
            secondarySkill = SkillDomain.MEMORY,
            primaryMechanic = PuzzleMechanic.MIRROR_MATRIX,
            accentHex = 0xFF38BDF8,
            mapXFraction = 0.30f,
            mapYFraction = 0.22f
        ),
        ZoneDefinition(
            number = 4,
            title = BiText("شفرة الصمت", "Code of Silence"),
            subtitle = BiText("استنتاج الرموز والقواعد المخفية", "Glyph Logic & Cipher Deduction"),
            storyIntro = BiText(
                "النقوش القديمة لا تُقرأ بالصوت بل بالعلاقة بين التكرار والترتيب.",
                "Ancient glyphs do not speak aloud; their meaning emerges from repetition, contrast, and order."
            ),
            lawTitle = BiText("قانون الإشارة الدالة", "Law of Silent Signals"),
            lawSummary = BiText(
                "إذا تكررت النتيجة مع تغيّر الرموز، فالعلاقة مخبأة في البنية لا في الشكل الظاهر.",
                "When outputs repeat under changing symbols, the truth resides in structure rather than surface shape."
            ),
            primarySkill = SkillDomain.LOGIC,
            secondarySkill = SkillDomain.PATTERN,
            primaryMechanic = PuzzleMechanic.CHOICE_RULE,
            accentHex = 0xFFA78BFA,
            mapXFraction = 0.76f,
            mapYFraction = 0.29f
        ),
        ZoneDefinition(
            number = 5,
            title = BiText("الزمن المتشعب", "Branching Time"),
            subtitle = BiText("توازن المسارات والسببية", "Causality & Multi-Solution Balance"),
            storyIntro = BiText(
                "ساعات الأثير لا تمضي في خط واحد. اختر العقد الزمنية التي تحقق التوازن الكامل معاً.",
                "Aether clocks split into parallel branches. Combine nodes whose values restore the exact equilibrium."
            ),
            lawTitle = BiText("قانون التوازن السببي", "Law of Causal Balance"),
            lawSummary = BiText(
                "الاختيارات المستقلة تصنع نتيجة واحدة متزنة حين نختبر مجموعها قبل التثبيت.",
                "Independent choices form a unified equilibrium when we measure their combined consequence first."
            ),
            primarySkill = SkillDomain.MATH,
            secondarySkill = SkillDomain.CREATIVE,
            primaryMechanic = PuzzleMechanic.MULTI_SUM_NODES,
            accentHex = 0xFFF5B942,
            mapXFraction = 0.24f,
            mapYFraction = 0.37f
        ),
        ZoneDefinition(
            number = 6,
            title = BiText("مختبر الاحتمالات", "Probability Lab"),
            subtitle = BiText("النسب والتوقع الذكي", "Odds, Ratios & Smart Forecasting"),
            storyIntro = BiText(
                "داخل كرات البلور الشفاف، لا تحكم المصادفة العمياء — بل النسبة الدقيقة بين الاحتمالات.",
                "Inside crystal spheres, outcomes are shaped not by blind luck but by exact ratios of possibility."
            ),
            lawTitle = BiText("قانون الأرجحية المقاسة", "Law of Measured Odds"),
            lawSummary = BiText(
                "المقارنة بين الحالات الممكنة والحالات المطلوبة تكشف القرار الأكثر حكمة دائماً.",
                "Comparing favorable states against total possibilities illuminates the wisest decision every time."
            ),
            primarySkill = SkillDomain.MATH,
            secondarySkill = SkillDomain.LOGIC,
            primaryMechanic = PuzzleMechanic.CHOICE_RULE,
            accentHex = 0xFF00D4FF,
            mapXFraction = 0.70f,
            mapYFraction = 0.45f
        ),
        ZoneDefinition(
            number = 7,
            title = BiText("ذاكرة الظلال", "Memory of Shadows"),
            subtitle = BiText("الاسترجاع البصري المتكيف", "Adaptive Constellation Recall"),
            storyIntro = BiText(
                "تومض النجوم للحظة ثم تنطفئ في العتمة. احتفظ بخريطتها الهندسية في ذهنك ثم أحيِها من جديد.",
                "Stars flare briefly then fade into shadow. Hold their geometric constellation in mind and rekindle them."
            ),
            lawTitle = BiText("قانون الأثر الباقي", "Law of Residual Trace"),
            lawSummary = BiText(
                "تجميع النقاط المتفرقة في شكل هندسي واحد يضاعف قدرة الذاكرة العاملة.",
                "Grouping scattered points into one geometric shape dramatically expands working memory clarity."
            ),
            primarySkill = SkillDomain.MEMORY,
            secondarySkill = SkillDomain.SPATIAL,
            primaryMechanic = PuzzleMechanic.MEMORY_CONSTELLATION,
            accentHex = 0xFF8B5CF6,
            mapXFraction = 0.28f,
            mapYFraction = 0.53f
        ),
        ZoneDefinition(
            number = 8,
            title = BiText("المملكة المخفية", "Hidden Kingdom"),
            subtitle = BiText("التفكير الجانبي والمرونة", "Lateral Insight & Hidden Constraints"),
            storyIntro = BiText(
                "أبواب المملكة لا تُفتح بالقوة، بل باكتشاف التركيب غير المتوقع الذي يحترم الشرط السري.",
                "The Kingdom gates ignore brute force; they open only to creative combinations obeying a hidden constraint."
            ),
            lawTitle = BiText("قانون الزاوية الخفية", "Law of the Hidden Angle"),
            lawSummary = BiText(
                "عندما يتوقف الحل المباشر، فإن تغيير طريقة النظر إلى القيود يفتح حلولاً بديلة ذكية.",
                "When the obvious answer stalls, reframing the constraints reveals elegant alternative solutions."
            ),
            primarySkill = SkillDomain.CREATIVE,
            secondarySkill = SkillDomain.MATH,
            primaryMechanic = PuzzleMechanic.MULTI_SUM_NODES,
            accentHex = 0xFFFFD875,
            mapXFraction = 0.74f,
            mapYFraction = 0.61f
        ),
        ZoneDefinition(
            number = 9,
            title = BiText("العقل الجماعي", "Collective Mind"),
            subtitle = BiText("التكامل وتنسيق الشبكة", "Consensus & Network Harmony"),
            storyIntro = BiText(
                "العقد المضيئة هنا لا تعمل منفردة؛ يجب أن يمر تيار الفهم متصلاً دون انقطاع لتتحد الشبكة.",
                "No node thinks alone here. Weave one unbroken current across the chamber so the collective mind resonates."
            ),
            lawTitle = BiText("قانون الترابط الحي", "Law of Living Resonance"),
            lawSummary = BiText(
                "قوة النظام الكامل تنشأ من صحة الروابط بين أجزائه لا من عزلة أي عنصر.",
                "The strength of an intelligent system emerges from coherent links between its parts."
            ),
            primarySkill = SkillDomain.SPATIAL,
            secondarySkill = SkillDomain.CREATIVE,
            primaryMechanic = PuzzleMechanic.PATH_SWITCH_GRID,
            accentHex = 0xFF34D399,
            mapXFraction = 0.25f,
            mapYFraction = 0.69f
        ),
        ZoneDefinition(
            number = 10,
            title = BiText("محكمة المنطق", "Court of Logic"),
            subtitle = BiText("البرهان ونفي التناقض", "Proof, Truth & Contradiction"),
            storyIntro = BiText(
                "أمام منصة الميزان الذهبي، لا تنجو سوى العبارة المتسقة منطقياً دون أي تناقض.",
                "Before the golden scales, only the statement free of contradiction survives examination."
            ),
            lawTitle = BiText("قانون عدم التناقض", "Law of Consistency"),
            lawSummary = BiText(
                "استبعاد الفرضيات المستحيلة هو أسرع طريق للوصول إلى الحقيقة الوحيدة المبرهنة.",
                "Eliminating impossible assumptions systematically leaves only the proven truth standing."
            ),
            primarySkill = SkillDomain.LOGIC,
            secondarySkill = SkillDomain.MATH,
            primaryMechanic = PuzzleMechanic.CHOICE_RULE,
            accentHex = 0xFFF5B942,
            mapXFraction = 0.72f,
            mapYFraction = 0.77f
        ),
        ZoneDefinition(
            number = 11,
            title = BiText("ما وراء القواعد", "Beyond the Rules"),
            subtitle = BiText("قوانين تتحول أثناء اللعب", "Meta-Rules That Shift Mid-Stage"),
            storyIntro = BiText(
                "هنا لا يثبت القانون طويلاً! ما إن تفهم القاعدة الأولى حتى ينعطف الأثير إلى قاعدة أرقى.",
                "Here no law stands still. The moment you master Phase One, the Aether shifts into a higher rule!"
            ),
            lawTitle = BiText("قانون التحول الواعي", "Law of Conscious Adaptation"),
            lawSummary = BiText(
                "الذكاء الحقيقي ليس التمسك بالقاعدة القديمة، بل سرعة استيعاب القاعدة الجديدة عندما تتبدل المعطيات.",
                "True intelligence is not clinging to yesterday's rule, but adapting swiftly when the frame shifts."
            ),
            primarySkill = SkillDomain.CREATIVE,
            secondarySkill = SkillDomain.LOGIC,
            primaryMechanic = PuzzleMechanic.RULE_SHIFT_CHOICE,
            accentHex = 0xFFA78BFA,
            mapXFraction = 0.30f,
            mapYFraction = 0.85f
        ),
        ZoneDefinition(
            number = 12,
            title = BiText("العقل الأخير", "The Final Mind"),
            subtitle = BiText("التركيب الكوني للقوانين الإحدى عشرة", "Grand Synthesis of All Laws"),
            storyIntro = BiText(
                "وصلت إلى قلب أثير العقل. اجمع بين الأنماط والانعكاس والذاكرة والتحول لإحياء القانون الأعظم.",
                "You stand inside the Final Mind. Synthesize pattern, reflection, memory, and adaptation to awaken the Master Law."
            ),
            lawTitle = BiText("قانون الوحدة الكلية", "Law of Unified Insight"),
            lawSummary = BiText(
                "كل مهارة عقلية هي مرآة لأخرى؛ حين تتعاون معاً يتحول الغموض إلى وضوح كامل.",
                "Every cognitive skill mirrors the others; united, they transform mystery into lucid understanding."
            ),
            primarySkill = SkillDomain.LOGIC,
            secondarySkill = SkillDomain.CREATIVE,
            primaryMechanic = PuzzleMechanic.RULE_SHIFT_CHOICE,
            accentHex = 0xFFFFD875,
            mapXFraction = 0.50f,
            mapYFraction = 0.94f
        )
    )

    val stages: List<StageDefinition> = zones.flatMap { zone ->
        val altMechanic = when (zone.number % 3) {
            1 -> PuzzleMechanic.MIRROR_MATRIX
            2 -> PuzzleMechanic.MEMORY_CONSTELLATION
            else -> PuzzleMechanic.MULTI_SUM_NODES
        }
        val finalMechanic = when (zone.number) {
            1 -> PuzzleMechanic.MULTI_SUM_NODES
            11, 12 -> PuzzleMechanic.RULE_SHIFT_CHOICE
            else -> if (zone.primaryMechanic == PuzzleMechanic.PATH_SWITCH_GRID) PuzzleMechanic.RULE_SHIFT_CHOICE else PuzzleMechanic.PATH_SWITCH_GRID
        }
        listOf(
            StageDefinition(
                stageId = "z${zone.number}_s1",
                zoneNumber = zone.number,
                stageIndex = 1,
                title = BiText("البوابة الأولى: الإشارة", "Gate I: The Signal"),
                storyRole = BiText("ملاحظة الأثر الأول للقانون داخل ${zone.title.ar}.", "Observe the first trace of the law inside ${zone.title.en}."),
                mechanic = zone.primaryMechanic,
                skill = zone.primarySkill
            ),
            StageDefinition(
                stageId = "z${zone.number}_s2",
                zoneNumber = zone.number,
                stageIndex = 2,
                title = BiText("البوابة الثانية: البرهان", "Gate II: The Proof"),
                storyRole = BiText("اختبار فهمك من زاوية بصرية أو استنتاجية مختلفة.", "Test your intuition from a fresh visual or deductive angle."),
                mechanic = altMechanic,
                skill = zone.secondarySkill
            ),
            StageDefinition(
                stageId = "z${zone.number}_s3",
                zoneNumber = zone.number,
                stageIndex = 3,
                title = BiText("البوابة الثالثة: الإتقان", "Gate III: Mastery"),
                storyRole = BiText("تثبيت قانون ${zone.lawTitle.ar} وإضافته إلى سجل الاكتشافات.", "Seal the ${zone.lawTitle.en} and record it in your Codex."),
                mechanic = finalMechanic,
                skill = zone.primarySkill
            ),
            StageDefinition(
                stageId = "z${zone.number}_adaptive",
                zoneNumber = zone.number,
                stageIndex = 0,
                title = BiText("غرفة التدريب المتكيف", "Adaptive Mastery Chamber"),
                storyRole = BiText("تحدٍ متجدد يُولّد محلياً ويتكيف مع تطور مهاراتك.", "A fresh offline challenge dynamically calibrated to your skill growth."),
                mechanic = zone.primaryMechanic,
                skill = zone.primarySkill,
                isAdaptive = true
            )
        )
    }

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_spark",
            title = BiText("شرارة البداية", "First Spark"),
            description = BiText("أكمل أول مرحلة في أثير العقل", "Complete your first chamber in the Mind Aether"),
            targetCount = 1,
            category = "stages"
        ),
        AchievementDef(
            id = "explorer_6",
            title = BiText("مستكشف المسارات", "Path Explorer"),
            description = BiText("أكمل 6 مراحل عبر المناطق المترابطة", "Complete 6 interconnected chambers"),
            targetCount = 6,
            category = "stages"
        ),
        AchievementDef(
            id = "sage_18",
            title = BiText("حكيم الأثير", "Aether Sage"),
            description = BiText("أكمل 18 مرحلة في القصة الواحدة", "Complete 18 chambers across the story"),
            targetCount = 18,
            category = "stages"
        ),
        AchievementDef(
            id = "final_mind",
            title = BiText("سيد العقل الأخير", "Master of the Final Mind"),
            description = BiText("أكمل جميع المراحل الأساسية (36 مرحلة)", "Complete all 36 main story chambers"),
            targetCount = 36,
            category = "stages"
        ),
        AchievementDef(
            id = "law_finder_3",
            title = BiText("قارئ القوانين", "Law Reader"),
            description = BiText("اكتشف 3 قوانين في سجل الاكتشافات", "Discover 3 Laws in the Codex"),
            targetCount = 3,
            category = "laws"
        ),
        AchievementDef(
            id = "law_finder_12",
            title = BiText("حارس السجل الكامل", "Keeper of All 12 Laws"),
            description = BiText("افتح جميع القوانين الـ 12 الكونية", "Restore all 12 cosmic laws"),
            targetCount = 12,
            category = "laws"
        ),
        AchievementDef(
            id = "star_collector_15",
            title = BiText("بريق الكوكبة", "Constellation Glow"),
            description = BiText("اجمع 15 نجمة فهم", "Earn 15 insight stars"),
            targetCount = 15,
            category = "stars"
        ),
        AchievementDef(
            id = "score_1500",
            title = BiText("فكر متقد", "Radiant Mind"),
            description = BiText("اجمع 1500 نقطة فهم", "Reach 1,500 insight points"),
            targetCount = 1500,
            category = "score"
        ),
        AchievementDef(
            id = "tournament_first",
            title = BiText("بطل الميدان", "Arena Challenger"),
            description = BiText("أكمل بطولة محلية واحدة على الأقل", "Finish at least 1 local mastery trial"),
            targetCount = 1,
            category = "tournament"
        )
    )

    val tournaments: List<TournamentBracket> = listOf(
        TournamentBracket(
            id = "trial_spark",
            title = BiText("بطولة شرارة الأنماط", "Spark Pattern Trial"),
            subtitle = BiText("3 جولات متتالية في المناطق 1 إلى 4", "3 escalating rounds across Zones 1–4"),
            rounds = 3,
            difficultyFloor = 1,
            zones = listOf(1, 2, 3, 4)
        ),
        TournamentBracket(
            id = "trial_time",
            title = BiText("كأس الزمن والاحتمال", "Time & Odds Cup"),
            subtitle = BiText("4 جولات في التوازن الرياضي والذاكرة", "4 rounds of balance math and recall"),
            rounds = 4,
            difficultyFloor = 2,
            zones = listOf(5, 6, 7, 8)
        ),
        TournamentBracket(
            id = "trial_court",
            title = BiText("ميدان محكمة المنطق", "Court of Logic Open"),
            subtitle = BiText("5 جولات تختبر التحول والبرهان المتقدم", "5 rounds of shifting rules & deduction"),
            rounds = 5,
            difficultyFloor = 3,
            zones = listOf(9, 10, 11, 12)
        ),
        TournamentBracket(
            id = "trial_grand",
            title = BiText("البطولة الكبرى للأثير", "Grand Aether Championship"),
            subtitle = BiText("6 جولات شاملة لجميع مهارات العقل", "6 comprehensive rounds spanning all skills"),
            rounds = 6,
            difficultyFloor = 3,
            zones = (1..12).toList()
        )
    )

    fun zoneByNumber(number: Int): ZoneDefinition = zones.firstOrNull { it.number == number } ?: zones.first()

    fun stagesForZone(zoneNumber: Int): List<StageDefinition> = stages.filter { it.zoneNumber == zoneNumber }

    fun stageById(stageId: String): StageDefinition? = stages.firstOrNull { it.stageId == stageId }

    fun nextMainStageId(currentStageId: String): String? {
        val mainStages = stages.filter { !it.isAdaptive }
        val index = mainStages.indexOfFirst { it.stageId == currentStageId }
        return if (index in 0 until mainStages.lastIndex) mainStages[index + 1].stageId else null
    }
}
