package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbook.adapter.BookingAdapter
import com.example.snapbook.R
import com.example.snapbook.databinding.FragmentListBinding
import com.example.snapbook.model.Booking
import com.example.snapbook.ui.booking.DetailBookingActivity
import com.example.snapbook.ui.booking.JadwalActivity
import com.example.snapbook.util.JadwalHelper
import com.example.snapbook.util.ChipHelper
import com.example.snapbook.util.Constants
import com.example.snapbook.util.ListState
import com.example.snapbook.util.Session
import com.example.snapbook.util.pesanError
import com.example.snapbook.util.munculPerKataSaatTerlihat
import com.example.snapbook.util.toast
import com.example.snapbook.util.visibleIf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

// ===== HALAMAN 9 (User: Riwayat) & 14 (Admin: Kelola Booking) - filter status + cari =====
class BookingFragment : Fragment() {

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private lateinit var state: ListState
    private lateinit var adapter: BookingAdapter
    private var semua = listOf<Booking>()
    private var status = "Semua"

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Setup list + filter status. tanpa FAB (booking lewat Detail Paket) ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val admin = Session.isAdmin(requireContext())
        state = ListState(b)
        state.loading()
        b.tvTitle.text = if (admin) getString(R.string.kelola_booking) else getString(R.string.riwayat_booking)
        b.tvTitle.munculPerKataSaatTerlihat()   // judul muncul per kata
        b.tvEmpty.text = getString(if (admin) R.string.belum_ada_booking else R.string.belum_ada_booking_user)

        adapter = BookingAdapter(admin) {
            startActivity(Intent(requireContext(), DetailBookingActivity::class.java)
                .putExtra(Constants.EXTRA_ID, it.bookingId))
        }
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        b.searchLayout.hint = if (admin) getString(R.string.cari_nama_pelanggan_paket) else getString(R.string.cari_paket)
        b.searchLayout.visibleIf(true)
        b.etSearch.doAfterTextChanged { terapkan() }

        b.chipScroll.visibleIf(true)
        ChipHelper.setup(b.chipGroup, listOf("Semua") + Constants.DAFTAR_STATUS) { status = it; terapkan() }

        // Admin: tanpa tombol. User: tombol kalender = lihat JADWAL TERISI orang lain (agar tidak bentrok).
        // Booking dibuat lewat Paket > Detail Paket > Booking Sekarang
        b.fab.visibleIf(!admin)
        b.fab.setImageResource(R.drawable.ic_calendar)
        b.fab.contentDescription = getString(R.string.jadwal_terisi)
        b.fab.setOnClickListener { startActivity(Intent(requireContext(), JadwalActivity::class.java)) }
    }

    // --- 3. Data realtime. ADMIN: semua booking. USER: hanya miliknya ---
    override fun onStart() {
        super.onStart()
        val admin = Session.isAdmin(requireContext())
        val col = db.collection(Constants.COL_BOOKING)
        val query: Query = if (admin) {
            col.orderBy("createdAt", Query.Direction.DESCENDING)
        } else {
            col.whereEqualTo("userId", FirebaseAuth.getInstance().currentUser?.uid ?: "")
        }
        listener = query.addSnapshotListener { snap, err ->
            if (_b == null) return@addSnapshotListener
            if (err != null) {
                state.error(requireContext().pesanError(err)) { listener?.remove(); onStart() }
                return@addSnapshotListener
            }
            semua = snap?.documents?.mapNotNull { d ->
                d.toObject(Booking::class.java)?.also { it.bookingId = d.id }
            }?.sortedByDescending { it.createdAt?.time ?: 0L } ?: emptyList()
            if (admin) JadwalHelper.sinkronSemua(semua)   // sekali per sesi: melengkapi jadwal booking lama
            terapkan()
        }
    }

    // --- 4. Terapkan pencarian + filter status ---
    private fun terapkan() {
        if (_b == null) return
        val q = b.etSearch.text.toString().trim().lowercase()
        val list = semua.filter {
            (status == "Semua" || it.status == status) &&
                (q.isEmpty() || it.jenisPaket.lowercase().contains(q) || it.namaPelanggan.lowercase().contains(q))
        }
        adapter.submit(list)
        state.siap(list.isEmpty())
    }

    override fun onStop() {
        listener?.remove()
        super.onStop()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
