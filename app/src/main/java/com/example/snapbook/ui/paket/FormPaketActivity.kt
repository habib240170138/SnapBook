package com.example.snapbook.ui.paket

import android.net.Uri
import android.os.Bundle
import android.view.View
import com.bumptech.glide.Glide
import com.example.snapbook.base.BaseImageActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityFormPaketBinding
import com.example.snapbook.util.Constants
import com.example.snapbook.util.StorageHelper
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.firestore.FirebaseFirestore

// ===== HALAMAN 12: FORM TAMBAH/UBAH PAKET (ADMIN) =====
class FormPaketActivity : BaseImageActivity() {

    private lateinit var b: ActivityFormPaketBinding
    private val db = FirebaseFirestore.getInstance()
    private var paketId: String? = null
    private var fotoUrl = ""
    private var selectedUri: Uri? = null

    // --- 1. Inisialisasi (mode tambah / ubah) ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFormPaketBinding.inflate(layoutInflater)
        setContentView(b.root)

        paketId = intent.getStringExtra(Constants.EXTRA_ID)
        setupToolbar(b.toolbar, if (paketId == null) getString(R.string.tambah_paket) else getString(R.string.ubah_paket))
        paketId?.let { loadData(it) }

        b.btnPilihFoto.setOnClickListener { showImageChooser() }
        b.btnSimpan.setOnClickListener { simpan() }
    }

    // --- 2. Foto terpilih dari kamera/galeri ---
    override fun onImageSelected(uri: Uri) {
        selectedUri = uri
        b.imgPreview.setImageURI(uri)
    }

    // --- 3. Isi form saat mode ubah ---
    private fun loadData(id: String) {
        db.collection(Constants.COL_PAKET).document(id).get().addOnSuccessListener { doc ->
            b.etNama.setText(doc.getString("nama"))
            b.etHarga.setText((doc.getLong("harga") ?: 0L).toString())
            val asli = doc.getLong("hargaAsli") ?: 0L
            if (asli > 0) b.etHargaAsli.setText(asli.toString())
            b.etDurasi.setText(doc.getString("durasi"))
            b.etFitur.setText(doc.getString("fitur"))
            b.etDeskripsi.setText(doc.getString("deskripsi"))
            b.switchPopuler.isChecked = doc.getBoolean("populer") == true
            fotoUrl = doc.getString("fotoUrl") ?: ""
            if (fotoUrl.isNotEmpty()) Glide.with(this).load(fotoUrl).centerCrop().into(b.imgPreview)
        }
    }

    // --- 4. Validasi, upload foto (bila ada), simpan ---
    private fun simpan() {
        val nama = b.etNama.text.toString().trim()
        val harga = b.etHarga.text.toString().trim().toLongOrNull()
        val durasi = b.etDurasi.text.toString().trim()

        if (nama.isEmpty() || harga == null || durasi.isEmpty()) {
            toast(getString(R.string.nama_harga_dan_durasi_wajib))
            return
        }
        setLoading(true)
        val uri = selectedUri
        if (uri != null) {
            StorageHelper.upload(this, "paket", uri,
                onSuccess = { url -> fotoUrl = url; simpanKeFirestore(nama, harga, durasi) },
                onError = { setLoading(false); toast(it) })
        } else {
            simpanKeFirestore(nama, harga, durasi)
        }
    }

    // --- 5. Simpan ke Firestore ---
    private fun simpanKeFirestore(nama: String, harga: Long, durasi: String) {
        val data = hashMapOf<String, Any>(
            "nama" to nama,
            "harga" to harga,
            "hargaAsli" to (b.etHargaAsli.text.toString().trim().toLongOrNull() ?: 0L),
            "durasi" to durasi,
            "fitur" to b.etFitur.text.toString().trim(),
            "deskripsi" to b.etDeskripsi.text.toString().trim(),
            "populer" to b.switchPopuler.isChecked,
            "fotoUrl" to fotoUrl
        )
        val col = db.collection(Constants.COL_PAKET)
        val ref = paketId?.let { col.document(it) } ?: col.document()
        ref.set(data)
            .addOnSuccessListener { toast(getString(R.string.paket_tersimpan)); finish() }
            .addOnFailureListener { setLoading(false); toastError(it) }
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnSimpan.isEnabled = !loading
    }
}
