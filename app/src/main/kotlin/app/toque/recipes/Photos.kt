package app.toque.recipes

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.File

/** Photos envoyées par l'éditeur web : réduites, redressées et réencodées en JPEG sur le robot. */
object Photos {
    /** Photo d'une recette pour MQTT : JPEG de [maxHeight] pixels de haut au plus, en base64. */
    fun base64Jpeg(file: File, maxHeight: Int = 400): String? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outHeight / (sample * 2) >= maxHeight) sample *= 2
        val decoded = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }) ?: return null
        val bitmap = if (decoded.height > maxHeight) {
            val w = (decoded.width.toLong() * maxHeight / decoded.height).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, w, maxHeight, true).also { if (it !== decoded) decoded.recycle() }
        } else decoded
        return try {
            val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 80, it) }.toByteArray()
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        } finally {
            bitmap.recycle()
        }
    }

    /** Orientation EXIF (ExifInterface ne lit qu'un fichier sous Android 6). */
    private fun rotation(image: ByteArray, cacheDir: File): Int {
        val jpeg = image.size > 3 && image[0] == 0xFF.toByte() && image[1] == 0xD8.toByte()
        if (!jpeg) return 0
        val tmp = File.createTempFile("photo", ".jpg", cacheDir)
        return try {
            tmp.writeBytes(image)
            when (ExifInterface(tmp.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: Exception) {
            0
        } finally {
            tmp.delete()
        }
    }
}
