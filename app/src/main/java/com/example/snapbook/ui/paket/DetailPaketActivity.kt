package com.example.snapbook.ui.paket

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityDetailPaketBinding
import com.example.snapbook.ui.booking.FormBookingActivity
import com.example.snapbook.util.Constants
import com.example.snapbook.util.Session
import com.example.snapbook.util.Utils
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.firestore.FirebaseFirestore

// ===== HALAMAN 6: DETAIL PAKET (fitur, harga coret; tombol Booking hanya untuk USER) =====
class DetailPaketActivity : AppCompatActivity() {

    private lateinit var b: ActivityDetailPaketBinding

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDetailPaketBinding.inflate(layoutInflater)
        setContentView(b.root)
        setupToolbar(b.toolbar, getString(R.string.detail_paket))

        val id = intent.getStringExtra(Constants.EXTRA_ID) ?: run { finish(); return }
        b.btnBooking.visibility = if (Session.isAdmin(this)) View.GONE else View.VISIBLE
        loadPaket(id)
    }

    // --- 2. Ambil data paket ---
    private fun loadPaket(id: String) {
        FirebaseFirestore.getInstance().collection(Constants.COL_PAKET).document(id).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) { finish(); return@addOnSuccessListener }
                val nama = doc.getString("nama") ?: ""
                val harga = doc.getLong("harga") ?: 0L
                val asli = doc.getLong("hargaAsli") ?: 0L
                b.tvNama.text = nama
                b.tvHarga.text = Utils.rupiah(harga)
                b.tvDurasi.text = getString(R.string.durasi_format, doc.getString("durasi") ?: "-")
                b.tvDeskripsi.text = doc.getString("deskripsi") ?: ""
                Glide.with(this).load(doc.getString("fotoUrl")).placeholder(R.drawable.ic_paket)
                    .centerCrop().into(b.imgFoto)

                // Lencana populer
                b.tvBadge.visibility = if (doc.getBoolean("populer") == true) View.VISIBLE else View.GONE

                // Harga coret
                if (asli > harga) {
                    b.tvHargaAsli.visibility = View.VISIBLE
                    b.tvHargaAsli.text = Utils.rupiah(asli)
                    b.tvHargaAsli.paintFlags = b.tvHargaAsli.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                }

                // Daftar fitur (centang)
                val fitur = (doc.getString("fitur") ?: "").lines().map { it.trim() }.filter { it.isNotEmpty() }
                b.tvFitur.text = if (fitur.isEmpty()) "-" else fitur.joinToString("\n") { "✓  $it" }

                // --- 3. Tombol booking -> form booking dengan paket terpilih ---
                b.btnBooking.setOnClickListener {
                    startActivity(Intent(this, FormBookingActivity::class.java)
                        .putExtra(Constants.EXTRA_PAKET_NAMA, nama))
                }
            }
            .addOnFailureListener { toastError(it) }
    }
}
