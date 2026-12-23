package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Zero-permission photo storage helper for the Photo Collage Memory widget.
 * Copies photos chosen via Android Photo Picker into private app-internal thumbnails
 * so memories stay visible across device reboots without any storage permissions.
 */
class PhotoCollageStore(private val context: Context) {

  private val collageDir: File
    get() = File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

  private val memoryCache = HashMap<String, ImageBitmap>()

  suspend fun importPickedPhotos(
    uris: List<Uri>,
    existingFiles: List<String>,
    maxPhotos: Int = MAX_PHOTOS,
  ): List<String> =
    withContext(Dispatchers.IO) {
      val updated = existingFiles.toMutableList()
      for (uri in uris) {
        if (updated.size >= maxPhotos) break
        // Safely try persistable URI read grant where supported (optional; thumbnails are cached locally).
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        val filename = saveDownsampledThumbnail(uri) ?: continue
        updated.add(filename)
      }
      updated.take(maxPhotos)
    }

  suspend fun loadThumbnails(filenames: List<String>): Map<String, ImageBitmap> =
    withContext(Dispatchers.IO) {
      val validSet = filenames.toHashSet()
      memoryCache.keys.retainAll(validSet)
      val result = LinkedHashMap<String, ImageBitmap>()
      for (name in filenames) {
        val cached = memoryCache[name]
        if (cached != null) {
          result[name] = cached
          continue
        }
        val file = File(collageDir, name)
        if (!file.exists()) continue
        val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: continue
        val img = bmp.asImageBitmap()
        memoryCache[name] = img
        result[name] = img
      }
      result
    }

  suspend fun deletePhoto(filename: String) {
    withContext(Dispatchers.IO) {
      memoryCache.remove(filename)
      runCatching {
        val file = File(collageDir, filename)
        if (file.exists()) file.delete()
      }
    }
  }

  suspend fun cleanupUnused(activeFiles: List<String>) {
    withContext(Dispatchers.IO) {
      val keep = activeFiles.toHashSet()
      collageDir.listFiles()?.forEach { file ->
        if (file.name !in keep) {
          memoryCache.remove(file.name)
          runCatching { file.delete() }
        }
      }
    }
  }

  private fun saveDownsampledThumbnail(uri: Uri): String? =
    runCatching {
      val resolver = context.contentResolver
      val bounds =
        BitmapFactory.Options().apply {
          inJustDecodeBounds = true
        }
      resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
      }
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sampleSize = 1
      val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
      while (maxDim / sampleSize > TARGET_MAX_PX * 2) {
        sampleSize *= 2
      }

      val decodeOpts =
        BitmapFactory.Options().apply {
          inSampleSize = sampleSize
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val raw =
        resolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

      val rotated = applyExifOrientationIfNeeded(uri, raw)
      val scale = (TARGET_MAX_PX.toFloat() / maxOf(rotated.width, rotated.height)).coerceAtMost(1f)
      val finalBmp =
        if (scale < 0.99f) {
          Bitmap.createScaledBitmap(
            rotated,
            (rotated.width * scale).toInt().coerceAtLeast(1),
            (rotated.height * scale).toInt().coerceAtLeast(1),
            true,
          )
        } else {
          rotated
        }

      val filename = "mem_${UUID.randomUUID()}.jpg"
      val outFile = File(collageDir, filename)
      FileOutputStream(outFile).use { fos ->
        finalBmp.compress(Bitmap.CompressFormat.JPEG, 84, fos)
      }
      if (finalBmp !== rotated) finalBmp.recycle()
      if (rotated !== raw) rotated.recycle()
      raw.recycle()
      filename
    }.getOrNull()

  private fun applyExifOrientationIfNeeded(uri: Uri, src: Bitmap): Bitmap {
    return runCatching {
      val orientation =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          ExifInterface(stream).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
          )
        } ?: ExifInterface.ORIENTATION_NORMAL

      val degrees =
        when (orientation) {
          ExifInterface.ORIENTATION_ROTATE_90 -> 90f
          ExifInterface.ORIENTATION_ROTATE_180 -> 180f
          ExifInterface.ORIENTATION_ROTATE_270 -> 270f
          else -> 0f
        }
      if (degrees == 0f) return src
      val matrix = Matrix().apply { postRotate(degrees) }
      Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }.getOrDefault(src)
  }

  companion object {
    const val MAX_PHOTOS = 4
    private const val DIR_NAME = "collage_photos"
    private const val TARGET_MAX_PX = 480
  }
}
