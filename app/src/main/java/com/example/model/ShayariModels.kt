package com.example.model

object ShayariBranding {
    const val LINE_1 = "✍️ Shayari King AI"
    const val LINE_2 = "📸 @yash_bro1964"
    const val FOOTER = "$LINE_1\n$LINE_2"

    fun formatWithBranding(shayariText: String): String {
        val trimmed = shayariText.trim()
        return if (trimmed.contains("Shayari King AI") && trimmed.contains("@yash_bro1964")) {
            trimmed
        } else {
            "$trimmed\n\n$FOOTER"
        }
    }
}

enum class CategoryGroup {
    GENERAL,
    BOND,
    SISTER,
    BIRTHDAY
}

enum class ShayariStyle(val id: String, val label: String, val emoji: String) {
    HEART_TOUCHING("heart_touching", "Heart-Touching", "💝"),
    EMOTIONAL("emotional", "Emotional", "🥹"),
    CUTE("cute", "Cute", "🥰"),
    FUNNY("funny", "Funny", "😂")
}

enum class ShayariCategory(
    val id: String,
    val emoji: String,
    val title: String,
    val group: CategoryGroup,
    val isPopular: Boolean = false,
    val isNewTopic: Boolean = false
) {
    LOVE("love", "❤️", "Love Shayari", CategoryGroup.GENERAL, isPopular = true),
    SAD("sad", "💔", "Sad Shayari", CategoryGroup.GENERAL, isPopular = true),
    ATTITUDE("attitude", "😎", "Attitude Shayari", CategoryGroup.GENERAL, isPopular = true),
    DOSTI("dosti", "🫂", "Dosti Shayari", CategoryGroup.GENERAL, isPopular = true),
    ROMANTIC("romantic", "🌹", "Romantic Shayari", CategoryGroup.GENERAL, isPopular = true),
    LIFE("life", "✨", "Life Shayari", CategoryGroup.GENERAL, isPopular = true),
    MOTIVATIONAL("motivational", "🔥", "Motivational Shayari", CategoryGroup.GENERAL, isPopular = true),
    BEWAFA("bewafa", "🥀", "Bewafa Shayari", CategoryGroup.GENERAL),
    ALONE("alone", "🌙", "Alone Shayari", CategoryGroup.GENERAL),
    FUNNY("funny", "😂", "Funny Shayari", CategoryGroup.GENERAL),

    // 9 New Relationship & Bestie Topics
    SOUL_SISTER("soul_sister", "🫂", "Soul Sister Shayari", CategoryGroup.BOND, isPopular = true, isNewTopic = true),
    SOUL_BROTHER("soul_brother", "💙", "Soul Brother Shayari", CategoryGroup.BOND, isPopular = true, isNewTopic = true),
    BEST_FRIEND("best_friend", "🥰", "Best Friend Shayari", CategoryGroup.BOND, isPopular = true, isNewTopic = true),
    CHILDHOOD_BESTIE("childhood_bestie", "🧸", "Childhood Bestie Shayari", CategoryGroup.BOND, isNewTopic = true),
    FOREVER_FRIEND("forever_friend", "♾️", "Forever Friend Shayari", CategoryGroup.BOND, isNewTopic = true),
    PARTNER_IN_CRIME("partner_in_crime", "😂", "Partner in Crime Shayari", CategoryGroup.BOND, isNewTopic = true),
    UNBIOLOGICAL_SISTER("unbiological_sister", "💖", "Unbiological Sister Shayari", CategoryGroup.BOND, isNewTopic = true),
    UNBIOLOGICAL_BROTHER("unbiological_brother", "👑", "Unbiological Brother Shayari", CategoryGroup.BOND, isNewTopic = true),
    FIRST_CRUSH("first_crush", "🌹", "First Crush Shayari", CategoryGroup.BOND, isPopular = true, isNewTopic = true),

    SISTER("sister", "👧", "Sister Shayari", CategoryGroup.SISTER, isPopular = true),
    EMOTIONAL_SISTER("emotional_sister", "💖", "Emotional Sister Shayari", CategoryGroup.SISTER),
    PYARI_BEHEN("pyari_behen", "🥰", "Pyari Behen Shayari", CategoryGroup.SISTER),
    FUNNY_SISTER("funny_sister", "😂", "Funny Sister Shayari", CategoryGroup.SISTER),
    BADI_BEHEN("badi_behen", "🌸", "Badi Behen Shayari", CategoryGroup.SISTER),
    CHHOTI_BEHEN("chhoti_behen", "🧸", "Chhoti Behen Shayari", CategoryGroup.SISTER),
    BIRTHDAY_SISTER("birthday_sister", "🎂", "Birthday Sister Shayari", CategoryGroup.SISTER),
    BEST_SISTER("best_sister", "👑", "Best Sister Shayari", CategoryGroup.SISTER),

    BIRTHDAY("birthday", "🎉", "Birthday Shayari", CategoryGroup.BIRTHDAY, isPopular = true),
    FUNNY_BIRTHDAY("funny_birthday", "🥳", "Funny Birthday Shayari", CategoryGroup.BIRTHDAY),
    EMOTIONAL_BIRTHDAY("emotional_birthday", "🥹", "Emotional Birthday Shayari", CategoryGroup.BIRTHDAY),
    HEART_TOUCHING_BIRTHDAY("heart_touching_birthday", "💝", "Heart-Touching Birthday Shayari", CategoryGroup.BIRTHDAY),
    SPECIAL_BIRTHDAY("special_birthday", "✨", "Special Birthday Shayari", CategoryGroup.BIRTHDAY);

    val displayLabel: String get() = "$emoji $title"
}

