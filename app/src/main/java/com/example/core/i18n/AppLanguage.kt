package com.example.core.i18n

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    ARABIC("ar", true),
    ENGLISH("en", false)
}

/**
 * Helper for clean inline bilingual text selection inside Compose & domain models.
 */
data class BiText(val ar: String, val en: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.ARABIC) ar else en
}

/**
 * Centralized bilingual strings for all 15 screens of SMART PLAY MAHN.
 */
object Strings {
    val appTitle = BiText("SMART PLAY MAHN", "SMART PLAY MAHN")
    val appSubtitle = BiText("رحلة اكتشاف قوانين العقل", "Journey to Discover the Laws of Mind")
    val worldName = BiText("أثير العقل", "The Mind Aether")
    val heroTagline = BiText(
        "عالم واحد • قصة مترابطة • 12 قانوناً مخفياً تنتظر استنتاجك",
        "One World • One Story • 12 Hidden Laws Await Your Deduction"
    )

    // Splash & Auth
    val enterWorld = BiText("ابدأ الرحلة", "Begin Journey")
    val authTitle = BiText("هوية الباحث", "Seeker Identity")
    val authSubtitle = BiText(
        "أنشئ ملفاً محلياً لحفظ اكتشافاتك دون إنترنت، أو ادخل كضيف فوراً.",
        "Create a local offline profile to keep your discoveries, or continue as guest."
    )
    val playerNameLabel = BiText("اسم الباحث", "Seeker Name")
    val emailOrHandleLabel = BiText("معرّف اختياري (محلي فقط)", "Optional Handle (Local Only)")
    val createOrLogin = BiText("دخول وحفظ الملف", "Enter & Save Profile")
    val continueGuest = BiText("اللعب كضيف", "Play as Guest")
    val guestName = BiText("ضيف العقل", "Mind Guest")
    val offlineBadge = BiText("يعمل 100% دون إنترنت", "100% Offline Ready")

    // Age group
    val ageTitle = BiText("اختر فئتك العمرية", "Choose Your Age Group")
    val ageSubtitle = BiText(
        "يقوم نظام الذكاء المتكيف بضبط التحديات والإيقاع لتناسب مستواك دون ضغط.",
        "Our adaptive engine calibrates puzzle complexity and pacing calmly for you."
    )
    val continueBtn = BiText("متابعة", "Continue")
    val confirmBtn = BiText("تأكيد", "Confirm")

    // Bottom Navigation & Tabs
    val navHome = BiText("الرئيسية", "Home")
    val navMap = BiText("الخريطة", "World")
    val navCodex = BiText("الاكتشافات", "Codex")
    val navCompete = BiText("الميدان", "Arena")
    val navProfile = BiText("ملفي", "Profile")

    // Home Hub
    val welcomeBack = BiText("أهلاً بعودتك،", "Welcome back,")
    val continueJourney = BiText("مواصلة الرحلة", "Continue Journey")
    val dailyCalmChallenge = BiText("تحدي التأمل اليومي", "Daily Mind Insight")
    val adaptiveStatus = BiText("تحليل الذكاء المتكيف", "Adaptive Intelligence")
    val quickActions = BiText("أبواب الأثير", "Aether Gateways")
    val zonesRestored = BiText("مناطق مفتوحة", "Zones Open")
    val lawsFound = BiText("قوانين مكتشفة", "Laws Found")
    val totalScore = BiText("نقاط الفهم", "Insight Points")
    val streakCalm = BiText("أيام الاستمرار", "Calm Days")
    val healthyTip = BiText(
        "لعب هادئ ومتزن: خذ استراحة قصيرة كل 20 دقيقة لصفاء التفكير.",
        "Mindful Play: take a short break every 20 minutes for sharper thinking."
    )

    // World Map & Stages
    val mapTitle = BiText("خريطة أثير العقل", "Map of the Mind Aether")
    val mapSubtitle = BiText("12 منطقة مترابطة تشكل قانوناً كونياً واحداً", "12 interconnected zones forming one cosmic law")
    val lockedZone = BiText("أكمل مرحلة واحدة من المنطقة السابقة لفتحها", "Complete 1 stage in the previous zone to unlock")
    val stagesTitle = BiText("مراحل المنطقة", "Zone Chambers")
    val hiddenLaw = BiText("القانون الخفي", "Hidden Law")
    val adaptiveChamber = BiText("غرفة التدريب المتكيف", "Adaptive Mastery Chamber")
    val adaptiveChamberDesc = BiText(
        "لغز جديد يُولَّد ويتحقق منه محلياً حسب مهاراتك الحالية.",
        "A fresh puzzle generated & mathematically verified for your skill profile."
    )
    val startStage = BiText("ادخل المرحلة", "Enter Chamber")
    val replayStage = BiText("إعادة التحدي", "Replay")
    val starsEarned = BiText("النجوم", "Stars")

