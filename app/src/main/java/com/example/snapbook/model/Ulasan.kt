package com.example.snapbook.model

import java.util.Date

// ===== MODEL: ULASAN PELANGGAN (koleksi "ulasan", ID dokumen = bookingId) =====
data class Ulasan(
    var id: String = "",
    var userId: String = "",
    var nama: String = "",
    var paket: String = "",
    var rating: Long = 5,
    var komentar: String = "",
    var createdAt: Date? = null
)
