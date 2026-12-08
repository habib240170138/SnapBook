package com.example.snapbook.ui.booking

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbook.R
import com.example.snapbook.adapter.BookingAdapter
import com.example.snapbook.databinding.FragmentListBinding
import com.example.snapbook.model.Booking
import com.example.snapbook.util.Constants
import com.example.snapbook.util.ListState
import com.example.snapbook.util.munculPerKataSaatTerlihat
import com.example.snapbook.util.pesanError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Calendar
import java.util.Date

// ===== HALAMAN: JADWAL TERISI (untuk User) =====
// Menampilkan tanggal + jam yang sudah dipesan orang lain (nama disamarkan, tanpa nomor HP/lokasi/harga)
// supaya pelanggan bisa memilih jadwal yang tidak bentrok.
class JadwalActivity : AppCompatActivity() {

    private lateinit var b: FragmentListBinding
    private lateinit var state: ListState
    private lateinit var adapter: BookingAdapter
    private var listener: ListenerRegistration? = null

    // --- 1. Tampilan (memakai layout daftar yang sama dengan halaman lain) ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = FragmentListBinding.inflate(layoutInflater)
        setContentView(b.root)
        state = ListState(b)
        state.loading()
        b.tvTitle.text = getString(R.string.jadwal_terisi)
        b.tvTitle.munculPerKataSaatTerlihat()
        b.tvEmpty.text = getString(R.string.jadwal_kosong)
        b.fab.visibility = android.view.View.GONE
        // true = baris info menampilkan "Pelanggan: <nama samaran>"; kartu tidak bisa diketuk
        adapter = BookingAdapter(true) { }
        b.recycler.layoutManager = LinearLayoutManager(this)
        b.recycler.adapter = adapter
    }

    // --- 2. Data realtime dari koleksi jadwal ---
    override fun onStart() {
        super.onStart()
        muat()
    }

    private fun muat() {
        listener?.remove()
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val hariIni = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time
        listener = FirebaseFirestore.getInstance().collection(Constants.COL_JADWAL)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    state.error(pesanError(err)) { muat() }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { d ->
                    val tanggal = d.getDate("tanggal") ?: return@mapNotNull null
                    val status = d.getString("status") ?: ""
                    // hanya jadwal yang masih berlaku: belum lewat, tidak ditolak, belum selesai
                    if (tanggal.before(hariIni) || status == Constants.STATUS_DITOLAK || status == Constants.STATUS_SELESAI) return@mapNotNull null
                    Booking(
                        bookingId = d.id,
                        userId = d.getString("userId") ?: "",
                        namaPelanggan = if (d.getString("userId") == uid) getString(R.string.jadwal_milikmu) else d.getString("nama") ?: "***",
                        jenisPaket = d.getString("paket") ?: "",
                        tanggalBooking = tanggal,
                        jam = d.getString("jam") ?: "",
                        status = status
                    )
                }?.sortedWith(compareBy<Booking>({ it.tanggalBooking?.time ?: 0L }, { it.jam })) ?: emptyList()
                adapter.submit(list)
                state.siap(list.isEmpty())
            }
    }

    override fun onStop() {
        listener?.remove()
        super.onStop()
    }
}
