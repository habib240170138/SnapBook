package com.example.snapbook.ui.promo

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityFormPromoBinding
import com.example.snapbook.util.Constants
import com.example.snapbook.util.Utils
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

// ===== HALAMAN BARU: FORM TAMBAH/UBAH PROMO (ADMIN). ID dokumen = KODE promo =====
class FormPromoActivity : AppCompatActivity() {

    private lateinit var b: ActivityFormPromoBinding
    private val db = FirebaseFirestore.getInstance()
    private var kodeLama: String? = null
    private var berlaku: Date? = null

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFormPromoBinding.inflate(layoutInflater)
        setContentView(b.root)

        kodeLama = intent.getStringExtra(Constants.EXTRA_PROMO_KODE)
        setupToolbar(b.toolbar, if (kodeLama == null) getString(R.string.buat_promo) else getString(R.string.ubah_promo))

        b.actTipe.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, Constants.DAFTAR_TIPE_PROMO))
        b.actTipe.setText(Constants.TIPE_PERSEN, false)

        kodeLama?.let { loadData(it) }
        b.etBerlaku.setOnClickListener { pilihTanggal() }
        b.btnSimpan.setOnClickListener { simpan() }
    }

    // --- 2. Isi form saat mode ubah (kode tidak boleh diganti) ---
    private fun loadData(kode: String) {
        b.etKode.isEnabled = false
        db.collection(Constants.COL_PROMO).document(kode).get().addOnSuccessListener { d ->
            b.etKode.setText(kode)
            b.etJudul.setText(d.getString("judul"))
            b.etDeskripsi.setText(d.getString("deskripsi"))
            b.actTipe.setText(d.getString("tipe") ?: Constants.TIPE_PERSEN, false)
            b.etNilai.setText((d.getLong("nilai") ?: 0L).toString())
            b.etMin.setText((d.getLong("minTransaksi") ?: 0L).toString())
            berlaku = d.getDate("berlakuSampai")
            b.etBerlaku.setText(if (berlaku == null) "" else Utils.tanggal(berlaku))
            b.switchAktif.isChecked = d.getBoolean("aktif") != false
        }
    }

    // --- 3. Pemilih tanggal kedaluwarsa ---
    private fun pilihTanggal() {
        val picker = MaterialDatePicker.Builder.datePicker().setTitleText(getString(R.string.berlaku_sampai)).build()
        picker.addOnPositiveButtonClickListener {
            berlaku = Date(it)
            b.etBerlaku.setText(Utils.tanggal(berlaku))
        }
        picker.show(supportFragmentManager, "berlaku")
    }

    // --- 4. Validasi + simpan ---
    private fun simpan() {
        val kode = b.etKode.text.toString().trim().uppercase().replace(" ", "")
        val judul = b.etJudul.text.toString().trim()
        val tipe = b.actTipe.text.toString().trim()
        val nilai = b.etNilai.text.toString().trim().toLongOrNull()

        if (kode.isEmpty() || judul.isEmpty() || nilai == null || nilai <= 0) {
            toast(getString(R.string.kode_judul_dan_nilai_diskon))
            return
        }
        if (tipe == Constants.TIPE_PERSEN && nilai > 100) {
            toast(getString(R.string.diskon_persen_maksimal_100))
            return
        }
        setLoading(true)
        val data = hashMapOf<String, Any>(
            "judul" to judul,
            "deskripsi" to b.etDeskripsi.text.toString().trim(),
            "tipe" to tipe,
            "nilai" to nilai,
            "minTransaksi" to (b.etMin.text.toString().trim().toLongOrNull() ?: 0L),
            "aktif" to b.switchAktif.isChecked
        )
        berlaku?.let { data["berlakuSampai"] = it }
        db.collection(Constants.COL_PROMO).document(kode).set(data)
            .addOnSuccessListener { toast(getString(R.string.promo_tersimpan)); finish() }
            .addOnFailureListener { setLoading(false); toastError(it) }
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnSimpan.isEnabled = !loading
    }
}
