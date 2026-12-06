package com.example.snapbook.ui.portofolio

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityPhotoViewBinding
import com.example.snapbook.util.Constants
import com.example.snapbook.util.Session
import com.google.firebase.firestore.FirebaseFirestore

// ===== HALAMAN BARU: LIHAT FOTO PENUH (klik foto di Galeri). Admin ada tombol Ubah =====
class PhotoViewActivity : AppCompatActivity() {

    private lateinit var b: ActivityPhotoViewBinding

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPhotoViewBinding.inflate(layoutInflater)
        setContentView(b.root)

        val id = intent.getStringExtra(Constants.EXTRA_ID) ?: run { finish(); return }
        b.btnTutup.setOnClickListener { finish() }
        b.imgFull.setOnClickListener { finish() }

        // --- 2. Tombol Ubah hanya untuk ADMIN ---
        b.btnUbah.visibility = if (Session.isAdmin(this)) View.VISIBLE else View.GONE
        b.btnUbah.setOnClickListener {
            startActivity(Intent(this, FormPortofolioActivity::class.java).putExtra(Constants.EXTRA_ID, id))
            finish()
        }

        // --- 3. Muat foto dari Firestore (data foto Base64 terlalu besar untuk dikirim lewat Intent) ---
        FirebaseFirestore.getInstance().collection(Constants.COL_PORTOFOLIO).document(id).get()
            .addOnSuccessListener { doc ->
                b.tvJudul.text = doc.getString("judul") ?: ""
                b.tvKategori.text = doc.getString("kategori") ?: ""
                Glide.with(this).load(doc.getString("fotoUrl")).placeholder(R.drawable.ic_portofolio)
                    .fitCenter().into(b.imgFull)
            }
    }
}
