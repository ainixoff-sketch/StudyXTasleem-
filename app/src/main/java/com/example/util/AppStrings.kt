package com.example.util

/**
 * Supported UI & learning languages in StudyXTasleem.
 */
object AppLanguage {
    const val ENGLISH = "English"
    const val HINDI = "Hindi"
    const val BILINGUAL = "Hindi + English"

    val all = listOf(ENGLISH, HINDI, BILINGUAL)

    fun normalize(raw: String?): String = when (raw?.trim()) {
        HINDI -> HINDI
        BILINGUAL, "Hinglish" -> BILINGUAL
        else -> ENGLISH
    }

    fun toStudyMedium(lang: String): String = when (normalize(lang)) {
        HINDI -> "Hindi"
        else -> "English"
    }

    fun toAiTutorLanguage(lang: String): String = when (normalize(lang)) {
        HINDI -> "Hindi"
        BILINGUAL -> "Hinglish"
        else -> "English"
    }
}

/**
 * Lightweight multilingual string bundle supporting English, Hindi, and Hindi + English.
 */
data class LocalizedStrings(
    val tagline: String,
    val navHome: String,
    val navSubjects: String,
    val navProgress: String,
    val navAi: String,
    val navQuiz: String,
    val navProfile: String,
    val quickAccess: String,
    val seeAll: String,
    val studyNotes: String,
    val videoClasses: String,
    val mcqQuiz: String,
    val examPrep: String,
    val yourStudyProgress: String,
    val viewDetails: String,
    val usefulFeatures: String,
    val more: String,
    val simpleMode: String,
    val advancedMode: String,
    val searchPlaceholder: String,
    val onboardingTitle: String,
    val onboardingSubtitle: String,
    val chooseLanguage: String,
    val chooseMode: String,
    val startLearning: String,
    val continueLearning: String,
    val dailyStudyGoal: String,
    val upcomingTasks: String,
    val askGurujiAi: String,
    val settingsTitle: String,
    val interfaceModeLabel: String,
    val appLanguageLabel: String,
    val darkModeLabel: String,
    val dailyGoalLabel: String,
    val dailyReminderLabel: String
)

