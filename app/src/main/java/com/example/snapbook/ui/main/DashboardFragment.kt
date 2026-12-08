package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.snapbook.R
import com.example.snapbook.databinding.FragmentDashboardBinding
import com.example.snapbook.ui.paket.FormPaketActivity
import com.example.snapbook.ui.portofolio.FormPortofolioActivity
import com.example.snapbook.ui.promo.FormPromoActivity
import com.example.snapbook.util.Constants
import com.example.snapbook.util.PromoHelper
import com.example.snapbook.model.Promo
import com.example.snapbook.util.StudioHelper
import com.example.snapbook.util.Utils
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.DocumentSnapshot
import java.util.Date
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

// ===== HALAMAN 11: DASHBOARD ADMIN (ringkasan + pendapatan + rating + aksi cepat) =====
class DashboardFragment : Fragment() {

    private var _b: FragmentDashboardBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private val listeners = mutableListOf<ListenerRegistration>()
    private var bookingDocs: List<DocumentSnapshot> = emptyList()
    private var resetAt: Date? = null

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentDashboardBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Tombol aksi cepat ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.btnTambahPaket.setOnClickListener { startActivity(Intent(requireContext(), FormPaketActivity::class.java)) }
        b.btnTambahPromo.setOnClickListener { startActivity(Intent(requireContext(), FormPromoActivity::class.java)) }
        b.btnTambahFoto.setOnClickListener { startActivity(Intent(requireContext(), FormPortofolioActivity::class.java)) }
        b.btnAturWa.setOnClickListener { dialogWa() }
        b.btnReset.setOnClickListener { dialogReset() }
    }

    // --- 3. Data realtime: booking, paket, promo, ulasan ---
    override fun onStart() {
        super.onStart()
        val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
        b.tvSapaan.text = getString(R.string.halo_admin, email)

        listeners += db.collection(Constants.COL_BOOKING).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val docs = snap?.documents ?: emptyList()
            val status = docs.mapNotNull { it.getString("status") }
            b.tvMenunggu.text = status.count { it == Constants.STATUS_MENUNGGU }.toString()
            b.tvDiterima.text = status.count { it == Constants.STATUS_DITERIMA }.toString()
            b.tvSelesai.text = status.count { it == Constants.STATUS_SELESAI }.toString()
            bookingDocs = docs
            hitungPendapatan()
        }
        listeners += db.collection(Constants.COL_SETTINGS).document(Constants.DOC_STUDIO)
            .addSnapshotListener { doc, _ ->
                resetAt = doc?.getDate("resetPendapatanAt")
                hitungPendapatan()
            }
        listeners += db.collection(Constants.COL_PAKET).addSnapshotListener { snap, _ ->
            if (_b != null) b.tvTotalPaket.text = (snap?.size() ?: 0).toString()
        }
        listeners += db.collection(Constants.COL_PROMO).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val aktif = snap?.documents?.mapNotNull { it.toObject(Promo::class.java) }?.count { PromoHelper.isBerlaku(it) } ?: 0
            b.tvPromoAktif.text = aktif.toString()
        }
        listeners += db.collection(Constants.COL_ULASAN).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val r = snap?.documents?.mapNotNull { it.getLong("rating") } ?: emptyList()
            b.tvRating.text = if (r.isEmpty()) "-" else String.format(Locale.US, "%.1f ★ (%d)", r.average(), r.size)
        }
    }

    // --- 4. Hitung pendapatan (hanya booking Diterima/Selesai SETELAH waktu reset) ---
    private fun hitungPendapatan() {
        if (_b == null) return
        val batas = resetAt?.time ?: 0L
        val total = bookingDocs.filter {
            val st = it.getString("status")
            (st == Constants.STATUS_DITERIMA || st == Constants.STATUS_SELESAI) &&
                (it.getDate("createdAt")?.time ?: 0L) > batas
        }.sumOf { it.getLong("totalHarga") ?: 0L }
        b.tvPendapatan.text = Utils.rupiah(total)
    }

    // --- 5. Dialog: isi nomor WhatsApp admin ---
    private fun dialogWa() {
        val input = EditText(requireContext()).apply {
            hint = getString(R.string.contoh_nomor_hp)
            inputType = InputType.TYPE_CLASS_PHONE
        }
        StudioHelper.ambilWa { input.setText(it) }
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.nomor_whatsapp_admin))
            .setMessage(getString(R.string.nomor_ini_dipakai_agar_pelanggan))
            .setView(input)
            .setPositiveButton(getString(R.string.simpan)) { _, _ ->
                val n = input.text.toString().trim()
                if (n.filter { it.isDigit() }.length < 9) { context?.toast(getString(R.string.nomor_tidak_valid)); return@setPositiveButton }
                StudioHelper.simpanWa(n) { ok -> context?.let { c -> c.toast(c.getString(if (ok) R.string.nomor_whatsapp_tersimpan else R.string.gagal_menyimpan)) } }
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    // --- 6. Dialog: pilih jenis reset (khusus ADMIN, untuk data uji coba) ---
    private fun dialogReset() {
        val pilihan = arrayOf(
            getString(R.string.opsi_reset_pendapatan),
            getString(R.string.opsi_hapus_booking_ulasan),
            getString(R.string.opsi_hapus_ulasan)
        )
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.reset_data_uji_coba))
            .setItems(pilihan) { _, which -> konfirmasiReset(which) }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    private fun konfirmasiReset(jenis: Int) {
        val aman = jenis == 0
        val input = EditText(requireContext()).apply { hint = getString(R.string.ketik_hapus) }
        val b2 = AlertDialog.Builder(requireContext())
            .setTitle(if (aman) getString(R.string.reset_pendapatan) else getString(R.string.hapus_data_permanen))
            .setMessage(if (aman) getString(R.string.pendapatan_kembali_rp_0_booking) else getString(R.string.data_yang_dihapus_tidak_bisa))
            .setNegativeButton(getString(R.string.batal), null)
        if (!aman) b2.setView(input)
        b2.setPositiveButton(getString(R.string.lanjut)) { _, _ ->
            if (!aman && input.text.toString().trim() != "HAPUS") {
                context?.toast(getString(R.string.dibatalkan_kata_hapus_tidak_sesuai))
                return@setPositiveButton
            }
            when (jenis) {
                0 -> StudioHelper.resetPendapatan { ok -> context?.let { c -> c.toast(c.getString(if (ok) R.string.pendapatan_direset else R.string.gagal_2)) } }
                1 -> hapusKoleksi(Constants.COL_BOOKING) { hapusKoleksi(Constants.COL_JADWAL) { hapusKoleksi(Constants.COL_ULASAN) { StudioHelper.resetPendapatan { } } } }
                2 -> hapusKoleksi(Constants.COL_ULASAN) { }
            }
        }.show()
    }

    // --- 7. Hapus seluruh isi satu koleksi (batch 400 dokumen) ---
    private fun hapusKoleksi(nama: String, selesai: () -> Unit) {
        db.collection(nama).get().addOnSuccessListener { snap ->
            snap.documents.chunked(400).forEach { grup ->
                val batch = db.batch()
                grup.forEach { batch.delete(it.reference) }
                batch.commit()
            }
            context?.let { c -> c.toast(c.getString(R.string.data_dihapus_dokumen, nama, snap.size())) }
            selesai()
        }.addOnFailureListener { context?.toastError(it) }
    }

    override fun onStop() {
        listeners.forEach { it.remove() }
        listeners.clear()
        super.onStop()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
