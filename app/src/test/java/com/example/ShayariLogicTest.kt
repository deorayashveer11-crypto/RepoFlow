package com.example

import com.example.data.ai.PlaceholderAiRepository
import com.example.model.BirthdayShayariType
import com.example.model.CategoryGroup
import com.example.model.ChatPersona
import com.example.model.LineCountOption
import com.example.model.ShayariBranding
import com.example.model.ShayariCategory
import com.example.model.ShayariStyle
import com.example.model.SisterRole
import com.example.model.SisterShayariType
import com.example.util.NetworkUtils
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShayariLogicTest {

    @Test
    fun all32Categories_generateBrandedShayari() = runTest {
        val repo = PlaceholderAiRepository()
        assertEquals(32, ShayariCategory.entries.size)

        val bondCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.BOND }
        assertEquals(9, bondCategories.size)

        ShayariCategory.entries.forEach { category ->
            val result = repo.generateCategoryShayari(
                category = category,
                lineCount = LineCountOption.FOUR,
                recipientName = if (category.group == CategoryGroup.BOND) "Riya" else null,
                style = ShayariStyle.HEART_TOUCHING
            )
            assertTrue("Failed for $category", result.isSuccess)
            val item = result.getOrThrow()
            assertTrue(item.copyableText.contains(ShayariBranding.LINE_1))
            assertTrue(item.copyableText.contains(ShayariBranding.LINE_2))
        }
    }

    @Test
    fun newBondTopics_supportAllLineCountsAndOptionalName() = runTest {
        val repo = PlaceholderAiRepository()
        val bondCategories = listOf(
            ShayariCategory.SOUL_SISTER,
            ShayariCategory.SOUL_BROTHER,
            ShayariCategory.BEST_FRIEND,
            ShayariCategory.CHILDHOOD_BESTIE,
            ShayariCategory.FOREVER_FRIEND,
            ShayariCategory.PARTNER_IN_CRIME,
            ShayariCategory.UNBIOLOGICAL_SISTER,
            ShayariCategory.UNBIOLOGICAL_BROTHER,
            ShayariCategory.FIRST_CRUSH
        )

        bondCategories.forEach { cat ->
            LineCountOption.entries.forEach { lineOpt ->
                val item = repo.generateCategoryShayari(
                    category = cat,
                    lineCount = lineOpt,
                    recipientName = "Kabir",
                    style = ShayariStyle.EMOTIONAL
                ).getOrThrow()

                assertEquals(lineOpt.lines, item.text.lines().size)
                assertTrue(item.text.contains("Kabir"))
                assertTrue(item.copyableText.contains(ShayariBranding.LINE_1))
                assertTrue(item.copyableText.contains(ShayariBranding.LINE_2))
            }
        }
    }

    @Test
    fun sisterShayari_personalizesNameAndExcludesRomance() = runTest {
        val repo = PlaceholderAiRepository()
        val result = repo.generateSisterShayari(
            type = SisterShayariType.EMOTIONAL,
            role = SisterRole.BADI_BEHEN,
            sisterName = "Ananya",
            feelings = "Hamesha saath dene ke liye thank you",
            lineCount = LineCountOption.FOUR
        ).getOrThrow()

        assertTrue(result.text.contains("Ananya"))
        assertTrue(result.text.contains("Badi Behen"))
        assertFalse(result.text.lowercase().contains("ishq"))
        assertFalse(result.text.lowercase().contains("mohabbat"))
        assertTrue(result.copyableText.contains("@yash_bro1964"))
    }

    @Test
    fun birthdayShayari_supports2_4_8_linesAndAvoidsRepeat() = runTest {
        val repo = PlaceholderAiRepository()
        val first = repo.generateBirthdayShayari(
            type = BirthdayShayariType.GENERAL,
            recipientName = "Aarav",
            feelings = "",
            lineCount = LineCountOption.TWO
        ).getOrThrow()
        assertEquals(2, first.text.lines().size)
        assertTrue(first.text.contains("Aarav"))

        val second = repo.generateBirthdayShayari(
            type = BirthdayShayariType.GENERAL,
            recipientName = "Aarav",
            feelings = "",
            lineCount = LineCountOption.EIGHT,
            avoidTexts = setOf(first.text)
        ).getOrThrow()
        assertEquals(8, second.text.lines().size)
        assertNotEquals(first.text, second.text)
    }

    @Test
    fun chatMessage_returnsBrandedShayariReply() = runTest {
        val repo = PlaceholderAiRepository()
        val reply = repo.sendChatMessage(
            persona = ChatPersona.SHAYAR_USTAD,
            history = emptyList(),
            userMessage = "Mere dost ke liye 4 line likho"
        ).getOrThrow()

        assertTrue(reply.containsShayari)
        assertTrue(reply.text.contains(ShayariBranding.LINE_1))
        assertTrue(reply.text.contains(ShayariBranding.LINE_2))
    }

    @Test
    fun networkOfflineMessage_matchesRequirement() {
        assertEquals(
            "Internet connection required to generate new AI Shayari.",
            NetworkUtils.NO_INTERNET_MESSAGE
        )
    }

    @Test
    fun categoryColorIdentity_matchesDesignRules() {
        assertEquals(
            com.example.ui.theme.CatLoveStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Love Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatSadStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Sad Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatSisterStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Sister Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatBirthdayStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Birthday Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatFriendStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Best Friend Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatRomanticStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Romantic Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CatMotivationalStart,
            com.example.ui.theme.visualAccentForCategoryTitle("Motivational Shayari").gradientStart
        )
        assertEquals(
            com.example.ui.theme.CelebrationStyle.BIRTHDAY_CONFETTI,
            com.example.ui.theme.visualAccentForCategoryTitle("Birthday Shayari").celebrationStyle
        )
        assertEquals(
            com.example.ui.theme.CelebrationStyle.HEARTS_ROMANTIC_SISTER,
            com.example.ui.theme.visualAccentForCategoryTitle("Sister Shayari").celebrationStyle
        )
    }
}
