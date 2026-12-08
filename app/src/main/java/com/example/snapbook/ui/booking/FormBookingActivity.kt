package com.example.snapbook.ui.booking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityFormBookingBinding
import com.example.snapbook.model.Promo
import com.example.snapbook.util.AddOn
import com.example.snapbook.util.Constants
import com.example.snapbook.util.JadwalHelper
import com.example.snapbook.util.PromoHelper
import com.example.snapbook.util.Utils
import com.example.snapbook.util.setupToolbar
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

// ===== HALAMAN 8: FORM BOOKING (USER) - paket, add-on, jam, promo, total otomatis =====
class FormBookingActivity : AppCompatActivity() {

    private lateinit var b: ActivityFormBookingBinding
    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private var bookingId: String? = null
    private var tanggalDipilih: Date? = null
    private var jam = ""

    private val hargaPaket = mutableMapOf<String, Long>()   // nama paket -> harga
    private val addOnChips = mutableListOf<Pair<AddOn, Chip>>()
    private var promo: Promo? = null

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFormBookingBinding.inflate(layoutInflater)
        setContentView(b.root)

        bookingId = intent.getStringExtra(Constants.EXTRA_ID)
        setupToolbar(b.toolbar, if (bookingId == null) getString(R.string.form_booking) else getString(R.string.ubah_booking))

        buatChipAddOn()
        loadDaftarPaket()
        b.actPaket.setOnItemClickListener { _, _, _, _ -> hitung() }

        if (bookingId == null) {
            isiNamaDariProfil()
            intent.getStringExtra(Constants.EXTRA_PAKET_NAMA)?.let { b.actPaket.setText(it, false) }
        } else {
            loadBooking(bookingId!!)
        }