    // Gameplay
    val discoverLawPrompt = BiText("اكتشف القاعدة", "Discover the Rule")
    val submitProof = BiText("تحقق من الحل", "Verify Proof")
    val clearSelection = BiText("مسح", "Clear")
    val hintBtn = BiText("تلميح ذكي", "Smart Hint")
    val observePrompt = BiText("راقب النمط ثم أعد بناءه", "Observe the constellation, then recall it")
    val memoryStart = BiText("إظهار الكوكبة", "Reveal Constellation")
    val memoryPhaseShow = BiText("احفظ النجوم المضيئة...", "Memorize glowing nodes...")
    val memoryPhaseRecall = BiText("اضغط على النجوم نفسها الآن", "Tap the exact same nodes now")
    val targetSumLabel = BiText("المجموع المطلوب:", "Target Sum:")
    val currentSumLabel = BiText("مجموعك الحالي:", "Current Sum:")
    val multiSolutionNote = BiText("لغز متعدد الحلول: أي تركيب يحقق الشرط يُعد صحيحاً!", "Multi-solution: any valid combination wins!")
    val ruleShiftBanner = BiText("تنبيه: تحول القانون داخل المرحلة!", "Alert: The rule shifted mid-stage!")
    val attemptsLeft = BiText("المحاولات", "Attempts")
    val backToZone = BiText("عودة للمنطقة", "Back to Zone")
    val exitConfirmTitle = BiText("مغادرة المرحلة؟", "Leave Chamber?")
    val exitConfirmBody = BiText("سيُحفظ تقدمك العام، ولن تخسر أي نقاط سابقة.", "Your overall progress stays safely saved.")
    val leaveBtn = BiText("مغادرة", "Leave")
    val stayBtn = BiText("البقاء", "Stay")
    val wrongFeedback = BiText("ليست القاعدة الصحيحة بعد — راجع العلاقة بين العناصر.", "Not the exact rule yet — inspect how the nodes relate.")
    val rightFeedback = BiText("إثبات صحيح! تم إحياء نبضة من القانون.", "Proof verified! A pulse of the Law awakens.")

    // Results
    val resultVictory = BiText("تم اكتشاف القانون بنجاح!", "Law Discovered!")
    val resultRetry = BiText("محاولة قيّمة — الفهم ينمو بالتجربة", "Valuable Insight — Mastery Grows")
    val scoreEarned = BiText("نقاط الفهم المكتسبة", "Insight Earned")
    val accuracyLabel = BiText("الدقة", "Accuracy")
    val hintsUsedLabel = BiText("التلميحات", "Hints")
    val adaptiveFeedbackTitle = BiText("قراءة النظام المتكيف", "Adaptive Engine Reading")
    val nextStageBtn = BiText("المرحلة التالية", "Next Chamber")
    val retryBtn = BiText("أعد المحاولة", "Try Again")
    val openCodexBtn = BiText("عرض السجل", "Open Codex")
    val returnMapBtn = BiText("خريطة العالم", "World Map")

    // Codex
    val codexTitle = BiText("سجل الاكتشافات", "Discovery Codex")
    val codexSubtitle = BiText("القوانين التي استعدتها عبر رحلتك في أثير العقل", "The Laws you restored across the Mind Aether")
    val searchCodex = BiText("ابحث في القوانين...", "Search laws...")
    val filterAll = BiText("الكل", "All")
    val filterUnlocked = BiText("مكتشف", "Discovered")
    val filterLocked = BiText("غامض", "Hidden")
    val emptyCodex = BiText("لا توجد قوانين مطابقة لبحثك حالياً.", "No laws match your current filter.")

    // Achievements
    val achievementsTitle = BiText("الإنجازات", "Achievements")
    val achievementsSubtitle = BiText("شواهد الفهم والاكتشاف المستمر", "Milestones of understanding and discovery")
    val unlockedLabel = BiText("مفتوح", "Unlocked")

    // Tournaments
    val tournamentsTitle = BiText("البطولات المحلية", "Local Mastery Trials")
    val tournamentsSubtitle = BiText(
        "بطولات ذكاء متدرجة تعمل دون إنترنت مع سجل أفضل أداء شخصي.",
        "Offline escalating intelligence brackets with local personal best tracking."
    )
    val startTrialBtn = BiText("ابدأ البطولة", "Start Trial")
    val bestScoreLabel = BiText("أفضل نتيجة", "Best Score")
    val trialProgress = BiText("الجولة", "Round")

