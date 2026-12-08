package com.example.snapbook.util

// ===== 1. DATA TAMBAHAN (ADD-ON) YANG BISA DIPILIH SAAT BOOKING =====
// Ubah nama/harga di sini untuk menyesuaikan layanan studio.
data class AddOn(val nama: String, val harga: Long)

// ===== 2. KONSTANTA UMUM =====
object Constants {
    // --- Identitas studio (ubah sesuai studio) ---
    const val STUDIO_NAMA = "SnapBook Studio"
    const val STUDIO_WA = ""   // (tidak dipakai lagi) nomor WA kini diisi Admin lewat Dashboard

    // --- Chat User -> Admin. false = dinonaktifkan sementara. Ubah ke true jika ingin diaktifkan ---
    const val CHAT_USER_AKTIF = false

    // --- Nama koleksi Firestore ---
    const val COL_USERS = "users"
    const val COL_PAKET = "paket"
    const val COL_PORTOFOLIO = "portofolio"
    const val COL_BOOKING = "booking"
    const val COL_PROMO = "promo"
    const val COL_ULASAN = "ulasan"
    const val COL_JADWAL = "jadwal"       // jadwal terisi (publik, TANPA data pribadi) agar user tidak bentrok
    const val COL_SETTINGS = "settings"   // pengaturan studio (nomor WA admin, reset pendapatan)
    const val DOC_STUDIO = "studio"

    // --- Peran pengguna ---
    const val ROLE_ADMIN = "admin"
    const val ROLE_USER = "user"

    // --- Status booking ---
    const val STATUS_MENUNGGU = "Menunggu"
    const val STATUS_DITERIMA = "Diterima"
    const val STATUS_DITOLAK = "Ditolak"
    const val STATUS_SELESAI = "Selesai"
    val DAFTAR_STATUS = listOf(STATUS_MENUNGGU, STATUS_DITERIMA, STATUS_DITOLAK, STATUS_SELESAI)

    // --- Tipe promo ---
    const val TIPE_PERSEN = "Persen"
    const val TIPE_NOMINAL = "Nominal"
    val DAFTAR_TIPE_PROMO = listOf(TIPE_PERSEN, TIPE_NOMINAL)

    // --- Kunci Intent ---
    const val EXTRA_ID = "extra_id"
    const val EXTRA_PAKET_NAMA = "extra_paket_nama"
    const val EXTRA_PROMO_KODE = "extra_promo_kode"

    // --- Pilihan kategori portofolio ---
    val KATEGORI = listOf("Wisuda", "Prewedding", "Keluarga", "Acara", "Lainnya")

    // --- Daftar add-on ---
    val ADD_ONS = listOf(
        AddOn("Tambah 1 jam sesi", 150000),
        AddOn("Cetak foto 10R (5 lembar)", 75000),
        AddOn("Album foto eksklusif", 250000),
        AddOn("Make-up artist", 300000)
    )
}
