package com.example.data.ai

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
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.abs

interface AiRepository {
    val isSampleMode: Boolean

    suspend fun generateCategoryShayari(
        category: ShayariCategory,
        lineCount: LineCountOption,
        customFeeling: String? = null,
        avoidTexts: Set<String> = emptySet(),
        recipientName: String? = null,
        style: ShayariStyle = ShayariStyle.HEART_TOUCHING
    ): Result<ShayariItem>

    suspend fun generateSisterShayari(
        type: SisterShayariType,
        role: SisterRole,
        sisterName: String,
        feelings: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String> = emptySet()
    ): Result<ShayariItem>

    suspend fun generateBirthdayShayari(
        type: BirthdayShayariType,
        recipientName: String,
        feelings: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String> = emptySet()
    ): Result<ShayariItem>

    suspend fun generateCustomShayari(
        prompt: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String> = emptySet(),
        recipientName: String? = null,
        style: ShayariStyle = ShayariStyle.HEART_TOUCHING
    ): Result<ShayariItem>

    suspend fun generateDailyShayari(dateKey: String): Result<ShayariItem>

    suspend fun sendChatMessage(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<ChatMessage>
}

/**
 * Sample-mode implementation used when Firebase AI Logic is not enabled.
 * Provides clearly labeled Hinglish Shayari samples without any network calls or API keys.
 */
class PlaceholderAiRepository : AiRepository {
    override val isSampleMode: Boolean = true

    private var generationCounter = 0

