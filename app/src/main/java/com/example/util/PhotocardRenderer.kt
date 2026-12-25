package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.PhotocardFormat
import com.example.data.PhotocardTheme
import java.io.File
import java.io.FileOutputStream

object PhotocardRenderer {

    private const val BLOGGER_WIDTH = 1600
    private const val BLOGGER_HEIGHT = 900
    private const val FACEBOOK_WIDTH = 1080
    private const val FACEBOOK_HEIGHT = 1920
    private const val DEFAULT_TEMPLATE_CATEGORY = "অনুসন্ধানী প্রতিবেদন"

    fun render(
        context: Context,
        category: String,
        headline: String,
        subline: String,
        theme: PhotocardTheme,
        format: PhotocardFormat = PhotocardFormat.BLOGGER_16_9,
    ): Bitmap {
        val isFacebook = format == PhotocardFormat.FACEBOOK_9_16
        val width = if (isFacebook) FACEBOOK_WIDTH else BLOGGER_WIDTH
        val height = if (isFacebook) FACEBOOK_HEIGHT else BLOGGER_HEIGHT
        val templateRes = if (isFacebook) R.drawable.tpl_facebook_9x16 else R.drawable.tpl_blogger_16x9
        val boxFillHex = if (isFacebook) "#001D4A" else "#011C47"

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw the user's exact official template background
        val templateBmp = BitmapFactory.decodeResource(context.resources, templateRes)
        if (templateBmp != null) {
            val destRect = RectF(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawBitmap(templateBmp, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))
            templateBmp.recycle()
        } else {
            canvas.drawColor(Color.parseColor(boxFillHex))
        }

        // Cleanly mask the faint dashed placeholder lines inside the framed box
        val innerMask = if (isFacebook) {
            RectF(78f, 628f, 1002f, 1514f)
        } else {
            RectF(110f, 326f, 1490f, 628f)
        }
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(boxFillHex)
        }
        canvas.drawRoundRect(innerMask, 16f, 16f, maskPaint)

        val bengaliFace = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        val displayFace = ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF

        // Content bounds with generous horizontal padding inside the box
        val contentLeft = innerMask.left + (if (isFacebook) 32f else 48f)
        val contentRight = innerMask.right - (if (isFacebook) 32f else 48f)
        val contentWidth = (contentRight - contentLeft).toInt()
        val contentCenterX = innerMask.centerX()

        val safeCategory = category.trim()
        val showCustomBadge = safeCategory.isNotEmpty() && safeCategory != DEFAULT_TEMPLATE_CATEGORY
        val isBreaking = theme == PhotocardTheme.CRIMSON_GOLD

        val safeHeadline = headline.trim().ifEmpty { "The Inside Report BD" }
        val headlineColor = when (theme) {
            PhotocardTheme.OBSIDIAN_GOLD -> Color.parseColor("#F4CE5A")
            else -> Color.parseColor("#FBFCFC")
        }

        // Pick dynamic font size so short headlines feel bold and long headlines stay inside the box
        val baseSize = if (isFacebook) {
            when {
                safeHeadline.length <= 45 -> 78f
                safeHeadline.length <= 85 -> 66f
                safeHeadline.length <= 130 -> 56f
                else -> 48f
            }
        } else {
            when {
                safeHeadline.length <= 40 -> 66f
                safeHeadline.length <= 75 -> 54f
                safeHeadline.length <= 115 -> 45f
                else -> 38f
            }
        }

