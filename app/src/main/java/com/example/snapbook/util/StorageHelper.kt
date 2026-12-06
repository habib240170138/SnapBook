package com.example.snapbook.util

import com.example.snapbook.R
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

// ===== STORAGE HELPER (TANPA FIREBASE STORAGE) =====
// Foto dikecilkan (maks 800 px), dikompres JPEG, lalu diubah menjadi teks Base64
// "data:image/jpeg;base64,...". Teks ini disimpan di field fotoUrl pada Firestore,
// dan Glide bisa langsung menampilkannya.
object StorageHelper {
    private const val MAX_SIZE = 800
    private const val JPEG_QUALITY = 70

    // --- 1. Fungsi utama (nama & hasil sama seperti versi Storage) ---
    fun upload(
        ctx: Context, folder: String, uri: Uri,
        onSuccess: (String) -> Unit, onError: (String) -> Unit
    ) {
        val main = Handler(Looper.getMainLooper())
        Thread {
            try {
                val result = toDataUri(ctx, uri)
                main.post { onSuccess(result) }
            } catch (e: Exception) {
                main.post { onError(ctx.pesanError(e)) }
            }
        }.start()
    }

    // --- 2. Baca foto, perkecil, putar sesuai EXIF, kompres, jadikan Base64 ---
    private fun toDataUri(ctx: Context, uri: Uri): String {
        val resolver = ctx.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > MAX_SIZE * 2 || bounds.outHeight / sample > MAX_SIZE * 2) sample *= 2

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw IllegalStateException(ctx.getString(R.string.err_foto_tidak_terbaca))

        val degrees = try {
            resolver.openInputStream(uri)?.use { s ->
                when (ExifInterface(s).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (e: Exception) { 0f }

        val scale = min(1f, MAX_SIZE.toFloat() / max(bmp.width, bmp.height))
        val matrix = Matrix().apply { postScale(scale, scale); postRotate(degrees) }
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)

        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        return "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
