package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.CategoryGroup
import com.example.model.ShayariCategory

enum class CelebrationStyle {
    BIRTHDAY_CONFETTI,
    HEARTS_ROMANTIC_SISTER,
    STARLIGHT_SPARKLE
}

data class CategoryVisualIdentity(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accent: Color,
    val celebrationStyle: CelebrationStyle = CelebrationStyle.STARLIGHT_SPARKLE
)

fun ShayariCategory.visualIdentity(): CategoryVisualIdentity = when (this) {
    // Purple for Love
    ShayariCategory.LOVE -> CategoryVisualIdentity(
        gradientStart = CatLoveStart,
        gradientEnd = CatLoveEnd,
        accent = PurpleGlow,
        celebrationStyle = CelebrationStyle.HEARTS_ROMANTIC_SISTER
    )

    // Blue for Sad / Alone / Bewafa
    ShayariCategory.SAD,
    ShayariCategory.ALONE,
    ShayariCategory.BEWAFA -> CategoryVisualIdentity(
        gradientStart = CatSadStart,
        gradientEnd = CatSadEnd,
        accent = SkyBlue
    )

    // Rose / Rose Gold for Romantic & First Crush
    ShayariCategory.ROMANTIC,
    ShayariCategory.FIRST_CRUSH -> CategoryVisualIdentity(
        gradientStart = CatRomanticStart,
        gradientEnd = CatRomanticEnd,
        accent = RoseGold,
        celebrationStyle = CelebrationStyle.HEARTS_ROMANTIC_SISTER
    )

    // Cyan for Friendship & Soul Brother / Bestie Bonds
    ShayariCategory.DOSTI,
    ShayariCategory.BEST_FRIEND,
    ShayariCategory.CHILDHOOD_BESTIE,
    ShayariCategory.FOREVER_FRIEND,
    ShayariCategory.PARTNER_IN_CRIME,
    ShayariCategory.SOUL_BROTHER,
    ShayariCategory.UNBIOLOGICAL_BROTHER -> CategoryVisualIdentity(
        gradientStart = CatFriendStart,
        gradientEnd = CatFriendEnd,
        accent = SoftCyan
    )

    // Pink for Sister, Soul Sister & Unbiological Sister
    ShayariCategory.SISTER,
    ShayariCategory.EMOTIONAL_SISTER,
    ShayariCategory.PYARI_BEHEN,
    ShayariCategory.FUNNY_SISTER,
    ShayariCategory.BADI_BEHEN,
    ShayariCategory.CHHOTI_BEHEN,
    ShayariCategory.BIRTHDAY_SISTER,
    ShayariCategory.BEST_SISTER,
    ShayariCategory.SOUL_SISTER,
    ShayariCategory.UNBIOLOGICAL_SISTER -> CategoryVisualIdentity(
        gradientStart = CatSisterStart,
        gradientEnd = CatSisterEnd,
        accent = SisterAccent,
        celebrationStyle = if (this == ShayariCategory.BIRTHDAY_SISTER) {
            CelebrationStyle.BIRTHDAY_CONFETTI
        } else {
            CelebrationStyle.HEARTS_ROMANTIC_SISTER
        }
    )

    // Golden for Birthday
    ShayariCategory.BIRTHDAY,
    ShayariCategory.FUNNY_BIRTHDAY,
    ShayariCategory.EMOTIONAL_BIRTHDAY,
    ShayariCategory.HEART_TOUCHING_BIRTHDAY,
    ShayariCategory.SPECIAL_BIRTHDAY -> CategoryVisualIdentity(
        gradientStart = CatBirthdayStart,
        gradientEnd = CatBirthdayEnd,
        accent = GoldenGlow,
        celebrationStyle = CelebrationStyle.BIRTHDAY_CONFETTI
    )

    // Orange for Motivational & Warm Vibrant Categories
    ShayariCategory.MOTIVATIONAL -> CategoryVisualIdentity(
        gradientStart = CatMotivationalStart,
        gradientEnd = CatMotivationalEnd,
        accent = Color(0xFFFB923C)
    )

    ShayariCategory.ATTITUDE -> CategoryVisualIdentity(
        gradientStart = ElectricViolet,
        gradientEnd = NeonPink,
        accent = NeonPink
    )

    ShayariCategory.LIFE -> CategoryVisualIdentity(
        gradientStart = RoyalPurple,
        gradientEnd = SoftCyan,
        accent = LavenderGlow
    )

    ShayariCategory.FUNNY -> CategoryVisualIdentity(
        gradientStart = Color(0xFFF59E0B),
        gradientEnd = NeonPink,
        accent = GoldenGlow
    )
}

fun visualAccentForCategoryTitle(title: String): CategoryVisualIdentity {
    val lower = title.lowercase()
    return when {
        "birthday" in lower || "wish" in lower -> CategoryVisualIdentity(
            CatBirthdayStart, CatBirthdayEnd, GoldenGlow, CelebrationStyle.BIRTHDAY_CONFETTI
        )
        "sister" in lower || "behen" in lower || "raksha" in lower -> CategoryVisualIdentity(
            CatSisterStart, CatSisterEnd, SisterAccent, CelebrationStyle.HEARTS_ROMANTIC_SISTER
        )
        "romantic" in lower || "crush" in lower -> CategoryVisualIdentity(
            CatRomanticStart, CatRomanticEnd, RoseGold, CelebrationStyle.HEARTS_ROMANTIC_SISTER
        )
        "love" in lower -> CategoryVisualIdentity(
            CatLoveStart, CatLoveEnd, PurpleGlow, CelebrationStyle.HEARTS_ROMANTIC_SISTER
        )
        "sad" in lower || "alone" in lower || "bewafa" in lower -> CategoryVisualIdentity(
            CatSadStart, CatSadEnd, SkyBlue
        )
        "dosti" in lower || "friend" in lower || "bestie" in lower ||
            "crime" in lower || "brother" in lower -> CategoryVisualIdentity(
            CatFriendStart, CatFriendEnd, SoftCyan
        )
        "motivational" in lower -> CategoryVisualIdentity(
            CatMotivationalStart, CatMotivationalEnd, Color(0xFFFB923C)
        )
        else -> CategoryVisualIdentity(RoyalPurple, NeonPink, PurpleGlow)
    }
}
