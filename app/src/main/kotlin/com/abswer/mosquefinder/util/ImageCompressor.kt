package com.abswer.mosquefinder.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageCompressor {
  const val MAX_PHOTO_BYTES = 50 * 1024 // 50 KB limit for temporary Firestore submissionPhotos
  const val MAX_EXTERNAL_PHOTO_BYTES = 150 * 1024 // 150 KB crisp WebP when stored on GitHub/GitLab
  private const val INITIAL_MAX_DIM = 960

  suspend fun compressToWebpUnderLimit(
    context: Context,
    uri: Uri,
    maxBytes: Int = MAX_PHOTO_BYTES,
  ): ByteArray? = withContext(Dispatchers.IO) {
    runCatching {
      val resolver = context.contentResolver
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

      var sampleSize = 1
      while (
        bounds.outWidth / sampleSize > INITIAL_MAX_DIM * 2 ||
        bounds.outHeight / sampleSize > INITIAL_MAX_DIM * 2
      ) {
        sampleSize *= 2
      }

      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOpts)
      } ?: return@withContext null

      var currentBitmap = scaleDown(decoded, INITIAL_MAX_DIM)
      if (currentBitmap !== decoded) decoded.recycle()

      try {
        val format =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
          } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
          }

        var targetDim = INITIAL_MAX_DIM
        repeat(4) {
          for (quality in listOf(80, 65, 50, 35, 25)) {
            val out = ByteArrayOutputStream()
            currentBitmap.compress(format, quality, out)
            val bytes = out.toByteArray()
            if (bytes.size <= maxBytes) {
              return@withContext bytes
            }
          }
          targetDim = (targetDim * 0.72f).roundToInt().coerceAtLeast(320)
          val resized = scaleDown(currentBitmap, targetDim)
          if (resized !== currentBitmap) {
            currentBitmap.recycle()
            currentBitmap = resized
          }
        }
        null
      } finally {
        if (!currentBitmap.isRecycled) {
          currentBitmap.recycle()
        }
      }
    }.getOrNull()
  }

  private fun scaleDown(source: Bitmap, maxDimension: Int): Bitmap {
    val maxSide = max(source.width, source.height)
    if (maxSide <= maxDimension) return source
    val ratio = maxDimension.toFloat() / maxSide.toFloat()
    val width = (source.width * ratio).roundToInt().coerceAtLeast(1)
    val height = (source.height * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, width, height, true)
  }
}
