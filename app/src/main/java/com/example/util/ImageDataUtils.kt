package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageDataUtils {
    private const val DATA_PREFIX = "data:image/jpeg;base64,"

    /**
     * Converts a Photo Picker URI into a compact JPEG Base64 data URI (<= ~200 KB)
     * so it persists cleanly in both Room DB and Cloud Firestore without extra storage permissions.
     */
    fun uriToCompactDataUri(context: Context, uri: Uri, maxDimPx: Int = 720, quality: Int = 68): String? {
        return runCatching {
            val rawBitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            val scaled = scaleDown(rawBitmap, maxDimPx)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val bytes = baos.toByteArray()
            if (bytes.size > 480_000) {
                val smaller = scaleDown(scaled, 480)
                baos.reset()
                smaller.compress(Bitmap.CompressFormat.JPEG, 55, baos)
            }
            DATA_PREFIX + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    fun isDataUri(raw: String): Boolean = raw.startsWith("data:image/")

    fun decodeDataUri(raw: String): ImageBitmap? {
        if (!isDataUri(raw)) return null
        return runCatching {
            val comma = raw.indexOf(',')
            if (comma < 0) return null
            val b64 = raw.substring(comma + 1)
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}
