package com.example.snapbook.model

// ===== MODEL: PAKET FOTOGRAFI (koleksi "paket") =====
data class Paket(
    var id: String = "",
    var nama: String = "",
    var deskripsi: String = "",
    var harga: Long = 0,
    var hargaAsli: Long = 0,        // harga coret (opsional, untuk kesan diskon)
    var durasi: String = "",
    var fitur: String = "",         // isi paket, satu fitur per baris
    var populer: Boolean = false,   // tampil di Beranda + lencana POPULER
    var fotoUrl: String = ""
)
