package com.example.snapbook.model

import java.util.Date

// ===== MODEL: BOOKING (koleksi "booking") - data CRUD utama =====
data class Booking(
    var bookingId: String = "",
    var userId: String = "",
    var namaPelanggan: String = "",
    var nomorTelepon: String = "",
    var jenisPaket: String = "",
    var tanggalBooking: Date? = null,
    var jam: String = "09:00",
    var lokasi: String = "",
    var catatan: String = "",
    var status: String = "Menunggu",
    var createdAt: Date? = null,

    // --- Rincian biaya ---
    var hargaPaket: Long = 0,
    var addOns: String = "",        // nama add-on dipisah tanda "|"
    var hargaAddOn: Long = 0,
    var kodePromo: String = "",
    var diskon: Long = 0,
    var totalHarga: Long = 0
)
