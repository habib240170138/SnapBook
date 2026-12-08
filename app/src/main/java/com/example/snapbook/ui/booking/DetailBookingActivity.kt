package com.example.snapbook.ui.booking

import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.view.View
import android.widget.RatingBar
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityDetailBookingBinding
import com.example.snapbook.model.Booking
import com.example.snapbook.util.Constants
import com.example.snapbook.util.JadwalHelper
import com.example.snapbook.util.Session
import com.example.snapbook.util.StudioHelper
import com.example.snapbook.util.Utils
import com.google.firebase.auth.FirebaseAuth
import com.example.snapbook.util.openWhatsApp
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Date

// ===== HALAMAN 10: DETAIL BOOKING (tombol berbeda untuk ADMIN dan USER) =====
class DetailBookingActivity : AppCompatActivity() {

    private lateinit var b: ActivityDetailBookingBinding
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private var bookingId = ""
    private var booking: Booking? = null
    private var sudahUlas = false

    // --- 1. Inisialisasi + aksi tombol ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDetailBookingBinding.inflate(layoutInflater)
        setContentView(b.root)
        setupToolbar(b.toolbar, getString(R.string.detail_booking))

        bookingId = intent.getStringExtra(Constants.EXTRA_ID) ?: run { finish(); return }

        // ADMIN
        b.btnTerima.setOnClickListener { updateStatus(Constants.STATUS_DITERIMA) }
        b.btnTolak.setOnClickListener { updateStatus(Constants.STATUS_DITOLAK) }
        b.btnSelesai.setOnClickListener { updateStatus(Constants.STATUS_SELESAI) }
        // USER
        b.btnUbah.setOnClickListener {
            startActivity(Intent(this, FormBookingActivity::class.java)
                .putExtra(Constants.EXTRA_ID, bookingId))
        }
        b.btnBatal.setOnClickListener { konfirmasiBatal() }
        b.btnUlasan.setOnClickListener { dialogUlasan() }
        // UMUM
        b.btnKalender.setOnClickListener { tambahKalender() }
        b.btnWa.setOnClickListener { hubungiWa() }
    }

    // --- 2. Data realtime (otomatis ikut berubah saat status diperbarui) ---
    override fun onStart() {
        super.onStart()
        listener = db.collection(Constants.COL_BOOKING).document(bookingId)
            .addSnapshotListener { doc, _ ->
                if (doc == null || !doc.exists()) {
                    finish()
                    return@addSnapshotListener
                }
                booking = doc.toObject(Booking::class.java)?.also { it.bookingId = doc.id }
                cekUlasan()
            }
    }

    // --- 3. Cek apakah booking ini sudah diulas ---
    private fun cekUlasan() {
        db.collection(Constants.COL_ULASAN).document(bookingId).get()
            .addOnSuccessListener { sudahUlas = it.exists(); render() }
            .addOnFailureListener { render() }
    }

    // --- 4. Tampilkan data + atur tombol sesuai role dan status ---
    private fun render() {
        val bk = booking ?: return
        b.tvPaket.text = bk.jenisPaket
        b.tvStatus.text = bk.status
        b.tvStatus.setTextColor(Utils.statusColor(bk.status))
        b.tvNama.text = bk.namaPelanggan
        tampilTelepon(bk)
        b.tvTanggal.text = getString(R.string.pukul, Utils.tanggal(bk.tanggalBooking), bk.jam)
        b.tvLokasi.text = bk.lokasi
        b.tvCatatan.text = if (bk.catatan.isBlank()) "-" else bk.catatan
        b.tvAddOn.text = if (bk.addOns.isBlank()) "-" else bk.addOns.split("|").joinToString("\n") { "• $it" }

        // Rincian biaya
        val rincian = StringBuilder("Paket: ${Utils.rupiah(bk.hargaPaket)}")
        if (bk.hargaAddOn > 0) rincian.append("\nAdd-on: ${Utils.rupiah(bk.hargaAddOn)}")
        if (bk.diskon > 0) rincian.append("\nDiskon (${bk.kodePromo}): - ${Utils.rupiah(bk.diskon)}")
        b.tvRincian.text = rincian
        b.tvTotal.text = getString(R.string.total, Utils.rupiah(bk.totalHarga))

        val admin = Session.isAdmin(this)
        val menunggu = bk.status == Constants.STATUS_MENUNGGU
        b.btnTerima.visibility = vis(admin && menunggu)
        b.btnTolak.visibility = vis(admin && menunggu)
        b.btnSelesai.visibility = vis(admin && bk.status == Constants.STATUS_DITERIMA)
        b.btnUbah.visibility = vis(!admin && menunggu)
        b.btnBatal.visibility = vis(!admin && menunggu)
        b.btnKalender.visibility = vis(bk.status == Constants.STATUS_DITERIMA)
        b.btnUlasan.visibility = vis(!admin && bk.status == Constants.STATUS_SELESAI && !sudahUlas)
        b.tvUlasanInfo.visibility = vis(!admin && bk.status == Constants.STATUS_SELESAI && sudahUlas)
        b.tvUlasanInfo.text = getString(R.string.terima_kasih_ulasanmu_sudah_terkirim)
        b.btnWa.text = if (admin) getString(R.string.hubungi_pelanggan_via_whatsapp) else getString(R.string.chat_admin_segera_hadir)
    }

    // --- 4b. Nomor HP: Admin dan pemilik booking melihat nomor LENGKAP. (User lain tidak bisa membuka
    //         dokumen booking ini sama sekali - dijaga aturan Firestore - dan hanya melihat jadwal publik) ---
    private var teleponTerbuka = false
    private fun tampilTelepon(bk: Booking) {
        val pemilik = FirebaseAuth.getInstance().currentUser?.uid == bk.userId
        if (pemilik || Session.isAdmin(this) || teleponTerbuka) {
            b.tvTelepon.text = bk.nomorTelepon
            b.tvTelepon.setOnClickListener(null)
        } else {
            b.tvTelepon.text = getString(R.string.ketuk_untuk_tampilkan, Utils.samarkan(bk.nomorTelepon))
            b.tvTelepon.setOnClickListener { teleponTerbuka = true; tampilTelepon(bk) }
        }
    }

    private fun vis(show: Boolean) = if (show) View.VISIBLE else View.GONE

    // --- 5. ADMIN: ubah status ---
    private fun updateStatus(status: String) {
        db.collection(Constants.COL_BOOKING).document(bookingId).update("status", status)
            .addOnSuccessListener { JadwalHelper.ubahStatus(bookingId, status); toast(getString(R.string.status, status)) }
            .addOnFailureListener { toastError(it) }
    }

    // --- 6. USER: batalkan booking (hapus dokumen) ---
    private fun konfirmasiBatal() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.batalkan_booking))
            .setMessage(getString(R.string.booking_akan_dihapus_dan_tidak))
            .setPositiveButton(getString(R.string.batalkan)) { _, _ ->
                db.collection(Constants.COL_BOOKING).document(bookingId).delete()
                    .addOnSuccessListener { JadwalHelper.hapus(bookingId); toast(getString(R.string.booking_dibatalkan)); finish() }
                    .addOnFailureListener { toastError(it) }
            }
            .setNegativeButton(getString(R.string.kembali), null)
            .show()
    }

    // --- 7. Tambah jadwal ke kalender HP ---
    private fun tambahKalender() {
        val bk = booking ?: return
        val mulai = Utils.waktuMulai(bk.tanggalBooking, bk.jam)
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, "Pemotretan ${bk.jenisPaket} - ${Constants.STUDIO_NAMA}")
            .putExtra(CalendarContract.Events.EVENT_LOCATION, bk.lokasi)
            .putExtra(CalendarContract.Events.DESCRIPTION, bk.catatan)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, mulai)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, mulai + 2 * 60 * 60 * 1000L)
        try { startActivity(intent) } catch (e: Exception) { toast(getString(R.string.aplikasi_kalender_tidak_ditemukan)) }
    }

    // --- 8. WhatsApp: admin -> pelanggan, user -> studio ---
    private fun hubungiWa() {
        val bk = booking ?: return
        if (Session.isAdmin(this)) {
            openWhatsApp(bk.nomorTelepon, "Halo ${bk.namaPelanggan}, terkait booking ${bk.jenisPaket} tanggal ${Utils.tanggal(bk.tanggalBooking)} pukul ${bk.jam}.")
        } else {
            StudioHelper.chatAdmin(this, "Halo ${Constants.STUDIO_NAMA}, saya ${bk.namaPelanggan}. Saya ingin bertanya tentang booking ${bk.jenisPaket} tanggal ${Utils.tanggal(bk.tanggalBooking)}.")
        }
    }

    // --- 9. USER: dialog ulasan (bintang + komentar) -> ulasan/{bookingId} ---
    private fun dialogUlasan() {
        val bk = booking ?: return
        val pad = (20 * resources.displayMetrics.density).toInt()
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, 0) }
        val rating = RatingBar(this).apply { numStars = 5; stepSize = 1f; rating = 5f }
        val komentar = EditText(this).apply { hint = getString(R.string.ceritakan_pengalamanmu) }
        box.addView(rating)
        box.addView(komentar)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.beri_ulasan))
            .setView(box)
            .setPositiveButton(getString(R.string.kirim)) { _, _ ->
                val data = hashMapOf<String, Any>(
                    "userId" to bk.userId,
                    "nama" to bk.namaPelanggan,
                    "paket" to bk.jenisPaket,
                    "rating" to rating.rating.toLong().coerceIn(1, 5),
                    "komentar" to komentar.text.toString().trim(),
                    "createdAt" to Date()
                )
                db.collection(Constants.COL_ULASAN).document(bookingId).set(data)
                    .addOnSuccessListener { toast(getString(R.string.ulasan_terkirim)); sudahUlas = true; render() }
                    .addOnFailureListener { toastError(it) }
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    override fun onStop() {
        listener?.remove()
        super.onStop()
    }
}
