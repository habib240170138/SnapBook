package com.example.snapbook.ui.portofolio

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.example.snapbook.base.BaseImageActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityFormPortofolioBinding
import com.example.snapbook.util.Constants
import com.example.snapbook.util.StorageHelper
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.firestore.FirebaseFirestore

// ===== HALAMAN 13: FORM PORTOFOLIO (ADMIN) - 1 foto atau BANYAK foto sekaligus =====
class FormPortofolioActivity : BaseImageActivity() {

    private lateinit var b: ActivityFormPortofolioBinding
    private val db = FirebaseFirestore.getInstance()
    private var itemId: String? = null
    private var fotoUrl = ""
    private var selectedUri: Uri? = null
    private var banyak: List<Uri> = emptyList()

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFormPortofolioBinding.inflate(layoutInflater)
        setContentView(b.root)

        itemId = intent.getStringExtra(Constants.EXTRA_ID)
        setupToolbar(b.toolbar, if (itemId == null) getString(R.string.tambah_foto) else getString(R.string.ubah_foto))
        b.actKategori.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, Constants.KATEGORI)
        )
        itemId?.let { loadData(it) }

        // Mode banyak foto hanya untuk tambah baru
        b.btnPilihBanyak.visibility = if (itemId == null) View.VISIBLE else View.GONE
        b.btnPilihFoto.setOnClickListener { showImageChooser() }
        b.btnPilihBanyak.setOnClickListener { pickMultipleImages() }
        b.btnSimpan.setOnClickListener { simpan() }
    }

    // --- 2. Satu foto terpilih dari kamera/galeri ---
    override fun onImageSelected(uri: Uri) {
        selectedUri = uri
        banyak = emptyList()
        b.tvJumlah.text = ""
        b.imgPreview.setImageURI(uri)
    }

    // --- 3. Banyak foto terpilih dari galeri ---
    override fun onImagesSelected(uris: List<Uri>) {
        banyak = uris
        selectedUri = null
        b.imgPreview.setImageURI(uris.first())
        b.tvJumlah.text = getString(R.string.foto_dipilih, uris.size)
    }

    // --- 4. Isi form saat mode ubah ---
    private fun loadData(id: String) {
        db.collection(Constants.COL_PORTOFOLIO).document(id).get().addOnSuccessListener { doc ->
            b.etJudul.setText(doc.getString("judul"))
            b.actKategori.setText(doc.getString("kategori"), false)
            fotoUrl = doc.getString("fotoUrl") ?: ""
            if (fotoUrl.isNotEmpty()) Glide.with(this).load(fotoUrl).centerCrop().into(b.imgPreview)
        }
    }

    // --- 5. Validasi lalu simpan (1 foto / banyak foto) ---
    private fun simpan() {
        val judul = b.etJudul.text.toString().trim()
        val kategori = b.actKategori.text.toString().trim()
        if (kategori.isEmpty()) {
            toast(getString(R.string.kategori_wajib_diisi))
            return
        }
        if (banyak.isEmpty() && judul.isEmpty()) {
            toast(getString(R.string.judul_wajib_diisi))
            return
        }
        if (banyak.isEmpty() && selectedUri == null && fotoUrl.isEmpty()) {
            toast(getString(R.string.pilih_foto_dari_kamera_atau))
            return
        }
        setLoading(true)
        if (banyak.isNotEmpty()) {
            uploadBanyak(if (judul.isEmpty()) kategori else judul, kategori)
            return
        }
        val uri = selectedUri
        if (uri != null) {
            StorageHelper.upload(this, "portofolio", uri,
                onSuccess = { url -> fotoUrl = url; simpanSatu(judul, kategori) },
                onError = { setLoading(false); toast(it) })
        } else {
            simpanSatu(judul, kategori)
        }
    }

    // --- 6. Simpan 1 foto ---
    private fun simpanSatu(judul: String, kategori: String) {
        val data = hashMapOf<String, Any>("judul" to judul, "kategori" to kategori, "fotoUrl" to fotoUrl)
        val col = db.collection(Constants.COL_PORTOFOLIO)
        val ref = itemId?.let { col.document(it) } ?: col.document()
        ref.set(data)
            .addOnSuccessListener { toast(getString(R.string.foto_tersimpan)); finish() }
            .addOnFailureListener { setLoading(false); toastError(it) }
    }

    // --- 7. Upload BANYAK foto satu per satu (judul diberi nomor otomatis) ---
    private fun uploadBanyak(dasarJudul: String, kategori: String, index: Int = 0, gagal: Int = 0) {
        if (index >= banyak.size) {
            toast(if (gagal == 0) getString(R.string.foto_tersimpan_2, banyak.size) else getString(R.string.tersimpan_gagal, banyak.size - gagal, gagal))
            finish()
            return
        }
        b.tvJumlah.text = getString(R.string.mengunggah_dari, index + 1, banyak.size)
        StorageHelper.upload(this, "portofolio", banyak[index],
            onSuccess = { url ->
                val judul = if (banyak.size > 1) "$dasarJudul ${index + 1}" else dasarJudul
                db.collection(Constants.COL_PORTOFOLIO).document()
                    .set(hashMapOf("judul" to judul, "kategori" to kategori, "fotoUrl" to url))
                    .addOnCompleteListener { t ->
                        uploadBanyak(dasarJudul, kategori, index + 1, if (t.isSuccessful) gagal else gagal + 1)
                    }
            },
            onError = { uploadBanyak(dasarJudul, kategori, index + 1, gagal + 1) })
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnSimpan.isEnabled = !loading
        b.btnPilihBanyak.isEnabled = !loading
    }
}