        val maxLines = if (isFacebook) 8 else 4
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = headlineColor
            textSize = baseSize
            typeface = Typeface.create(bengaliFace, Typeface.BOLD)
            setShadowLayer(6f, 0f, 3f, Color.argb(140, 1, 10, 28))
        }

        var headlineLayout = StaticLayout.Builder
            .obtain(safeHeadline, 0, safeHeadline.length, headlinePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(if (isFacebook) 16f else 10f, 1.12f)
            .setMaxLines(maxLines)
            .build()

        // Reserve space for optional custom badge & subline
        val badgeHeight = if (showCustomBadge) (if (isFacebook) 78f else 54f) else 0f
        val safeSubline = subline.trim()
        val sublineHeight = if (safeSubline.isNotEmpty()) (if (isFacebook) 96f else 58f) else 0f
        val maxHeadlineHeight = innerMask.height() - badgeHeight - sublineHeight - (if (isFacebook) 64f else 28f)

        // Shrink font slightly if multi-line Bengali conjuncts push past box height
        var currentSize = baseSize
        while (headlineLayout.height > maxHeadlineHeight && currentSize > 26f) {
            currentSize -= 4f
            headlinePaint.textSize = currentSize
            headlineLayout = StaticLayout.Builder
                .obtain(safeHeadline, 0, safeHeadline.length, headlinePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(if (isFacebook) 12f else 8f, 1.08f)
                .setMaxLines(maxLines)
                .build()
        }

        val totalBlockHeight = badgeHeight + headlineLayout.height + sublineHeight
        var cursorY = innerMask.centerY() - totalBlockHeight / 2f

        // Optional custom badge inside top of the headline box (keeps template's baked pill untouched)
        if (showCustomBadge) {
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isBreaking) Color.WHITE else Color.parseColor("#021334")
                textSize = if (isFacebook) 30f else 22f
                typeface = Typeface.create(bengaliFace, Typeface.BOLD)
            }
            val textW = badgeTextPaint.measureText(safeCategory)
            val padX = if (isFacebook) 32f else 24f
            val pillH = if (isFacebook) 52f else 38f
            val pillW = (textW + padX * 2f).coerceAtMost(contentWidth.toFloat())
            val pillRect = RectF(
                contentCenterX - pillW / 2f,
                cursorY,
                contentCenterX + pillW / 2f,
                cursorY + pillH,
            )
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = if (isBreaking) {
                    LinearGradient(
                        pillRect.left, pillRect.top, pillRect.right, pillRect.bottom,
                        Color.parseColor("#B91C1C"), Color.parseColor("#DC2626"),
                        Shader.TileMode.CLAMP,
                    )
                } else {
                    LinearGradient(
                        pillRect.left, pillRect.top, pillRect.right, pillRect.bottom,
                        intArrayOf(
                            Color.parseColor("#A46D0A"),
                            Color.parseColor("#DEA11C"),
                            Color.parseColor("#F8D95F"),
                            Color.parseColor("#DEA11C"),
                        ),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                }
            }
            canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBg)
            val fm = badgeTextPaint.fontMetrics
            val textBaseline = pillRect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(safeCategory, contentCenterX - textW / 2f, textBaseline, badgeTextPaint)
            cursorY += badgeHeight
        }

        // Draw centered headline
        canvas.save()
        canvas.translate(contentLeft, cursorY)
        headlineLayout.draw(canvas)
        canvas.restore()
        cursorY += headlineLayout.height

        // Optional subtle gold divider + source/byline inside bottom of headline box
        if (safeSubline.isNotEmpty()) {
            val lineY = cursorY + (if (isFacebook) 28f else 18f)
            val lineHalfW = if (isFacebook) 140f else 120f
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    contentCenterX - lineHalfW, lineY,
                    contentCenterX + lineHalfW, lineY,
                    intArrayOf(
                        Color.parseColor("#00DEA11C"),
                        Color.parseColor("#DEA11C"),
                        Color.parseColor("#F8D95F"),
                        Color.parseColor("#DEA11C"),
                        Color.parseColor("#00DEA11C"),
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
                strokeWidth = if (isFacebook) 3f else 2.5f
            }
            canvas.drawLine(contentCenterX - lineHalfW, lineY, contentCenterX + lineHalfW, lineY, rulePaint)

            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E8C458")
                textSize = if (isFacebook) 30f else 22f
                typeface = Typeface.create(bengaliFace, Typeface.NORMAL)
            }
            val subLayout = StaticLayout.Builder
                .obtain(safeSubline, 0, safeSubline.length, subPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(1)
                .build()
            canvas.save()
            canvas.translate(contentLeft, lineY + (if (isFacebook) 18f else 10f))
            subLayout.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }

    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        val filename = "TheInsideReportBD_${System.currentTimeMillis()}.png"
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/TheInsideReportBD",
                    )
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            try {
                val compressed = resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } ?: false
                if (!compressed) {
                    resolver.delete(uri, null, null)
                    return false
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
                true
            } catch (_: Exception) {
                resolver.delete(uri, null, null)
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun shareBitmap(context: Context, bitmap: Bitmap, caption: String) {
        try {
            val dir = File(context.cacheDir, "photocards").apply { mkdirs() }
            val file = File(dir, "photocard_share.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$caption\n\nThe Inside Report BD\nhttps://theinsidereportbd.blogspot.com")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Photocard"))
        } catch (_: Exception) {
            // Silently ignore if no share target exists.
        }
    }
}