    override suspend fun generateCategoryShayari(
        category: ShayariCategory,
        lineCount: LineCountOption,
        customFeeling: String?,
        avoidTexts: Set<String>,
        recipientName: String?,
        style: ShayariStyle
    ): Result<ShayariItem> {
        delay(550)
        val cleanName = recipientName?.trim().orEmpty()
        return when (category.group) {
            CategoryGroup.SISTER -> {
                val mappedType = when (category) {
                    ShayariCategory.EMOTIONAL_SISTER -> SisterShayariType.EMOTIONAL
                    ShayariCategory.PYARI_BEHEN -> SisterShayariType.LOVE
                    ShayariCategory.FUNNY_SISTER -> SisterShayariType.FUNNY
                    ShayariCategory.BADI_BEHEN -> SisterShayariType.BIG_SISTER
                    ShayariCategory.CHHOTI_BEHEN -> SisterShayariType.LITTLE_SISTER
                    ShayariCategory.BIRTHDAY_SISTER -> SisterShayariType.BIRTHDAY
                    ShayariCategory.BEST_SISTER -> SisterShayariType.BEST_SISTER
                    else -> SisterShayariType.HEART_TOUCHING
                }
                val defaultRole = if (category == ShayariCategory.CHHOTI_BEHEN) {
                    SisterRole.CHHOTI_BEHEN
                } else {
                    SisterRole.BADI_BEHEN
                }
                generateSisterShayari(
                    type = mappedType,
                    role = defaultRole,
                    sisterName = cleanName,
                    feelings = customFeeling.orEmpty(),
                    lineCount = lineCount,
                    avoidTexts = avoidTexts
                )
            }

            CategoryGroup.BIRTHDAY -> {
                val mappedType = when (category) {
                    ShayariCategory.FUNNY_BIRTHDAY -> BirthdayShayariType.FUNNY
                    ShayariCategory.EMOTIONAL_BIRTHDAY -> BirthdayShayariType.EMOTIONAL
                    ShayariCategory.HEART_TOUCHING_BIRTHDAY -> BirthdayShayariType.HEART_TOUCHING
                    ShayariCategory.SPECIAL_BIRTHDAY -> BirthdayShayariType.SPECIAL
                    else -> BirthdayShayariType.GENERAL
                }
                generateBirthdayShayari(
                    type = mappedType,
                    recipientName = cleanName,
                    feelings = customFeeling.orEmpty(),
                    lineCount = lineCount,
                    avoidTexts = avoidTexts
                )
            }

            CategoryGroup.BOND,
            CategoryGroup.GENERAL -> {
                val pool = generalSamplesFor(category)
                val base = pickNonRepeating(pool, avoidTexts)
                val withName = if (cleanName.isNotEmpty()) {
                    val lines = base.split("\n").toMutableList()
                    if (lines.isNotEmpty()) {
                        lines[0] = "$cleanName, ${lines[0].replaceFirstChar { it.lowercase() }}"
                    }
                    lines.joinToString("\n")
                } else base
                val sized = adjustLineCount(withName, lineCount, customFeeling, category.title)
                Result.success(
                    ShayariItem(
                        id = UUID.randomUUID().toString(),
                        text = sized,
                        categoryTitle = category.title,
                        categoryEmoji = category.emoji,
                        lineCount = lineCount.lines,
                        recipientName = cleanName.takeIf { it.isNotEmpty() },
                        isFavorite = false,
                        isSamplePreview = true
                    )
                )
            }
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
        delay(550)
        val cleanName = sisterName.trim()
        val roleTitle = if (role == SisterRole.BADI_BEHEN) "Badi Behen" else "Chhoti Behen"
        val pool = sisterSamplesFor(type, role)
        val chosen = pickNonRepeating(pool, avoidTexts)

        val personalized = buildString {
            if (cleanName.isNotEmpty()) {
                append("$cleanName, meri pyaari $roleTitle,\n")
            }
            append(adjustLineCount(chosen, lineCount, feelings.takeIf { it.isNotBlank() }, type.title))
        }.trim()

        // Ensure strict line count when name header was prepended
        val finalLines = enforceExactLines(personalized, lineCount.lines, cleanName, roleTitle, feelings)

        return Result.success(
            ShayariItem(
                id = UUID.randomUUID().toString(),
                text = finalLines,
                categoryTitle = "${type.title} ($roleTitle)",
                categoryEmoji = type.emoji,
                lineCount = lineCount.lines,
                recipientName = cleanName.takeIf { it.isNotEmpty() },
                isFavorite = false,
                isSamplePreview = true
            )
        )
    }

    override suspend fun generateBirthdayShayari(
        type: BirthdayShayariType,
        recipientName: String,
        feelings: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String>
    ): Result<ShayariItem> {
        delay(550)
        val cleanName = recipientName.trim()
        val pool = birthdaySamplesFor(type)
        val chosen = pickNonRepeating(pool, avoidTexts)

        val linesList = chosen.split("\n").toMutableList()
        if (cleanName.isNotEmpty() && linesList.isNotEmpty()) {
            linesList[0] = "$cleanName, ${linesList[0].replaceFirstChar { it.lowercase() }}"
        }
        val base = linesList.joinToString("\n")
        val sized = adjustLineCount(base, lineCount, feelings.takeIf { it.isNotBlank() }, "Birthday")

        return Result.success(
            ShayariItem(
                id = UUID.randomUUID().toString(),
                text = sized,
                categoryTitle = type.title,
                categoryEmoji = type.emoji,
                lineCount = lineCount.lines,
                recipientName = cleanName.takeIf { it.isNotEmpty() },
                isFavorite = false,
                isSamplePreview = true
            )
        )
    }

    override suspend fun generateCustomShayari(
        prompt: String,
        lineCount: LineCountOption,
        avoidTexts: Set<String>,
        recipientName: String?,
        style: ShayariStyle
    ): Result<ShayariItem> {
        delay(600)
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kripya pehle apne dil ki baat likhein."))
        }

        val lower = cleanPrompt.lowercase()
        val matchedCategory = when {
            listOf("behen", "sister", "di", "rakhi", "didi").any { it in lower } -> ShayariCategory.SISTER
            listOf("birthday", "janamdin", "bday", "cake").any { it in lower } -> ShayariCategory.BIRTHDAY
            listOf("dost", "yaar", "friend").any { it in lower } -> ShayariCategory.DOSTI
            listOf("sad", "dard", "aansu", "rona", "judai").any { it in lower } -> ShayariCategory.SAD
            listOf("attitude", "king", "royal", "naam", "dushman").any { it in lower } -> ShayariCategory.ATTITUDE
            listOf("dream", "mehnat", "kaamyab", "jeet", "success").any { it in lower } -> ShayariCategory.MOTIVATIONAL
            listOf("pyaar", "ishq", "mohabbat", "dil").any { it in lower } -> ShayariCategory.LOVE
            else -> ShayariCategory.LIFE
        }

        val snippet = cleanPrompt.take(42).trimEnd('.', ',', '!')
        val customPool = listOf(
            "\"$snippet\" — yahi toh mere dil ki asli awaaz hai,\nHar lafz mein chhupa ek khubsurat raaz hai.\nWaqt ke saath badal jaate hain mosam saare,\nPar sachi bhavnaon ka asar hamesha khaas hai.",
            "Dil ne jo chaha wahi shabdon mein dhal gaya,\n\"$snippet\" ke ehsaas se har lamha sambhal gaya.\nKhamoshi bhi kabhi kabhi kahani keh jaati hai,\nJo baat zubaan par na aayi, wo geet ban ke chal gaya.",
            "Alfaaz kam pad jaayein jab jazbaat gehre hon,\n\"$snippet\" jaise khayal har pal dil ke pehre hon.\nMuskurate rehna har haal mein yahi dua hai hamari,\nAapki har subah roshan aur har shaam sunehri ho."
        )
        val picked = pickNonRepeating(customPool, avoidTexts)
        val sized = adjustLineCount(picked, lineCount, null, matchedCategory.title)

        return Result.success(
            ShayariItem(
                id = UUID.randomUUID().toString(),
                text = sized,
                categoryTitle = "Custom • ${matchedCategory.title}",
                categoryEmoji = "✍️",
                lineCount = lineCount.lines,
                isFavorite = false,
                isSamplePreview = true
            )
        )
    }

