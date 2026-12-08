package com.example.snapbook.util

import com.example.snapbook.model.Booking
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

// ===== JADWAL PUBLIK =====
// Koleksi "jadwal" (ID dokumen = bookingId) berisi HANYA: userId, nama (disamarkan), paket, tanggal, jam, status.
// Tidak ada nomor HP, lokasi, catatan, atau harga. Semua user login boleh membacanya agar bisa melihat
// tanggal yang sudah terisi, sedangkan koleksi "booking" tetap privat (pemilik + admin).
object JadwalHelper {
    private val db get() = FirebaseFirestore.getInstance()
    private var sudahSinkron = false

    // --- 1. "Rahmat Hidayat" -> "R*** H***" ---
    fun inisial(nama: String): String =
        nama.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            .joinToString(" ") { it.take(1).uppercase() + "***" }
            .ifEmpty { "***" }

    // --- 2. Simpan/perbarui jadwal dari data booking (dipanggil setelah booking tersimpan) ---
    fun simpan(bookingId: String, data: Map<String, Any>) {
        val userId = data["userId"] as? String ?: return
        val tanggal = data["tanggalBooking"] as? Date ?: return
        db.collection(Constants.COL_JADWAL).document(bookingId).set(
            hashMapOf<String, Any>(
                "userId" to userId,
                "nama" to inisial(data["namaPelanggan"] as? String ?: ""),
                "paket" to (data["jenisPaket"] as? String ?: ""),
                "tanggal" to tanggal,
                "jam" to (data["jam"] as? String ?: ""),
                "status" to (data["status"] as? String ?: Constants.STATUS_MENUNGGU)
            )
        )
    }

    // --- 3. Admin mengubah status booking -> ikut ubah status jadwal ---
    fun ubahStatus(bookingId: String, status: String) {
        db.collection(Constants.COL_JADWAL).document(bookingId).update("status", status)
    }

    // --- 4. Booking dibatalkan -> hapus jadwalnya ---
    fun hapus(bookingId: String) {
        db.collection(Constants.COL_JADWAL).document(bookingId).delete()
    }

    // --- 5. ADMIN: lengkapi jadwal untuk booking lama (sekali per sesi aplikasi) ---
    fun sinkronSemua(list: List<Booking>) {
        if (sudahSinkron || list.isEmpty()) return
        sudahSinkron = true
        list.chunked(400).forEach { grup ->
            val batch = db.batch()
            grup.forEach { bk ->
                val tanggal = bk.tanggalBooking ?: return@forEach
                batch.set(
                    db.collection(Constants.COL_JADWAL).document(bk.bookingId),
                    hashMapOf<String, Any>(
                        "userId" to bk.userId,
                        "nama" to inisial(bk.namaPelanggan),
                        "paket" to bk.jenisPaket,
                        "tanggal" to tanggal,
                        "jam" to bk.jam,
                        "status" to bk.status
                    )
                )
            }
            batch.commit()
        }
    }
}