    // Multiplayer (Local Pass-and-Play Duel)
    val multiplayerTitle = BiText("المواجهة الثنائية المحلية", "Local Mind Duel")
    val multiplayerSubtitle = BiText(
        "لاعبان على نفس الجهاز — تبادلا الأدوار لاكتشاف القانون في 5 جولات!",
        "Two players on one device — take turns discovering the rule across 5 rounds!"
    )
    val playerOneName = BiText("اللاعب الأول", "Player One")
    val playerTwoName = BiText("اللاعب الثاني", "Player Two")
    val startDuelBtn = BiText("ابدأ المواجهة", "Start Duel")
    val duelTurnOf = BiText("دور:", "Turn:")
    val duelWinner = BiText("الفائز بالمواجهة:", "Duel Winner:")
    val duelDraw = BiText("تعادل متوازن في الفهم!", "A Balanced Draw of Minds!")
    val rematchBtn = BiText("مواجهة جديدة", "New Duel")

    // Profile
    val profileTitle = BiText("الملف الشخصي", "Seeker Profile")
    val editName = BiText("تعديل الاسم", "Edit Name")
    val changeAgeGroup = BiText("تغيير الفئة العمرية", "Change Age Group")
    val skillMatrix = BiText("مصفوفة المهارات العقلية", "Cognitive Skill Matrix")
    val switchProfile = BiText("تبديل الحساب / خروج", "Switch Profile / Sign Out")
    val saveBtn = BiText("حفظ", "Save")
    val cancelBtn = BiText("إلغاء", "Cancel")

    // Settings
    val settingsTitle = BiText("الإعدادات", "Settings")
    val languageSetting = BiText("اللغة والاتجاه", "Language & Direction")
    val soundSetting = BiText("المؤثرات الصوتية", "Sound Effects")
    val hapticSetting = BiText("الاهتزاز التفاعلي", "Tactile Haptics")
    val highContrastSetting = BiText("تباين عالٍ للوضوح", "High Contrast Mode")
    val largeTextSetting = BiText("خط مكبّر مريح", "Comfort Large Text")
    val calmReminderSetting = BiText("تذكير اللعب المتزن", "Mindful Break Reminder")
    val resetProgress = BiText("إعادة ضبط التقدم", "Reset All Progress")
    val resetConfirmTitle = BiText("تأكيد إعادة الضبط", "Confirm Reset")
    val resetConfirmBody = BiText("سيتم مسح جميع المراحل والنقاط والاكتشافات المحفوظة محلياً.", "This will erase all locally saved stages, scores, and discoveries.")
    val aboutGameNav = BiText("عن اللعبة والمطور", "About Game & Developer")

    // About
    val aboutTitle = BiText("عن SMART PLAY MAHN", "About SMART PLAY MAHN")
    val aboutMission = BiText(
        "لعبة ذكاء واكتشاف أصلية مبنية بالكامل باستخدام Kotlin وJetpack Compose وRoom وDataStore للعمل دون إنترنت.",
        "An original intelligence & rule-discovery game built natively with Kotlin, Jetpack Compose, Room, and DataStore for 100% offline play."
    )
    val differentiationTitle = BiText("فلسفة التصميم وتميّز الفكرة", "Design Philosophy & Originality")
    val differentiationBody = BiText(
        "بدلاً من تقديم تجميعة ألعاب مكررة أو اختبارات حفظ سريعة، تدمج SMART PLAY MAHN بين الاستنتاج البصري وتغيّر القوانين في عالم قصصي واحد مترابط (أثير العقل)، مستفيدة من تحليل ألعاب الألغاز الاستنتاجية الكلاسيكية لتقديم نظام (اكتشاف القاعدة) متكيف حسب العمر دون مؤقتات خانقة أو أساليب إدمانية.",
        "Rather than cloning a minigame collection or stressful quiz app, SMART PLAY MAHN unifies visual deduction, shifting rules, and multi-solution reasoning inside one interconnected story world (The Mind Aether), calibrated calmly for every age group without manipulative streaks or timers."
    )
    val githubTitle = BiText("البناء التلقائي عبر GitHub Actions", "Automated GitHub Actions Build")
    val githubBody = BiText(
        "يحتوي المشروع على ملف .github/workflows/build-apk.yml الذي يبني ملف APK تلقائياً عند رفع الكود إلى GitHub، دون تخزين أي كلمات مرور أو مفاتيح سرية داخل المستودع.",
        "This project includes .github/workflows/build-apk.yml to automatically compile a downloadable APK on every push to GitHub, with zero secrets hardcoded in the repository."
    )
    val privacyTitle = BiText("الخصوصية والعمل دون إنترنت", "Privacy & Offline Promise")
    val privacyBody = BiText(
        "تُحفظ جميع البيانات محلياً على جهازك فقط عبر Room وDataStore، ولا يتطلب اللعب الأساسي أي اتصال بالإنترنت أو خوادم خارجية.",
        "All player progress is saved strictly locally on your device via Room and DataStore. Core gameplay requires zero internet connection or external servers."
    )
}