        b.etTanggal.setOnClickListener { showDatePicker() }
        b.etJam.setOnClickListener { showTimePicker() }
        b.btnPakaiPromo.setOnClickListener { pakaiPromo() }
        b.btnSimpan.setOnClickListener { simpan() }
    }

    // --- 2. Chip add-on (bisa pilih lebih dari satu) ---
    private fun buatChipAddOn() {
        Constants.ADD_ONS.forEach { a ->
            val chip = LayoutInflater.from(this).inflate(R.layout.item_chip, b.chipAddOn, false) as Chip
            chip.text = "${a.nama}  +${Utils.rupiah(a.harga)}"
            chip.isCheckable = true
            chip.setOnCheckedChangeListener { _, _ -> hitung() }
            b.chipAddOn.addView(chip)
            addOnChips += a to chip
        }
    }

    // --- 3. Dropdown paket dari Firestore (+ harga untuk hitung total) ---
    private fun loadDaftarPaket() {
        db.collection(Constants.COL_PAKET).get().addOnSuccessListener { snap ->
            snap.documents.forEach { d ->
                val n = d.getString("nama") ?: return@forEach
                hargaPaket[n] = d.getLong("harga") ?: 0L
            }
            b.actPaket.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, hargaPaket.keys.toList()))
            hitung()
        }
    }

    // --- 4. Prefill nama pelanggan ---
    private fun isiNamaDariProfil() {
        db.collection(Constants.COL_USERS).document(uid).get().addOnSuccessListener {
            if (b.etNama.text.isNullOrEmpty()) b.etNama.setText(it.getString("nama"))
        }
    }

    // --- 5. Isi form saat mode ubah ---
    private fun loadBooking(id: String) {
        db.collection(Constants.COL_BOOKING).document(id).get().addOnSuccessListener { doc ->
            b.etNama.setText(doc.getString("namaPelanggan"))
            b.etTelepon.setText(doc.getString("nomorTelepon"))
            b.actPaket.setText(doc.getString("jenisPaket"), false)
            tanggalDipilih = doc.getDate("tanggalBooking")
            b.etTanggal.setText(Utils.tanggal(tanggalDipilih))
            jam = doc.getString("jam") ?: ""
            b.etJam.setText(jam)
            b.etLokasi.setText(doc.getString("lokasi"))
            b.etCatatan.setText(doc.getString("catatan"))
            val dipilih = (doc.getString("addOns") ?: "").split("|").filter { it.isNotBlank() }
            addOnChips.forEach { (a, c) -> c.isChecked = a.nama in dipilih }
            val kode = doc.getString("kodePromo") ?: ""
            if (kode.isNotEmpty()) { b.etPromo.setText(kode); pakaiPromo(silent = true) }
            hitung()
        }
    }

    // --- 6. Pemilih tanggal (hanya hari ini dan seterusnya) ---
    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.pilih_tanggal_pemotretan))
            .setCalendarConstraints(
                CalendarConstraints.Builder().setValidator(DateValidatorPointForward.now()).build()
            )
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            tanggalDipilih = Date(millis)
            b.etTanggal.setText(Utils.tanggal(tanggalDipilih))
        }
        picker.show(supportFragmentManager, "date")
    }

    // --- 7. Pemilih jam ---
    private fun showTimePicker() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(9).setMinute(0)
            .setTitleText(getString(R.string.pilih_jam_mulai))
            .build()
        picker.addOnPositiveButtonClickListener {
            jam = String.format("%02d:%02d", picker.hour, picker.minute)
            b.etJam.setText(jam)
        }
        picker.show(supportFragmentManager, "time")
    }

    // --- 8. Terapkan kode promo dari Firestore ---
    private fun pakaiPromo(silent: Boolean = false) {
        val kode = b.etPromo.text.toString().trim().uppercase()
        if (kode.isEmpty()) {
            promo = null
            hitung()
            return
        }
        db.collection(Constants.COL_PROMO).document(kode).get().addOnSuccessListener { doc ->
            val p = doc.toObject(Promo::class.java)?.also { it.kode = doc.id }
            when {
                p == null -> { promo = null; if (!silent) toast(getString(R.string.kode_promo_tidak_ditemukan)) }
                !PromoHelper.isBerlaku(p) -> { promo = null; if (!silent) toast(getString(R.string.promo_sudah_tidak_berlaku)) }
                else -> { promo = p; if (!silent) toast(getString(R.string.promo_dipakai, p.kode)) }
            }
            hitung()
        }.addOnFailureListener { toastError(it) }
    }

    // --- 9. Hitung ringkasan biaya (paket + add-on - diskon) ---
    private data class Biaya(val paket: Long, val addOn: Long, val diskon: Long, val total: Long)

    private fun biaya(): Biaya {
        val paket = hargaPaket[b.actPaket.text.toString().trim()] ?: 0L
        val addOn = addOnChips.filter { it.second.isChecked }.sumOf { it.first.harga }
        val sub = paket + addOn
        val diskon = promo?.let { PromoHelper.potongan(it, sub) } ?: 0L
        return Biaya(paket, addOn, diskon, sub - diskon)
    }

    private fun hitung() {
        val c = biaya()
        b.tvHargaPaket.text = Utils.rupiah(c.paket)
        b.tvHargaAddOn.text = Utils.rupiah(c.addOn)
        b.tvDiskon.text = if (c.diskon > 0) "- ${Utils.rupiah(c.diskon)}" else "-"
        b.tvTotal.text = Utils.rupiah(c.total)
        val p = promo
        b.tvPromoInfo.text = when {
            p == null -> ""
            c.diskon > 0 -> "✓ ${p.kode}: ${p.judul}"
            else -> "Promo ${p.kode} butuh minimal transaksi ${Utils.rupiah(p.minTransaksi)}"
        }
    }

    // --- 10. Validasi + simpan (Create / Update) ---
    private fun simpan() {
        val nama = b.etNama.text.toString().trim()
        val telp = b.etTelepon.text.toString().trim()
        val paket = b.actPaket.text.toString().trim()
        val lokasi = b.etLokasi.text.toString().trim()
        val catatan = b.etCatatan.text.toString().trim()
        val tanggal = tanggalDipilih

        if (nama.isEmpty() || telp.isEmpty() || paket.isEmpty() || lokasi.isEmpty() || tanggal == null || jam.isEmpty()) {
            toast(getString(R.string.nama_telepon_paket_tanggal_jam))
            return
        }
        if (telp.filter { it.isDigit() }.length < 9) {
            toast(getString(R.string.nomor_telepon_tidak_valid))
            return
        }
        val c = biaya()
        setLoading(true)
        val data = hashMapOf<String, Any>(
            "userId" to uid,
            "namaPelanggan" to nama,
            "nomorTelepon" to telp,
            "jenisPaket" to paket,
            "tanggalBooking" to tanggal,
            "jam" to jam,
            "lokasi" to lokasi,
            "catatan" to catatan,
            "status" to Constants.STATUS_MENUNGGU,
            "hargaPaket" to c.paket,
            "addOns" to addOnChips.filter { it.second.isChecked }.joinToString("|") { it.first.nama },
            "hargaAddOn" to c.addOn,
            "kodePromo" to (if (c.diskon > 0) promo?.kode ?: "" else ""),
            "diskon" to c.diskon,
            "totalHarga" to c.total
        )
        val id = bookingId
        if (id == null) {
            data["createdAt"] = Date()
            db.collection(Constants.COL_BOOKING).add(data)
                .addOnSuccessListener { ref ->
                    JadwalHelper.simpan(ref.id, data)   // jadwal publik (tanpa nomor HP/lokasi)
                    toast(getString(R.string.booking_tersimpan)); finish()
                }
                .addOnFailureListener { setLoading(false); toastError(it) }
        } else {
            db.collection(Constants.COL_BOOKING).document(id).update(data)
                .addOnSuccessListener {
                    JadwalHelper.simpan(id, data)
                    toast(getString(R.string.booking_tersimpan)); finish()
                }
                .addOnFailureListener { setLoading(false); toastError(it) }
        }
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnSimpan.isEnabled = !loading
    }
}