    override suspend fun generateDailyShayari(dateKey: String): Result<ShayariItem> {
        val dailyPool = listOf(
            "Nayi subah ke saath ek naya khwab sajana hai,\nHar thokar se seekh kar khud ko aazmana hai.\nKismat ki lakeeron par bharosa kam aur mehnat zyada rakho,\nEk din poora aasmaan apni mutthi mein laana hai.",
            "Lafzon ki daulat se har dil jeeta ja sakta hai,\nMeethi muskaan se har gham peeta ja sakta hai.\nZindagi ek kitab hai jiske har panne par umeed likho,\nHar mushkil safar ko bhi shayari sa jeeya ja sakta hai.",
            "Jo dil se likha jaaye wo seedha dil tak jaata hai,\nSacha rishta bina kahe hi sab samajh jaata hai.\nRoshni bankar chhalo kisi ki udaas shaam mein,\nYahi ek hunar insaan ko khaas bana jaata hai."
        )
        val index = abs(dateKey.hashCode()) % dailyPool.size
        return Result.success(
            ShayariItem(
                id = "daily_$dateKey",
                text = dailyPool[index],
                categoryTitle = "Daily Shayari",
                categoryEmoji = "🌟",
                lineCount = 4,
                isFavorite = false,
                isSamplePreview = true
            )
        )
    }

