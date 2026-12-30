package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.min

data class RedPenAnnotation(
    val x: Float,       // normalized 0f..1f
    val y: Float,       // normalized 0f..1f
    val type: String,   // "tick", "cross", "circle", "underline", "comment"
    val comment: String
)

object RedPenAnnotator {

    /**
     * Renders crisp RPSC examiner red-pen marks, circled total score stamp,
     * margin comments, and official evaluation footer directly onto a copy of
     * the student's uploaded answer sheet Bitmap (or creates a clean ruled page
     * if the student submitted typed text without an image).
     */
    fun renderCheckedSheet(
        source: Bitmap?,
        typedText: String,
        marksAwarded: Float,
        maxMarks: Float,
        gradeLabel: String,
        annotations: List<RedPenAnnotation>
    ): Bitmap {
        val base = if (source != null) {
            val scale = min(1f, 960f / source.width.coerceAtLeast(1).toFloat())
            val w = (source.width * scale).toInt().coerceAtLeast(480)
            val h = (source.height * scale).toInt().coerceAtLeast(620)
            val scaled = Bitmap.createScaledBitmap(source, w, h, true)
            scaled.copy(Bitmap.Config.ARGB_8888, true)
        } else {
            createRuledAnswerSheet(typedText)
        }

        val canvas = Canvas(base)
        val w = base.width.toFloat()
        val h = base.height.toFloat()
        val red = Color.rgb(220, 24, 38)
        val redBg = Color.argb(38, 220, 24, 38)

        val inkStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.0085f).coerceIn(4f, 9f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        val thinStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.005f).coerceIn(2.5f, 5f)
            strokeCap = Paint.Cap.ROUND
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            textSize = (w * 0.032f).coerceIn(18f, 32f)
        }

        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(232, 255, 244, 244)
            style = Paint.Style.FILL
        }

        // Draw subtle examiner red margin border on left
        thinStroke.alpha = 90
        canvas.drawLine(w * 0.09f, h * 0.02f, w * 0.09f, h * 0.92f, thinStroke)
        thinStroke.alpha = 255

        // Draw each Gemini-guided red-pen annotation
        annotations.take(8).forEach { ann ->
            val cx = (ann.x.coerceIn(0.10f, 0.86f)) * w
            val cy = (ann.y.coerceIn(0.15f, 0.84f)) * h
            when (ann.type.lowercase()) {
                "tick" -> {
                    val p = Path().apply {
                        moveTo(cx - 18f, cy + 2f)
                        lineTo(cx - 4f, cy + 16f)
                        lineTo(cx + 24f, cy - 18f)
                    }
                    canvas.drawPath(p, inkStroke)
                }
                "cross" -> {
                    canvas.drawLine(cx - 14f, cy - 14f, cx + 14f, cy + 14f, inkStroke)
                    canvas.drawLine(cx + 14f, cy - 14f, cx - 14f, cy + 14f, inkStroke)
                }
                "circle" -> {
                    canvas.drawOval(RectF(cx - 42f, cy - 22f, cx + 42f, cy + 22f), thinStroke)
                }
                "underline" -> {
                    canvas.drawLine(cx - 45f, cy + 10f, cx + 55f, cy + 10f, inkStroke)
                    canvas.drawLine(cx - 40f, cy + 18f, cx + 48f, cy + 18f, thinStroke)
                }
                else -> {
                    canvas.drawCircle(cx, cy, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red })
                }
            }

            if (ann.comment.isNotBlank()) {
                val label = ann.comment.trim().take(28)
                val tw = textPaint.measureText(label)
                val padX = 12f
                val left = (cx + 20f).coerceAtMost(w - tw - padX * 2 - 14f).coerceAtLeast(14f)
                val top = (cy - textPaint.textSize).coerceIn(14f, h - 100f)
                val rect = RectF(left, top, left + tw + padX * 2, top + textPaint.textSize + 14f)
                canvas.drawRoundRect(rect, 12f, 12f, pillFill)
                canvas.drawRoundRect(rect, 12f, 12f, thinStroke)
                canvas.drawText(label, left + padX, rect.bottom - 10f, textPaint)
            }
        }

        // Top-right BOLD RED CIRCLED SCORE STAMP (classic RPSC examiner style)
        val stampRadius = (w * 0.115f).coerceIn(62f, 108f)
        val sx = w - stampRadius - 22f
        val sy = stampRadius + 20f
        canvas.save()
        canvas.rotate(-9f, sx, sy)
        canvas.drawCircle(sx, sy, stampRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 255, 245, 245)
            style = Paint.Style.FILL
        })
        canvas.drawCircle(sx, sy, stampRadius, inkStroke)
        canvas.drawCircle(sx, sy, stampRadius - 10f, thinStroke)

        val scoreStr = if (marksAwarded % 1f == 0f) marksAwarded.toInt().toString() else String.format("%.1f", marksAwarded)
        val maxStr = if (maxMarks % 1f == 0f) maxMarks.toInt().toString() else String.format("%.1f", maxMarks)
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = stampRadius * 0.56f
        }
        canvas.drawText("$scoreStr/$maxStr", sx, sy + stampRadius * 0.10f, scorePaint)
        val gradePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = stampRadius * 0.24f
        }
        canvas.drawText(gradeLabel.uppercase().take(12), sx, sy + stampRadius * 0.44f, gradePaint)
        canvas.restore()

        // Diagonal subtle red watermark banner at bottom
        val footerHeight = (h * 0.068f).coerceIn(48f, 70f)
        val footerRect = RectF(0f, h - footerHeight, w, h)
        canvas.drawRect(footerRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 130, 12, 24) })
        canvas.drawRect(0f, h - footerHeight, w, h - footerHeight + 3f, Paint().apply { color = Color.rgb(245, 158, 11) })
        val footerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = (w * 0.027f).coerceIn(15f, 24f)
        }
        canvas.drawText("RED-PEN CHECKED • SUPER RAS RAJASTHAN AI EXAMINER", w / 2f, h - footerHeight / 2f + 7f, footerText)

        // Subtle red highlight wash inside top-left
        canvas.drawRoundRect(
            RectF(14f, 14f, w * 0.50f, 62f), 14f, 14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = redBg }
        )
        canvas.drawText("RAS Mains Copy Evaluated", 28f, 47f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = (w * 0.028f).coerceIn(16f, 24f)
        })

        return base
    }

    private fun createRuledAnswerSheet(text: String): Bitmap {
        val w = 780
        val h = 980
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(252, 250, 242))

        val linePaint = Paint().apply { color = Color.argb(90, 120, 150, 210); strokeWidth = 2f }
        var y = 130f
        while (y < h - 80f) {
            c.drawLine(40f, y, w - 40f, y, linePaint)
            y += 44f
        }
        val marginPaint = Paint().apply { color = Color.argb(110, 220, 60, 60); strokeWidth = 3f }
        c.drawLine(90f, 80f, 90f, h - 80f, marginPaint)

        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 42, 95)
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val words = text.ifBlank { "Student submitted RAS Mains answer copy." }.split(Regex("\\s+"))
        var curLine = ""
        var rowY = 122f
        val maxW = w - 160f
        for (word in words) {
            val test = if (curLine.isEmpty()) word else "$curLine $word"
            if (ink.measureText(test) > maxW) {
                c.drawText(curLine, 108f, rowY, ink)
                rowY += 44f
                curLine = word
                if (rowY > h - 110f) break
            } else {
                curLine = test
            }
        }
        if (curLine.isNotEmpty() && rowY <= h - 110f) {
            c.drawText(curLine, 108f, rowY, ink)
        }
        return bmp
    }

    fun bitmapToCompactDataUri(bitmap: Bitmap, maxWidth: Int = 720, quality: Int = 62): String {
        val scale = min(1f, maxWidth.toFloat() / bitmap.width.coerceAtLeast(1).toFloat())
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap
        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, quality, out)
        val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        return "data:image/jpeg;base64,$b64"
    }
}
