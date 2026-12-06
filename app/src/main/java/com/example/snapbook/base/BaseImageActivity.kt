package com.example.snapbook.base

import com.example.snapbook.R
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File

// ===== BASE: pilih foto dari KAMERA atau GALERI (dipakai form Paket & Portofolio) =====
abstract class BaseImageActivity : AppCompatActivity() {

    private var cameraUri: Uri? = null

    // --- 1. Launcher galeri ---
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { onImageSelected(it) }
        }

    // --- 2. Launcher kamera ---
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
            if (ok) cameraUri?.let { onImageSelected(it) }
        }

    // --- 2b. Launcher galeri BANYAK foto sekaligus ---
    private val multiLauncher =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { list ->
            if (!list.isNullOrEmpty()) onImagesSelected(list)
        }

    // --- 3. Dipanggil saat foto terpilih (diimplementasi anak kelas) ---
    abstract fun onImageSelected(uri: Uri)

    // --- 3b. Dipanggil saat banyak foto terpilih (opsional di-override) ---
    open fun onImagesSelected(uris: List<Uri>) {}

    // --- 3c. Buka galeri untuk pilih banyak foto ---
    protected fun pickMultipleImages() = multiLauncher.launch("image/*")

    // --- 4. Dialog pilihan sumber foto ---
    protected fun showImageChooser() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.pilih_sumber_foto))
            .setItems(arrayOf(getString(R.string.kamera), getString(R.string.galeri))) { _, which ->
                if (which == 0) openCamera() else galleryLauncher.launch("image/*")
            }
            .show()
    }

    // --- 5. Buka kamera, simpan ke cache lewat FileProvider ---
    private fun openCamera() {
        val dir = File(cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "snap_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }
}