object AppStrings {
    fun forLanguage(language: String): LocalizedStrings = when (AppLanguage.normalize(language)) {
        AppLanguage.HINDI -> LocalizedStrings(
            tagline = "स्मार्ट पढ़ाई • आगे बढ़ो • लक्ष्य पाओ",
            navHome = "होम",
            navSubjects = "पढ़ाई",
            navProgress = "प्रगति",
            navAi = "AI टीचर",
            navQuiz = "क्विज़",
            navProfile = "प्रोफ़ाइल",
            quickAccess = "त्वरित पहुँच",
            seeAll = "सभी देखें",
            studyNotes = "स्टडी नोट्स",
            videoClasses = "वीडियो क्लास",
            mcqQuiz = "MCQ क्विज़",
            examPrep = "परीक्षा तैयारी",
            yourStudyProgress = "आपकी पढ़ाई की प्रगति",
            viewDetails = "विवरण देखें",
            usefulFeatures = "उपयोगी फीचर्स",
            more = "और देखें",
            simpleMode = "सिंपल मोड",
            advancedMode = "एडवांस्ड मोड",
            searchPlaceholder = "अध्याय, नोट्स, वीडियो, क्विज़ खोजें...",
            onboardingTitle = "StudyXTasleem में स्वागत है!",
            onboardingSubtitle = "अपनी पसंद की भाषा और इंटरफ़ेस मोड चुनें (सेटिंग्स से कभी भी बदल सकते हैं)।",
            chooseLanguage = "भाषा चुनें",
            chooseMode = "इंटरफ़ेस मोड चुनें",
            startLearning = "पढ़ाई शुरू करें",
            continueLearning = "पढ़ाई जारी रखें",
            dailyStudyGoal = "दैनिक अध्ययन लक्ष्य",
            upcomingTasks = "आगामी कार्य",
            askGurujiAi = "गुरुजी AI से पूछें",
            settingsTitle = "StudyXTasleem सेटिंग्स",
            interfaceModeLabel = "इंटरफ़ेस मोड",
            appLanguageLabel = "ऐप की भाषा",
            darkModeLabel = "डार्क मोड थीम",
            dailyGoalLabel = "दैनिक लक्ष्य (मिनट)",
            dailyReminderLabel = "दैनिक स्टडी रिमाइंडर (शाम 6:00)"
        )

        AppLanguage.BILINGUAL -> LocalizedStrings(
            tagline = "Study Smart • Grow Smart • Achieve More",
            navHome = "Home",
            navSubjects = "Study",
            navProgress = "Progress",
            navAi = "AI गुरुजी",
            navQuiz = "Quiz",
            navProfile = "Profile",
            quickAccess = "Quick Access • त्वरित पहुँच",
            seeAll = "See All",
            studyNotes = "Notes • नोट्स",
            videoClasses = "Videos • क्लास",
            mcqQuiz = "MCQ Quiz",
            examPrep = "Exam Prep",
            yourStudyProgress = "Study Progress • प्रगति",
            viewDetails = "View Details",
            usefulFeatures = "Useful Features • उपयोगी टूल्स",
            more = "More",
            simpleMode = "Simple • सरल",
            advancedMode = "Advanced • प्रो",
            searchPlaceholder = "Search chapters, notes, videos / खोजें...",
            onboardingTitle = "Welcome to StudyXTasleem!",
            onboardingSubtitle = "Choose your preferred language & mode / अपनी भाषा और मोड चुनें।",
            chooseLanguage = "Language / भाषा चुनें",
            chooseMode = "Interface Mode / मोड चुनें",
            startLearning = "Start Learning • शुरू करें",
            continueLearning = "Continue Learning • जारी रखें",
            dailyStudyGoal = "Daily Goal • दैनिक लक्ष्य",
            upcomingTasks = "Upcoming Tasks • आगामी कार्य",
            askGurujiAi = "Ask Guruji AI • पूछें",
            settingsTitle = "App Settings • सेटिंग्स",
            interfaceModeLabel = "Interface Mode • मोड",
            appLanguageLabel = "App Language • भाषा",
            darkModeLabel = "Dark Mode • डार्क थीम",
            dailyGoalLabel = "Daily Goal / दैनिक लक्ष्य (Min)",
            dailyReminderLabel = "Daily Reminder • रिमाइंडर (6:00 PM)"
        )

        else -> LocalizedStrings(
            tagline = "Study Smart • Grow Smart • Achieve More",
            navHome = "Home",
            navSubjects = "Study",
            navProgress = "Progress",
            navAi = "AI Tutor",
            navQuiz = "Quiz",
            navProfile = "Profile",
            quickAccess = "Quick Access",
            seeAll = "See All",
            studyNotes = "Study Notes",
            videoClasses = "Video Classes",
            mcqQuiz = "MCQ Quiz",
            examPrep = "Exam Prep",
            yourStudyProgress = "Your Study Progress",
            viewDetails = "View Details",
            usefulFeatures = "Useful Features",
            more = "More",
            simpleMode = "Simple Mode",
            advancedMode = "Advanced Mode",
            searchPlaceholder = "Search chapters, notes, videos, tools...",
            onboardingTitle = "Welcome to StudyXTasleem!",
            onboardingSubtitle = "Pick your preferred language and learning mode. You can switch anytime in Profile & Settings.",
            chooseLanguage = "Select Language",
            chooseMode = "Select Interface Mode",
            startLearning = "Start Learning",
            continueLearning = "Continue Learning",
            dailyStudyGoal = "Daily Study Goal",
            upcomingTasks = "Upcoming Study Tasks",
            askGurujiAi = "Ask Guruji AI",
            settingsTitle = "StudyXTasleem App Settings",
            interfaceModeLabel = "Interface Mode",
            appLanguageLabel = "App Language",
            darkModeLabel = "Dark Mode Theme",
            dailyGoalLabel = "Daily Study Goal (Minutes)",
            dailyReminderLabel = "Daily Study Reminder (6:00 PM)"
        )
    }
}
