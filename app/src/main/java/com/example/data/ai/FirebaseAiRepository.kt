package com.example.data.ai

import android.content.Context
import android.util.Log
import com.example.model.BirthdayShayariType
import com.example.model.CategoryGroup
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.LineCountOption
import com.example.model.ShayariBranding
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import com.example.model.ShayariStyle
import com.example.model.SisterRole
import com.example.model.SisterShayariType
import com.example.util.NetworkUtils
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.util.UUID
import kotlin.random.Random

private const val TAG = "FirebaseAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class NoInternetException(message: String = NetworkUtils.NO_INTERNET_MESSAGE) : Exception(message)

class FirebaseAiRepository(
    context: Context
) : AiRepository {
    private val appContext = context.applicationContext

    override val isSampleMode: Boolean = false

    private val shayariSystemInstruction = content {
        text(
            "You are Shayari King AI, a master Hinglish poet. " +
                "You write completely original, deeply emotional, beautifully rhyming Hinglish poetry (Hindi written strictly in natural English letters, never Devanagari). " +
                "Follow exact line counts (2, 4, or 8 lines), output ONLY the poem lines without titles, numbering, quotes, markdown fences, or explanations. " +
                "Never include romantic or flirtatious content for Sister, Soul Sister, Unbiological Sister, Soul Brother, or Unbiological Brother categories—keep those purely respectful, affectionate, and platonic. " +
                "Keep Birthday Shayari completely gender-neutral."
        )
    }

    private fun createShayariModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = shayariSystemInstruction,
            generationConfig = generationConfig {
                temperature = 1.0f
                topP = 0.95f
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryShayariModel by lazy {
        createShayariModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackShayariModel by lazy {
        createShayariModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        persona: ChatPersona
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content {
            text(
                "${persona.systemInstruction} Always respond in warm natural Hinglish (English letters only). " +
                    "Whenever you include a Shayari in your reply, end your message with:\n${ShayariBranding.FOOTER}"
            )
        },
        generationConfig = generationConfig {
            temperature = 0.95f
            topP = 0.95f
            maxOutputTokens = 1200
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryShayariModel,
        fallback: GenerativeModel = fallbackShayariModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun ensureInternetConnected() {
        if (!NetworkUtils.isInternetAvailable(appContext)) {
            throw NoInternetException(NetworkUtils.NO_INTERNET_MESSAGE)
        }
    }

    private suspend fun streamText(prompt: String): String {
        ensureInternetConnected()
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            cleanModelShayari(buffer.toString())
        }
    }

    private fun cleanModelShayari(raw: String): String {
        return raw
            .replace("```", "")
            .lines()
            .map { it.trim() }
            .filter { line ->
                line.isNotEmpty() &&
                    !line.contains("Shayari King AI", ignoreCase = true) &&
                    !line.contains("@yash_bro1964", ignoreCase = true)
            }
            .joinToString("\n")
            .trim()
    }

    private fun avoidClause(avoidTexts: Set<String>): String {
        val recent = avoidTexts.toList().takeLast(4)
        if (recent.isEmpty()) return ""
        val snippets = recent.joinToString(" | ") { it.lineSequence().firstOrNull().orEmpty().take(50) }
        return "\nDo NOT repeat, reuse, or closely paraphrase these previous openings: $snippets"
    }

    private fun mapUserFacingError(e: Exception): Exception {
        if (e is NoInternetException) return e
        if (!NetworkUtils.isInternetAvailable(appContext)) {
            return NoInternetException(NetworkUtils.NO_INTERNET_MESSAGE)
        }
        if (e is TimeoutCancellationException) {
            return Exception("AI server took too long to respond. Please check your connection and try again.", e)
        }
        val msg = e.localizedMessage.orEmpty()
        if (msg.contains("Unable to resolve host", ignoreCase = true) ||
            msg.contains("network", ignoreCase = true) ||
            msg.contains("failed to connect", ignoreCase = true)
        ) {
            return NoInternetException(NetworkUtils.NO_INTERNET_MESSAGE)
        }
        return Exception(msg.ifBlank { "Unable to generate AI Shayari right now. Please try again." }, e)
    }

    override suspend fun generateCategoryShayari(
        category: ShayariCategory,
        lineCount: LineCountOption,
        customFeeling: String?,
        avoidTexts: Set<String>,
        recipientName: String?,
        style: ShayariStyle
    ): Result<ShayariItem> {
        return try {
            val cleanName = recipientName?.trim().orEmpty()
            val cleanFeeling = customFeeling?.trim().orEmpty()
            val isPlatonicBond = category.group == CategoryGroup.SISTER ||
                category in setOf(
                    ShayariCategory.SOUL_SISTER,
                    ShayariCategory.SOUL_BROTHER,
                    ShayariCategory.UNBIOLOGICAL_SISTER,
                    ShayariCategory.UNBIOLOGICAL_BROTHER,
                    ShayariCategory.BEST_FRIEND,
                    ShayariCategory.CHILDHOOD_BESTIE,
                    ShayariCategory.FOREVER_FRIEND,
                    ShayariCategory.PARTNER_IN_CRIME
                )

            val prompt = buildString {
                append("Write a completely fresh, original, rhyming Hinglish Shayari.\n")
                append("Category: ${category.title}\n")
                append("Style/Mood: ${style.label}\n")
                append("Exact line count: ${lineCount.lines} lines (strictly ${lineCount.lines} separate lines).\n")
                if (cleanName.isNotEmpty()) {
                    append("Include this person's name naturally in the poetry: $cleanName\n")
                }
                if (cleanFeeling.isNotEmpty()) {
                    append("Personal feelings/context to weave in: $cleanFeeling\n")
                }
                if (isPlatonicBond) {
                    append("Constraint: Pure platonic/sibling/friendship love, loyalty, masti, and respect only. Zero romantic lines.\n")
                }
                if (category.group == CategoryGroup.BIRTHDAY) {
                    append("Constraint: Keep it completely gender-neutral.\n")
                }
                append("Uniqueness seed: ${System.currentTimeMillis()}-${Random.nextInt(100000)}")
                append(avoidClause(avoidTexts))
            }

            val generated = streamText(prompt)
            if (generated.isBlank()) {
                return Result.failure(Exception("AI returned an empty Shayari. Please try again."))
            }

            Result.success(
                ShayariItem(
                    id = UUID.randomUUID().toString(),
                    text = generated,
                    categoryTitle = category.title,
                    categoryEmoji = category.emoji,
                    lineCount = lineCount.lines,
                    recipientName = cleanName.takeIf { it.isNotEmpty() },
                    isFavorite = false,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Category Shayari generation timed out", e)
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Category Shayari generation failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }

    override suspend fun generateSisterShayari(
        type: SisterShayariType,
        role: SisterRole,
        sisterName: String,
        feelings: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String>
    ): Result<ShayariItem> {
        return try {
            val cleanName = sisterName.trim()
            val roleLabel = if (role == SisterRole.BADI_BEHEN) "Badi Behen (Big Sister)" else "Chhoti Behen (Little Sister)"
            val prompt = buildString {
                append("Write a completely original, deeply touching Hinglish Sister Shayari.\n")
                append("Type: ${type.title}\n")
                append("Sister Role: $roleLabel\n")
                append("Exact line count: ${lineCount.lines} lines.\n")
                if (cleanName.isNotEmpty()) {
                    append("Sister's Name: $cleanName (include her name gracefully)\n")
                }
                if (feelings.isNotBlank()) {
                    append("Personal sibling feelings/memories: ${feelings.trim()}\n")
                }
                append("Strict Constraint: Pure sibling love, warmth, masti, and respect ONLY. Never generate any romantic or flirtatious content.\n")
                append("Uniqueness seed: ${System.currentTimeMillis()}-${Random.nextInt(100000)}")
                append(avoidClause(avoidTexts))
            }

            val generated = streamText(prompt)
            if (generated.isBlank()) {
                return Result.failure(Exception("AI returned an empty Sister Shayari. Please try again."))
            }

            Result.success(
                ShayariItem(
                    id = UUID.randomUUID().toString(),
                    text = generated,
                    categoryTitle = "${type.title} (${role.label})",
                    categoryEmoji = type.emoji,
                    lineCount = lineCount.lines,
                    recipientName = cleanName.takeIf { it.isNotEmpty() },
                    isFavorite = false,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Sister Shayari generation timed out", e)
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sister Shayari generation failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }

    override suspend fun generateBirthdayShayari(
        type: BirthdayShayariType,
        recipientName: String,
        feelings: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String>
    ): Result<ShayariItem> {
        return try {
            val cleanName = recipientName.trim()
            val prompt = buildString {
                append("Write a completely original, celebratory, rhyming Hinglish Birthday Shayari.\n")
                append("Birthday Style: ${type.title}\n")
                append("Exact line count: ${lineCount.lines} lines.\n")
                if (cleanName.isNotEmpty()) {
                    append("Birthday Person's Name: $cleanName (include their name naturally)\n")
                }
                if (feelings.isNotBlank()) {
                    append("Personal birthday message/feelings: ${feelings.trim()}\n")
                }
                append("Strict Constraint: Keep it 100% gender-neutral so it works for anyone.\n")
                append("Uniqueness seed: ${System.currentTimeMillis()}-${Random.nextInt(100000)}")
                append(avoidClause(avoidTexts))
            }

            val generated = streamText(prompt)
            if (generated.isBlank()) {
                return Result.failure(Exception("AI returned an empty Birthday Shayari. Please try again."))
            }

            Result.success(
                ShayariItem(
                    id = UUID.randomUUID().toString(),
                    text = generated,
                    categoryTitle = type.title,
                    categoryEmoji = type.emoji,
                    lineCount = lineCount.lines,
                    recipientName = cleanName.takeIf { it.isNotEmpty() },
                    isFavorite = false,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Birthday Shayari generation timed out", e)
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Birthday Shayari generation failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }

    override suspend fun generateCustomShayari(
        prompt: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String>,
        recipientName: String?,
        style: ShayariStyle
    ): Result<ShayariItem> {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kripya pehle apne dil ki baat likhein."))
        }
        return try {
            val cleanName = recipientName?.trim().orEmpty()
            val aiPrompt = buildString {
                append("Write a completely original, deeply meaningful Hinglish Shayari based on the user's heart-felt input.\n")
                append("User's Input (Apne Dil Ki Baat): \"$cleanPrompt\"\n")
                append("Style/Mood: ${style.label}\n")
                append("Exact line count: ${lineCount.lines} lines.\n")
                if (cleanName.isNotEmpty()) {
                    append("Include this person's name naturally: $cleanName\n")
                }
                append("Uniqueness seed: ${System.currentTimeMillis()}-${Random.nextInt(100000)}")
                append(avoidClause(avoidTexts))
            }

            val generated = streamText(aiPrompt)
            if (generated.isBlank()) {
                return Result.failure(Exception("AI returned an empty Shayari. Please try again."))
            }

            Result.success(
                ShayariItem(
                    id = UUID.randomUUID().toString(),
                    text = generated,
                    categoryTitle = "Custom AI Shayari",
                    categoryEmoji = "✍️",
                    lineCount = lineCount.lines,
                    recipientName = cleanName.takeIf { it.isNotEmpty() },
                    isFavorite = false,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Custom Shayari generation timed out", e)
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Custom Shayari generation failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }

    override suspend fun generateDailyShayari(dateKey: String): Result<ShayariItem> {
        return try {
            val prompt =
                "Write a fresh, inspiring, heart-touching 4-line Hinglish Shayari of the Day for $dateKey. " +
                    "Make it uplifting, poetic, and memorable."
            val generated = streamText(prompt)
            if (generated.isBlank()) {
                return Result.failure(Exception("Unable to load Daily AI Shayari."))
            }
            Result.success(
                ShayariItem(
                    id = "daily_$dateKey",
                    text = generated,
                    categoryTitle = "Daily Shayari",
                    categoryEmoji = "🌟",
                    lineCount = 4,
                    isFavorite = false,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(TAG, "Daily Shayari AI fetch failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }

    override suspend fun sendChatMessage(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<ChatMessage> {
        val clean = userMessage.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        return try {
            ensureInternetConnected()
            val chatHistory: List<Content> = history
                .filter { it.text.isNotBlank() }
                .takeLast(16)
                .map { msg ->
                    content(if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                }

            val primaryChatModel = createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW, persona)
            val fallbackChatModel = createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, persona)

            val replyRaw = runWithFallback(primary = primaryChatModel, fallback = fallbackChatModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(clean).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString().trim()
            }

            if (replyRaw.isBlank()) {
                return Result.failure(Exception("AI poet returned an empty response. Please try again."))
            }

            val finalReply = if (replyRaw.contains("Shayari King AI") && replyRaw.contains("@yash_bro1964")) {
                replyRaw
            } else {
                ShayariBranding.formatWithBranding(replyRaw)
            }

            Result.success(
                ChatMessage(
                    isUser = false,
                    text = finalReply,
                    personaId = persona.id,
                    containsShayari = true,
                    isSamplePreview = false
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Chat generation timed out", e)
                Result.failure(mapUserFacingError(e))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Chat generation failed", e)
            Result.failure(mapUserFacingError(e))
        }
    }
}
