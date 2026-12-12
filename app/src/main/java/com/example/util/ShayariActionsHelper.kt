package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ShayariBranding
import com.example.model.ShayariItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ShareTarget {
    SYSTEM_CHOOSER,
    WHATSAPP,
    INSTAGRAM,
    IMAGE_SHARE
}

object ShayariActionsHelper {

    fun copyToClipboard(context: Context, item: ShayariItem) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Shayari King AI", item.copyableText)
        clipboard.setPrimaryClip(clip)
    }

    fun shareText(context: Context, item: ShayariItem, target: ShareTarget): Boolean {
        val text = item.copyableText
        return when (target) {
            ShareTarget.WHATSAPP -> {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                    setPackage("com.whatsapp")
                }
                launchWithFallback(context, intent, text)
            }
            ShareTarget.INSTAGRAM -> {
                val uri = createTempCardUri(context, item)
                if (uri != null) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, text)
                        setPackage("com.instagram.android")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        val fallback = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, text)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(fallback, "Share Shayari Card"))
                        true
                    }
                } else {
                    shareGenericText(context, text)
                }
            }
            ShareTarget.IMAGE_SHARE -> {
                val uri = createTempCardUri(context, item)
                if (uri != null) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, text)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Shayari Card"))
                    true
                } else {
                    shareGenericText(context, text)
                }
            }
            ShareTarget.SYSTEM_CHOOSER -> shareGenericText(context, text)
        }
    }

    private fun launchWithFallback(context: Context, targetedIntent: Intent, text: String): Boolean {
        return try {
            context.startActivity(targetedIntent)
            true
        } catch (_: Exception) {
            shareGenericText(context, text)
            false
        }
    }

    private fun shareGenericText(context: Context, text: String): Boolean {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Shayari"))
        return true
    }

    suspend fun saveShayariImageToGallery(context: Context, item: ShayariItem): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderShayariCardBitmap(context, item)
                val filename = "ShayariKingAI_${System.currentTimeMillis()}.png"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/ShayariKingAI"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Unable to create image entry in Gallery")
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: error("Failed to write Shayari image")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    "Saved to Pictures/ShayariKingAI/$filename"
                } else {
                    val outDir = File(context.cacheDir, "shayari_cards").apply { mkdirs() }
                    val file = File(outDir, filename)
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    "Saved card: $filename"
                }
            }
        }

    private fun createTempCardUri(context: Context, item: ShayariItem): Uri? {
        return runCatching {
            val bitmap = renderShayariCardBitmap(context, item)
            val cacheDir = File(context.cacheDir, "shayari_cards").apply { mkdirs() }
            val file = File(cacheDir, "share_card_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()
    }

    fun renderShayariCardBitmap(context: Context, item: ShayariItem): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val lowerCat = item.categoryTitle.lowercase()
        val isSister = "sister" in lowerCat || "behen" in lowerCat || "raksha" in lowerCat
        val isBirthday = "birthday" in lowerCat || "wish" in lowerCat

        val bgStart = when {
            isSister -> Color.parseColor("#3B0D31")
            isBirthday -> Color.parseColor("#2A0B45")
            else -> Color.parseColor("#0A0614")
        }
        val bgMid = when {
            isSister -> Color.parseColor("#250A2B")
            isBirthday -> Color.parseColor("#1D0B38")
            else -> Color.parseColor("#180C33")
        }
        val bgEnd = when {
            isSister -> Color.parseColor("#14061B")
            isBirthday -> Color.parseColor("#110722")
            else -> Color.parseColor("#090512")
        }
        val accentGlow = when {
            isSister -> Color.parseColor("#FF6B9D")
            isBirthday -> Color.parseColor("#FBBF24")
            else -> Color.parseColor("#EC4899")
        }
        val secondaryGlow = when {
            isSister -> Color.parseColor("#A855F7")
            isBirthday -> Color.parseColor("#D946EF")
            else -> Color.parseColor("#8B5CF6")
        }

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(bgStart, bgMid, bgEnd),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ambient radial glows
        val glowPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.85f, height * 0.16f, 480f,
                intArrayOf(Color.argb(95, Color.red(accentGlow), Color.green(accentGlow), Color.blue(accentGlow)), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width * 0.85f, height * 0.16f, 480f, glowPaint1)

        val glowPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.15f, height * 0.84f, 520f,
                intArrayOf(Color.argb(95, Color.red(secondaryGlow), Color.green(secondaryGlow), Color.blue(secondaryGlow)), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width * 0.15f, height * 0.84f, 520f, glowPaint2)

        // Glassmorphic inner card
        val cardRect = RectF(72f, 88f, width - 72f, height - 88f)
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(140, 26, 16, 48)
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardFillPaint)

        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                intArrayOf(
                    Color.argb(170, Color.red(accentGlow), Color.green(accentGlow), Color.blue(accentGlow)),
                    Color.argb(140, Color.red(secondaryGlow), Color.green(secondaryGlow), Color.blue(secondaryGlow)),
                    Color.argb(160, 245, 196, 81)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardBorderPaint)

        val playfairTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.playfair_display)
        }.getOrNull() ?: Typeface.SERIF

        val outfitTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.outfit)
        }.getOrNull() ?: Typeface.SANS_SERIF

        // Top Category Pill
        val categoryLabel = "${item.categoryEmoji}  ${item.categoryTitle}"
        val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE68A")
            textSize = 32f
            typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pillWidth = (pillTextPaint.measureText(categoryLabel) + 84f).coerceAtMost(width - 200f)
        val pillRect = RectF(
            (width - pillWidth) / 2f,
            154f,
            (width + pillWidth) / 2f,
            224f
        )
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 255, 255, 255)
        }
        canvas.drawRoundRect(pillRect, 35f, 35f, pillBgPaint)
        canvas.drawText(categoryLabel, width / 2f, 200f, pillTextPaint)

        var contentStartY = 285f
        val recipient = item.recipientName
        if (!recipient.isNullOrBlank()) {
            val forPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentGlow
                textSize = 34f
                typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("✨ Dedicated to $recipient ✨", width / 2f, 290f, forPaint)
            contentStartY = 345f
        }

        // Main Poetry Body
        val poetrySize = when {
            item.text.length > 260 -> 40f
            item.text.length > 160 -> 46f
            else -> 52f
        }
        val poetryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAF6FF")
            textSize = poetrySize
            typeface = playfairTypeface
        }
        val textAreaWidth = (width - 220)
        val layout = StaticLayout.Builder.obtain(item.text, 0, item.text.length, poetryPaint, textAreaWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.18f)
            .build()

        val availableCenterY = contentStartY + ((980f - contentStartY) - layout.height) / 2f
        val drawY = availableCenterY.coerceAtLeast(contentStartY)

        canvas.save()
        canvas.translate(110f, drawY)
        layout.draw(canvas)
        canvas.restore()

        // Divider Line
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2.5f
            shader = LinearGradient(
                220f, 1055f, width - 220f, 1055f,
                intArrayOf(Color.TRANSPARENT, Color.parseColor("#F5C451"), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(220f, 1055f, width - 220f, 1055f, dividerPaint)

        // Mandatory Branding Footer
        val brandPaint1 = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C451")
            textSize = 40f
            typeface = Typeface.create(playfairTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val brandPaint2 = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F472B6")
            textSize = 34f
            typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(ShayariBranding.LINE_1, width / 2f, 1130f, brandPaint1)
        canvas.drawText(ShayariBranding.LINE_2, width / 2f, 1188f, brandPaint2)

        return bitmap
    }
}