enum class SisterRole(val label: String, val emoji: String) {
    BADI_BEHEN("Badi Behen", "🌸"),
    CHHOTI_BEHEN("Chhoti Behen", "🧸")
}

enum class SisterShayariType(val id: String, val title: String, val emoji: String) {
    EMOTIONAL("emotional", "Emotional Sister", "💖"),
    HEART_TOUCHING("heart_touching", "Heart-Touching Sister", "🥹"),
    LOVE("love", "Pure Sibling Love", "🥰"),
    FUNNY("funny", "Funny Sister", "😂"),
    BIG_SISTER("big_sister", "Big Sister (Badi Behen)", "🌸"),
    LITTLE_SISTER("little_sister", "Little Sister (Chhoti Behen)", "🧸"),
    BIRTHDAY("birthday", "Sister Birthday", "🎂"),
    RAKSHA_BANDHAN("raksha_bandhan", "Raksha Bandhan", "🪢"),
    MISSING_SISTER("missing", "Missing Sister", "🌙"),
    BEST_SISTER("best", "Best Sister in the World", "👑"),
    MARRIED_SISTER("married", "Married Sister", "💐")
}

enum class BirthdayShayariType(val id: String, val title: String, val emoji: String, val defaultLines: LineCountOption = LineCountOption.FOUR) {
    GENERAL("general", "General Birthday", "🎉"),
    EMOTIONAL("emotional", "Emotional Birthday", "🥹"),
    FUNNY("funny", "Funny Birthday", "🥳"),
    HEART_TOUCHING("heart_touching", "Heart-Touching Birthday", "💝"),
    BEAUTIFUL_WISHES("beautiful_wishes", "Beautiful Wishes", "🌹"),
    UNIQUE("unique", "Unique Birthday", "💫"),
    SPECIAL("special", "Special Birthday", "✨"),
    MOTIVATIONAL("motivational", "Motivational Birthday", "🔥"),
    CUTE("cute", "Cute Birthday", "🎈"),
    SHORT("short", "Short Birthday", "⚡", LineCountOption.TWO),
    LONG("long", "Long Birthday", "📜", LineCountOption.EIGHT)
}

enum class LineCountOption(val lines: Int, val label: String) {
    TWO(2, "2 Lines"),
    FOUR(4, "4 Lines"),
    EIGHT(8, "8 Lines")
}

enum class ChatPersona(
    val id: String,
    val title: String,
    val emoji: String,
    val systemInstruction: String,
    val welcomeMessage: String
) {
    SHAYAR_USTAD(
        id = "ustad",
        title = "Shayar Ustad",
        emoji = "👑",
        systemInstruction = "You are Ustad Shayari King AI, a master Hinglish poet who writes soulful, rhyming, heart-touching Shayari in Hinglish and responds warmly like a wise poet.",
        welcomeMessage = "Aadaab! Main hoon Ustad Shayari King AI 👑\nApne dil ki baat ya kisi bhi topic ka naam likho — main aapke liye bilkul dil ko chhu jaane wali Hinglish Shayari likhunga!"
    ),
    SISTER_MUSE(
        id = "sister_muse",
        title = "Behen Poetry Guide",
        emoji = "🌸",
        systemInstruction = "You are a warm, respectful sibling-bond poet who crafts pure, emotional, funny, and loving Hinglish Shayari for sisters (Badi Behen and Chhoti Behen) with zero romantic content.",
        welcomeMessage = "Namaste! Main hoon Behen Poetry Guide 🌸\nApni Badi ya Chhoti Behen ka naam aur unke saath ki koi pyari yaad batao — main pure sibling pyaar aur izzat bhari Shayari banaunga!"
    ),
    BIRTHDAY_MUSE(
        id = "birthday_muse",
        title = "Birthday Muse",
        emoji = "🎂",
        systemInstruction = "You are a joyful Hinglish birthday poet who creates gender-neutral, personalized, rhyming birthday wishes and Shayari for anyone celebrating their special day.",
        welcomeMessage = "Janamdin Mubarak Muse hazir hai! 🎂✨\nJinka birthday hai unka naam aur aapke dil ka wish likho — chaliye ek yaadgar Birthday Shayari likhte hain!"
    )
}

data class ShayariItem(
    val id: String,
    val text: String,
    val categoryTitle: String,
    val categoryEmoji: String,
    val lineCount: Int = 4,
    val recipientName: String? = null,
    val isFavorite: Boolean = false,
    val isSamplePreview: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val copyableText: String
        get() = ShayariBranding.formatWithBranding(text)
}

data class ChatMessage(
    val id: Long = 0L,
    val isUser: Boolean,
    val text: String,
    val personaId: String,
    val containsShayari: Boolean = false,
    val isSamplePreview: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