    override suspend fun sendChatMessage(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<ChatMessage> {
        delay(650)
        val clean = userMessage.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        val lower = clean.lowercase()
        val requestedLines = when {
            "2 line" in lower || "do line" in lower -> LineCountOption.TWO
            "8 line" in lower || "aath line" in lower || "long" in lower -> LineCountOption.EIGHT
            else -> LineCountOption.FOUR
        }
        val previousBotTexts = history.filter { !it.isUser }.map { it.text }.toSet()

        val shayariResult = when (persona) {
            ChatPersona.SISTER_MUSE -> generateSisterShayari(
                type = if ("birthday" in lower) SisterShayariType.BIRTHDAY
                else if ("funny" in lower || "masti" in lower) SisterShayariType.FUNNY
                else if ("rakhi" in lower) SisterShayariType.RAKSHA_BANDHAN
                else SisterShayariType.HEART_TOUCHING,
                role = if ("chhoti" in lower) SisterRole.CHHOTI_BEHEN else SisterRole.BADI_BEHEN,
                sisterName = "",
                feelings = clean,
                lineCount = requestedLines,
                avoidTexts = previousBotTexts
            )

            ChatPersona.BIRTHDAY_MUSE -> generateBirthdayShayari(
                type = if ("funny" in lower) BirthdayShayariType.FUNNY
                else if ("emotional" in lower) BirthdayShayariType.EMOTIONAL
                else BirthdayShayariType.HEART_TOUCHING,
                recipientName = "",
                feelings = clean,
                lineCount = requestedLines,
                avoidTexts = previousBotTexts
            )

            ChatPersona.SHAYAR_USTAD -> generateCustomShayari(
                prompt = clean,
                lineCount = requestedLines,
                avoidTexts = previousBotTexts
            )
        }

        val shayariText = shayariResult.getOrNull()?.text.orEmpty()
        val reply = buildString {
            append("${persona.emoji} Aapke jazbaat ke liye yeh pesh hai:\n\n")
            append(ShayariBranding.formatWithBranding(shayariText))
        }

        return Result.success(
            ChatMessage(
                isUser = false,
                text = reply,
                personaId = persona.id,
                containsShayari = true,
                isSamplePreview = true
            )
        )
    }

    private fun pickNonRepeating(pool: List<String>, avoidTexts: Set<String>): String {
        generationCounter++
        val filtered = pool.filter { candidate ->
            avoidTexts.none { prev ->
                prev.contains(candidate.lineSequence().firstOrNull().orEmpty().take(24))
            }
        }
        val source = if (filtered.isNotEmpty()) filtered else pool
        return source[generationCounter % source.size]
    }

    private fun adjustLineCount(
        fourLineBase: String,
        lineCount: LineCountOption,
        customFeeling: String?,
        topic: String
    ): String {
        val baseLines = fourLineBase.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val extraCouple = when {
            !customFeeling.isNullOrBlank() -> listOf(
                "Dil ki baat: \"${customFeeling.trim().take(55)}\",",
                "Har lafz mein basi hai is rishte ki sachi mehek,",
                "Waqt guzar jaaye par yeh yaadein hamesha saath rehti hain,",
                "Dua hai har kadam par khushiyan hi aapke raaste mein behti hain."
            )
            else -> listOf(
                "Har dhadkan mein ek naya fasana likha jaata hai,",
                "$topic ke rangon se har pal sajaya jaata hai,",
                "Jo mehsoos ho dil se wahi shayari ban jaati hai,",
                "Ek khubsurat ehsaas hamesha saath nibhaya jaata hai."
            )
        }

        return when (lineCount) {
            LineCountOption.TWO -> baseLines.take(2).joinToString("\n")
            LineCountOption.FOUR -> {
                if (!customFeeling.isNullOrBlank()) {
                    val trimmed = customFeeling.trim().take(48)
                    val firstTwo = baseLines.take(2)
                    (firstTwo + listOf(
                        "\"$trimmed\" — yeh ehsaas dil ke sabse kareeb hai,",
                        "Har lafz mein is sachi bhavna ki khubsurat tarteeb hai."
                    )).joinToString("\n")
                } else {
                    baseLines.take(4).joinToString("\n")
                }
            }
            LineCountOption.EIGHT -> {
                val combined = (baseLines + extraCouple).take(8)
                combined.joinToString("\n")
            }
        }
    }

    private fun enforceExactLines(
        text: String,
        targetLines: Int,
        name: String,
        roleTitle: String,
        feelings: String
    ): String {
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        if (targetLines == 2 && name.isNotEmpty()) {
            val second = lines.drop(1).firstOrNull() ?: "Tumhare bina ghar ki har khushi adhoori lagti hai."
            return "$name, meri pyaari $roleTitle,\n$second"
        }
        while (lines.size < targetLines) {
            lines.add(
                if (feelings.isNotBlank()) "Har dua mein bas tumhari muskaan ki khwahish rehti hai."
                else "Behen ka saath zindagi ki sabse badi daulat hota hai."
            )
        }
        return lines.take(targetLines).joinToString("\n")
    }

    private fun generalSamplesFor(category: ShayariCategory): List<String> = when (category) {
        ShayariCategory.LOVE -> listOf(
            "Teri muskaan mein meri poori duniya basti hai,\nTere naam se hi meri har subah hansti hai.\nLog poochte hain khushi ka raaz mujhse aksar,\nKaise bataun teri ek jhalak hi kaafi lagti hai.",
            "Chupke se dil mein ek ghar bana liya tumne,\nBina kahe hi apna bana liya tumne.\nAb kisi aur ki chahat ka sawal hi nahi uthta,\nMeri har dua mein khud ko saja liya tumne.",
            "Tum saath ho toh har safar aasaan lagta hai,\nPathar ka shehar bhi phoolon ka baag lagta hai.\nNa jaane kya jaadu hai teri baaton mein jaana,\nHar khamosh lamha bhi ek pyara raag lagta hai."
        )
        ShayariCategory.SAD -> listOf(
            "Chehre par hasi aur dil mein samandar rakhte hain,\nHum apna har dard lafzon ke andar rakhte hain.\nJinhe lagta hai humne bhula diya sab kuch,\nUnhe kya pata hum aaj bhi unki yaadon ka shehar rakhte hain.",
            "Khamosh reh kar bhi bahut kuch keh gaye hum,\nToote hue khwabon ko chupchap seh gaye hum.\nWaqt ne sikhaya ki har haath thaamne wala apna nahi hota,\nIsliye bheed mein reh kar bhi tanha reh gaye hum.",
            "Aankhon se girte aansuon ka koi hisaab nahi hota,\nToote hue dil ka koi jawab nahi hota.\nHumne chaha tha jise toot kar apni zindagi se zyada,\nUnke liye shayad hamara pyaar itna nayaab nahi hota."
        )
        ShayariCategory.ATTITUDE -> listOf(
            "Hum apna andaaz duniya ke hisaab se nahi badalte,\nSher kabhi geedadon ke shor se apna raasta nahi badalte.\nJitna izzat doge usse dugni wapas milegi,\nHum matlab ke liye apne usool nahi badalte.",
            "Mizaaj apna thoda shaahi aur lehja saaf rakhte hain,\nJo dil se utar jaaye usse hum maafi ke baad bhi door rakhte hain.\nHumein dikhave ki dosti aur jhoothi tareefon ka shauk nahi,\nHum apni pehchaan apne dum par banakar rakhte hain.",
            "Chup rehna hamari kamzori nahi, hamara sabr hai,\nWaqt aane par har khamoshi ka asar hota hai.\nHum wo nahi jo hawaon ke rukh se dar jaayein,\nHamare hoslon ke aage toofan bhi jhukta hai."
        )
        ShayariCategory.DOSTI -> listOf(
            "Dosti sirf haath milane ka naam nahi hoti,\nMusibat mein saath khade rehne ki pehchaan hoti hai.\nBhale hi roz baat na ho paaye zindagi ki bhaagdaud mein,\nPar sachi dosti har dhadkan mein mehmaan hoti hai.",
            "Kuch yaar khoon ke rishton se bhi badhkar hote hain,\nBina matlab ke har dukh-sukh mein saath khade hote hain.\nZindagi mein laakh log aayenge aur chale jaayenge,\nPar asli dost waqt ki har aandhi mein ade hote hain.",
            "Yaaron ki mehfil mein har gham bhool jaate hain,\nPurane qisse yaad karke hum phir muskuraate hain.\nKhuda salamat rakhe mere har kamine dost ko,\nUnke bina zindagi ke saare rang adhure nazar aate hain."
        )
        ShayariCategory.ROMANTIC -> listOf(
            "Chandni raat mein jab tera khayal aata hai,\nDil ke har kone se sirf tera hi naam aata hai.\nHawaon se keh do zara dheeme se chhu ke guzrein,\nMeri har dhadkan mein tera pyaar saath aata hai.",
            "Teri aankhon ki gehraai mein kho jaane ko jee chahta hai,\nTere haathon mein haath rakh kar muskurane ko jee chahta hai.\nDuniya ki bheed se door ek chhota sa jahaan ho hamara,\nJahan har shaam bas tere naam ho jaane ko jee chahta hai.",
            "Baarish ki boondon mein bhi tera ehsaas hota hai,\nTu door ho kar bhi dil ke sabse paas hota hai.\nIshq toh lafzon ka mohtaaj hi nahi hota kabhi,\nTera ek khayal hi meri duniya khaas karta hai."
        )
        ShayariCategory.LIFE -> listOf(
            "Zindagi har roz ek naya sabak sikhati hai,\nKabhi rulati hai toh kabhi khul kar hasati hai.\nJo muskurana seekh le toofanon ke beech bhi,\nKismat bhi usi ke kadmon mein jhuk jaati hai.",
            "Waqt sabka aata hai, bas sabr rakhna padta hai,\nAndheri raat ke baad hi savera nikalta hai.\nGir kar uthne ka naam hi toh asli jeena hai,\nHar thokar insaan ko aur mazboot banata hai.",
            "Chhoti chhoti khushiyon mein bada sukoon milta hai,\nApno ke saath har mushkil safar phoolon sa khilta hai.\nZindagi ko kal par mat taalo mere dost,\nAaj ka har lamha dobara kahan milta hai."
        )
        ShayariCategory.MOTIVATIONAL -> listOf(
            "Manzil unhi ko milti hai jinke sapno mein jaan hoti hai,\nSirf pankhon se kuch nahi hota, hoslon se udaan hoti hai.\nRukna mat kabhi duniya ke taanon se dar kar,\nMehnat ki aag mein hi sone ki pehchaan hoti hai.",
            "Jitna bada sangharsh hoga, utni shandaar jeet hogi,\nAaj jo has rahe hain kal unhi ki zubaan par teri geet hogi.\nKhud par bharosa aur niyat saaf rakh mere dost,\nEk din poori duniya mein sirf teri hi reet hogi.",
            "Aag lagi ho seene mein toh raaste khud ban jaate hain,\nIraade nek hon toh patthar bhi pighal jaate hain.\nMushkilon se dar kar peeche hatna hamari fitrat nahi,\nHum wo hain jo apni taqdeer khud likh jaate hain."
        )
        ShayariCategory.BEWAFA -> listOf(
            "Waade toh umar bhar saath nibhaane ke kiye the unhone,\nAaj bheed mein anjaan ban kar guzar jaate hain.\nHumne toh har mod par unki khushi maangi thi,\nAur wo hamare bharose ko hi tod kar jaate hain.",
            "Dil todna unke liye ek khel sa ban gaya,\nHamara sacha pyaar unki nazar mein bojh sa ban gaya.\nAb kisi par aitbaar karne se bhi darr lagta hai,\nJise apna maana wahi sabse bada gair ban gaya."
        )
        ShayariCategory.ALONE -> listOf(
            "Raat ki tanhai mein sirf chaand hamara saathi hota hai,\nDil ke dard ko samajhne wala bas khamosh aasman hota hai.\nBheed toh har taraf hai is matalabi duniya mein,\nPar dil ka haal sunne wala koi ek bhi kahan hota hai.",
            "Akele chalne ka hunar bhi ab aa gaya hai humein,\nApni hi parchhai se baatein karna bhaa gaya hai humein.\nShikayat kisi se nahi, bas waqt ne samjha diya,\nKi apna dard khud hi sambhalna aa gaya hai humein."
        )
        ShayariCategory.FUNNY -> listOf(
            "Subah alarm bajte hi neend itni pyaari lagti hai,\nJaise har rajai mein ek nayi duniya saari lagti hai.\nSochte hain aaj se gym aur diet shuru karenge,\nPar samose ki khushboo se saari kasam haari lagti hai.",
            "Aajkal pyaar se zyada Wi-Fi ka intezaar rehta hai,\nSignal weak ho jaaye toh dil beqarar rehta hai.\nDost kehte hain tu shayari bahut gehri likhta hai,\nUnhe kya pata yeh sab sasta net aur chai ka khumaar rehta hai."
        )
        ShayariCategory.SOUL_SISTER -> listOf(
            "Khoon ka rishta na sahi par rooh se judi meri jaan hai tu,\nMeri har muskaan ke peeche ki sachi pehchaan hai tu.\nRab se maangi har dua mein sabse pehle tera naam aata hai,\nMeri Soul Sister, meri har mushkil ka aasaan armaan hai tu."
        )
        ShayariCategory.SOUL_BROTHER -> listOf(
            "Bhai kehne ke liye sirf ek lafz nahi, poora bharosa hota hai,\nJo bina kahe samajh le dard, wahi Soul Brother sacha hota hai.\nDuniya chahe jitni bhi badal jaaye waqt ke saath,\nTere saath khada rehne ka waada hamesha pukka hota hai."
        )
        ShayariCategory.BEST_FRIEND -> listOf(
            "Duniya ki bheed mein sabse alag aur khaas hai tu,\nDil ke har raaz ka sabse sachcha ehsaas hai tu.\nLog kehte hain dost waqt ke saath badal jaate hain,\nPar mera Best Friend har janam ke liye paas hai tu."
        )
        ShayariCategory.CHILDHOOD_BESTIE -> listOf(
            "School ke bench se shuru hui kahani aaj bhi yaad aati hai,\nBachpan ki har shararat chehre par muskaan laati hai.\nBade ho gaye hain ab zimmedariyon ke bojh mein,\nPar Childhood Bestie ke saath aaj bhi wo nadani laut aati hai."
        )
        ShayariCategory.FOREVER_FRIEND -> listOf(
            "Waqt guzar jaaye par apni yaari kabhi purani nahi hoti,\nSache doston ke beech kabhi koi kahani begani nahi hoti.\nSaath rahega apna hamesha chahe faasle kitne bhi hon,\nForever Friend wali dosti kabhi aani-jaani nahi hoti."
        )
        ShayariCategory.PARTNER_IN_CRIME -> listOf(
            "Har galat plan mein sabse pehle haan bolne wala yaar hai tu,\nMeri har masti aur musibat ka zimmedar hai tu.\nPolice se nahi par mummy ki chappal se dono darte hain,\nMera asli Partner in Crime aur duniya ka sabse pyara yaar hai tu."
        )
        ShayariCategory.UNBIOLOGICAL_SISTER -> listOf(
            "Zaroori nahi har behen ek hi ghar mein paida ho,\nKuch rishte rab khud dil se dil jod kar banata hai.\nBina khoon ke rishte ke bhi jo maa-behen jaisa pyaar de,\nAisi Unbiological Sister par har bhai naaz farmata hai."
        )
        ShayariCategory.UNBIOLOGICAL_BROTHER -> listOf(
            "Khoon ka rishta nahi par saga bhai bhi kam pad jaaye itna pyaar hai,\nHar mod par raksha karne ko jo hamesha taiyaar hai.\nIzzat aur bharose ka doosra naam ho tum mere liye,\nEk Unbiological Brother milna rab ka sabse bada uphaar hai."
        )
        ShayariCategory.FIRST_CRUSH -> listOf(
            "Pehli baar jab nazrein mili toh waqt wahin tham sa gaya,\nBina kuch kahe hi dil mein ek meetha sa naam jam sa gaya.\nWo pehli muskaan aur chori chori dekhne ki aadat,\nFirst Crush ka wo ehsaas aaj bhi shayari ban ke tham sa gaya."
        )
        else -> listOf(
            "Dil ke jazbaat jab shabdon mein dhal jaate hain,\nHar udaas lamhe bhi roshni mein badal jaate hain.\nLikhte raho apne man ki baatein bina ruke,\nLafzon ke jaadu se patthar bhi pighal jaate hain."
        )
    }

    private fun sisterSamplesFor(type: SisterShayariType, role: SisterRole): List<String> {
        val roleTag = if (role == SisterRole.BADI_BEHEN) "Badi Behen" else "Chhoti Behen"
        return when (type) {
            SisterShayariType.EMOTIONAL -> listOf(
                "Ghar ki roshni aur maa-baap ki shaan hoti hai behen,\nHar mushkil waqt mein sabse badi jaan hoti hai behen.\nChahe kitni bhi door chali jaaye zindagi ke safar mein,\nHar dua mein shaamil ek pyara armaan hoti hai behen.",
                "Bina kahe jo dil ka haal samajh le wo behen hoti hai,\nHar aansu ko muskaan mein badal de wo behen hoti hai.\nDuniya ki saari daulat ek taraf aur uska aashirwad ek taraf,\nBhai ke liye sabse badi dhaal ek $roleTag hoti hai."
            )
            SisterShayariType.HEART_TOUCHING -> listOf(
                "Bachpan ki har shararat mein jo saath thi,\nMeri har jeet par jiske chehre par khushi ki baat thi.\nKhuda hamesha salamat rakhe meri pyaari behen ko,\nUske saath guzra har lamha meri zindagi ki saugaat thi.",
                "Jab poora jahaan saath chhod de tab bhi behen khadi milti hai,\nApne hisse ki khushi de kar wo bhai ki khushi badi karti hai.\nIzzat aur pyaar ka sabse pavitra rishta hai yeh,\nEk behen ki muskaan mein poore ghar ki barkat basti hai."
            )
            SisterShayariType.LOVE -> listOf(
                "Maa ke baad sabse zyada fikr jo karti hai wo behen hai,\nHar chhoti si baat par jo pyaar se daant-ti hai wo behen hai.\nKhushnaseeb hote hain wo log jinke paas aisi behen ho,\nJo har kadam par apna saath aur sneh bharti hai.",
                "Dil se izzat aur beintehaa sneh hai apni behen ke liye,\nHar khushi kam lagti hai uske ek hasne ke liye.\nBhagwan se bas yahi prarthana hai har roz,\nHar sukh aur kamyabi likhi ho meri behen ke liye."
            )
            SisterShayariType.FUNNY -> listOf(
                "Din bhar ladna aur mummy se meri chugli lagana uska kaam hai,\nPar mere bina ek din bhi na reh paaye, aisa uska naam hai.\nRemote chheen kar khud ko ghar ki queen samajhti hai,\nPhir bhi meri is shaitaan behen par meri jaan kurbaan hai.",
                "Chocolate aadhi chheen lena aur bill mere sar daal dena,\nHar photo mein mujhe ajeeb shakal banane ko kehna.\nPar jab koi aur kuch bole toh sher ki tarah lad jaati hai,\nMeri dramebaaz behen duniya mein sabse pyaari kehlaati hai."
            )
            SisterShayariType.BIG_SISTER -> listOf(
                "Maa jaisi mamta aur dost jaisa saath hoti hai Badi Behen,\nHar galat raaste se bachane wala haath hoti hai Badi Behen.\nUski daant mein bhi chhupa hota hai dher saara pyaar,\nPoore parivaar ki sabse mazboot baat hoti hai Badi Behen.",
                "Badi Behen sirf umar mein badi nahi hoti,\nWo har zimmedari mein maa-baap ke saath khadi hoti hai.\nUska aashirwad aur muskaan mil jaaye toh kaafi hai,\nHar mushkil ke aage uski dua sabse badi hoti hai."
            )
            SisterShayariType.LITTLE_SISTER -> listOf(
                "Ghar ki sabse pyari gudiya aur sabki laadi hoti hai Chhoti Behen,\nApni masoom muskaan se sabka dil jeet leti hai Chhoti Behen.\nChahe kitni bhi badi ho jaaye hamari nazron mein,\nHamesha ek nanhi pari jaisi pyaari rehti hai Chhoti Behen.",
                "Chhoti Behen ki hasi se poore ghar mein ronaq chhaa jaati hai,\nUski har chhoti farmaish dil ko sukoon de jaati hai.\nKabhi shaitani, kabhi pyaar, yahi toh uski pehchaan hai,\nHamari chhoti behen poore parivaar ki jaan hai."
            )
            SisterShayariType.BIRTHDAY -> listOf(
                "Janamdin ki lakh lakh badhai ho meri pyaari behen,\nSada khilte rahein tere jeevan ke har chaman.\nTeri har khwahish poori ho aur har pal muskuraye tu,\nKhushiyon se bhara rahe hamesha tera aangan.",
                "Aaj meri pyaari behen ka sabse khaas din aaya hai,\nKhushiyon aur duaon ka pyara paigaam laaya hai.\nHar saal teri kamyabi aur sehat badhti rahe yahi dua hai,\nTujh jaisi behen paa kar poora ghar muskuraaya hai."
            )
            SisterShayariType.RAKSHA_BANDHAN -> listOf(
                "Resham ka yeh dhaaga sirf ek rakhi nahi hai,\nYeh bhai-behen ke vishwas ki sabse sachi saakshi hai.\nJab tak saans hai tab tak teri har khushi ki hifazat karunga,\nMeri pyaari behen, tere bina meri har manzil adhuri si hai.",
                "Kachche dhaage mein bandha hai umar bhar ka waada,\nHar janam mein mile mujhe teri rakhi, yahi hai iraada.\nRaksha Bandhan ka yeh tyohar hamesha yaad dilata hai,\nKi bhai-behen ka pyaar duniya mein sabse zyada hai."
            )
            SisterShayariType.MISSING_SISTER -> listOf(
                "Ghar ka har kona aaj bhi teri awaaz ko yaad karta hai,\nChai ki table par tera hissa aaj bhi intezaar karta hai.\nChahe kitni bhi door ho jaaye zindagi ke raaste,\nDil har roz apni pyaari behen se milne ki fariyad karta hai.",
                "Jab shaam ko ghar mein khamoshi chhaa jaati hai,\nTab teri har masti aur muskaan bahut yaad aati hai.\nJaldi milne aana apni purani yaadon ko taaza karne,\nTere bina is ghar ki har khushi adhuri reh jaati hai."
            )
            SisterShayariType.BEST_SISTER -> listOf(
                "Duniya ki bheed mein sabse anmol heera hai meri behen,\nHar dukh mein himmat aur har sukh mein savera hai meri behen.\nKisi bhi inaam ya taaj ki zaroorat nahi mujhe,\nKyunki meri duniya ki sabse Best Sister hai meri behen."
            )
            SisterShayariType.MARRIED_SISTER -> listOf(
                "Naye ghar ki roshni ban kar chali gayi meri pyaari behen,\nDua hai hamesha khushhaal rahe tera naya aangan.\nMayke ki yaadon mein tera naam aaj bhi sabse upar hai,\nSasural mein bhi sada chamakta rahe tera jeevan.",
                "Shaadi ke baad jab tu vida hui toh aankhein nam ho gayi,\nPar teri khushiyon ki dua se har udaasi kam ho gayi.\nApne naye parivaar mein bhi aise hi pyaar baant-ti rehna,\nTu jahan rahe wahan barkat ho, yahi prarthana har dum ho gayi."
            )
        }
    }

    private fun birthdaySamplesFor(type: BirthdayShayariType): List<String> = when (type) {
        BirthdayShayariType.GENERAL -> listOf(
            "Suraj roz nikalta hai par aaj ka din kuch khaas hai,\nHar taraf khushiyon aur duaon ka meetha ehsaas hai.\nJanamdin mubarak ho aapko dil ki gehraiyon se,\nAapka har aane wala saal ho khushhaal, yahi hamari aas hai.",
            "Khushiyon ki baarish ho aur har sapna poora ho jaaye,\nAapki muskaan se har udaas lamha roshan ho jaaye.\nDil se dua hai is naye saal mein kamyabi kadam choome,\nJanamdin ka yeh pyara din sada yaadgaar ban jaaye."
        )
        BirthdayShayariType.EMOTIONAL -> listOf(
            "Waqt guzar jaata hai par aapki ahmiyat kabhi kam nahi hoti,\nAap jaise insaan ki kami kabhi kisi se poori nahi hoti.\nAaj aapke janamdin par bas itni si dua maangte hain,\nAapki aankhon mein kabhi kisi dukh ki nami nahi hoti.",
            "Zindagi ke safar mein bahut log mile par aap jaisa koi nahi,\nHar mushkil mein jo muskurakar saath de aisa koi nahi.\nBhagwan aapko lambi umar aur beintehaa sukoon de,\nAapki khushi se badhkar hamare liye aur kuch bhi nahi."
        )
        BirthdayShayariType.FUNNY -> listOf(
            "Ek aur saal umar badh gayi par harkatein wahi purani hain,\nCake ka pehla tukda chheen lene ki aadat suhani hai.\nParty toh ab banti hai boss bina kisi bahane ke,\nJanamdin mubarak ho, aaj kharche ki zimmedari tumhari hai!",
            "Mombattiyaan zyada aur cake chhota padne laga hai ab,\nPar dil se toh tum aaj bhi bilkul bachche ho jab!\nKhush raho, haste raho aur treat dena mat bhoolna,\nHappy Birthday yaar, aaj saari duniya jhoomne lagi hai ab!"
        )
        BirthdayShayariType.HEART_TOUCHING -> listOf(
            "Phoolon ne amrit ka jaam bheja hai,\nTaaron ne gagan se salaam bheja hai.\nKhushiyon bhari rahe har subah aapki,\nHumne dil se janamdin ka yeh pyara paigaam bheja hai.",
            "Har raah aasaan ho aur har mod par roshni milti rahe,\nAapke jeevan ki bagiya sada phoolon si khilti rahe.\nNa aaye kabhi koi gham aapke paas bhi galti se,\nBas yahi dua aaj har dil se nikalti rahe."
        )
        BirthdayShayariType.BEAUTIFUL_WISHES -> listOf(
            "Subah ki pehli kiran jaisa ujala ho aapke jeevan mein,\nKhushboo aur sukoon bhara rahe har pal aangan mein.\nNaya saal laaye sehat, barkat aur laakhon muskaanein,\nSada chamakte rahein aap apne har sapne ke gagan mein."
        )
        BirthdayShayariType.UNIQUE -> listOf(
            "Taareef ke lafz kam pad jaayein aisi aapki shaksiyat hai,\nHar kisi ke chehre par muskaan laana aapki khoobsurat aadat hai.\nJanamdin par bas itna kehna hai ki aap bilkul bemisaal ho,\nAapke hone se hi har mehfil mein roshan khubsurati hai."
        )
        BirthdayShayariType.SPECIAL -> listOf(
            "Aaj aasmaan bhi kuch zyada hi chamak raha hai,\nKyunki ek khaas sitare ka janamdin jo aaya hai.\nHar dua qubool ho aapki aur har khwab haqeeqat bane,\nDil se aapke liye khushiyon ka samandar laya hai."
        )
        BirthdayShayariType.MOTIVATIONAL -> listOf(
            "Naye saal ke saath naye iraadon ki udaan bharo,\nJo kal adhura reh gaya tha aaj usse poora karo.\nAapke andar wo taqat hai jo har manzil paa sakti hai,\nJanamdin Mubarak — ab har din apni kamyabi ke naam karo!"
        )
        BirthdayShayariType.CUTE -> listOf(
            "Meethi si muskaan aur pyaari si baatein aapki,\nChhupke se jeet leti hain sabke dil yeh aadatein aapki.\nChocolate se bhi zyada sweet ho aapka yeh birthday day,\nSada khush raho, yahi chhoti si wish hai hamari aapke liye!"
        )
        BirthdayShayariType.SHORT -> listOf(
            "Har pal khushiyon se bhara rahe aapka jahaan,\nJanamdin Mubarak ho, sada chamakta rahe aapka naam!",
            "Aapki muskaan kabhi kam na ho aur har sapna poora ho,\nDil se Janamdin ki dher saari shubhkamnayein!"
        )
        BirthdayShayariType.LONG -> listOf(
            "Aaj ka din khushiyon ki ek nayi kahani le kar aaya hai,\nHar taraf pyar, umeed aur roshni ka paigaam laya hai.\nPeechle saal ki saari thakan aur gham ko peeche chhod do,\nAane wala har kal aapki zindagi mein nayi bahar laya hai."
        )
    }
}
