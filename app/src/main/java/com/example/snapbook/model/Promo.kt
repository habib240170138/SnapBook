package com.example.snapbook.model

import java.util.Date

// ===== MODEL: PROMO (koleksi "promo", ID dokumen = KODE PROMO) =====
data class Promo(
    var kode: String = "",
    var judul: String = "",
    var deskripsi: String = "",
    var tipe: String = "Persen",     // "Persen" atau "Nominal"
    var nilai: Long = 0,             // 20 = 20%  /  50000 = Rp 50.000
    var minTransaksi: Long = 0,      // minimal total sebelum diskon
    var berlakuSampai: Date? = null, // null = tanpa batas waktu
    var aktif: Boolean = true
)
