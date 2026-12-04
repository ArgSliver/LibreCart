package com.librecart.app.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

enum class PhotoBucket(val folder: String, val maxDimPx: Int, val jpegQuality: Int) {
    ITEM("items", 1024, 84),
    CATEGORY("categories", 512, 85),
    STORE_LOGO("stores", 512, 88)
}

class PhotoStorage(private val context: Context) {

    fun createTempCameraUri(): Pair<Uri, File> {
        val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
        val tempFile = File(cameraDir, "cap_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return uri to tempFile
    }

    suspend fun importPhoto(sourceUri: Uri, bucket: PhotoBucket): String? = withContext(Dispatchers.IO) {
        try {
            // Pass 1: measure dimensions without allocating full bitmap
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > bucket.maxDimPx * 2) {
                sampleSize *= 2
            }

            // Read EXIF orientation if available
            val orientation = try {
                context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            // Pass 2: decode downsampled bitmap
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            // Rotate if EXIF requires it
            val rotated = applyExifOrientation(decoded, orientation)
            if (rotated !== decoded) decoded.recycle()

            // Scale precisely to maxDimPx
            val finalBitmap = scaleDownIfNeeded(rotated, bucket.maxDimPx)
            if (finalBitmap !== rotated) rotated.recycle()

            val destDir = File(context.filesDir, "photos/${bucket.folder}").apply { mkdirs() }
            val destFile = File(destDir, "${UUID.randomUUID()}.jpg")
            FileOutputStream(destFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, bucket.jpegQuality, out)
            }
            finalBitmap.recycle()

            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveRawBytes(bytes: ByteArray, bucket: PhotoBucket): String? = withContext(Dispatchers.IO) {
        try {
            val destDir = File(context.filesDir, "photos/${bucket.folder}").apply { mkdirs() }
            val destFile = File(destDir, "${UUID.randomUUID()}.jpg")
            destFile.writeBytes(bytes)
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deletePhoto(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists() && file.canonicalPath.startsWith(context.filesDir.canonicalPath)) {
                file.delete()
            }
        } catch (_: Exception) {
            // Ignore cleanup failures
        }
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = max(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = max(1, (w * ratio).roundToInt())
        val targetH = max(1, (h * ratio).roundToInt())
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
