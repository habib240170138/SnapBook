# DAFTAR ISI KODE SNAPBOOK

File ini dibuat otomatis: setiap file + **sub judul** di dalamnya + nomor baris.
Cari fitur yang ingin diubah, lalu buka file dan lompat ke baris tersebut (Android Studio: Ctrl+G).

## Kotlin: Halaman (ui)

### `java/com/example/snapbook/ui/auth/LoginActivity.kt`
- baris 13: HALAMAN 2: LOGIN (Admin & User memakai halaman yang sama)
- baris 19: 1. Inisialisasi
- baris 30: 2. Validasi + login Firebase Auth
- baris 41: 3. Ambil role (admin/user) lalu buka halaman utama

### `java/com/example/snapbook/ui/auth/RegisterActivity.kt`
- baris 14: HALAMAN 3: REGISTER (selalu membuat akun dengan role USER)
- baris 21: 1. Inisialisasi
- baris 32: 2. Validasi input
- baris 47: 3. Buat akun Auth, simpan profil (role = user) di Firestore

### `java/com/example/snapbook/ui/auth/SplashActivity.kt`
- baris 15: HALAMAN 1: SPLASH SCREEN (animasi fade-in bernuansa emas)
- baris 18: 1. Tampilan + animasi, lalu pindah halaman setelah 2 detik
- baris 39: 2. Belum login -> Login. Sudah login -> cek role -> Main

### `java/com/example/snapbook/ui/booking/DetailBookingActivity.kt`
- baris 26: HALAMAN 10: DETAIL BOOKING (tombol berbeda untuk ADMIN dan USER)
- baris 36: 1. Inisialisasi + aksi tombol
- baris 61: 2. Data realtime (otomatis ikut berubah saat status diperbarui)
- baris 75: 3. Cek apakah booking ini sudah diulas
- baris 82: 4. Tampilkan data + atur tombol sesuai role dan status
- baris 116: 4b. Nomor HP disamarkan jika bukan pemilik booking (Admin bisa ketuk untuk menampilkan)
- baris 131: 5. ADMIN: ubah status
- baris 138: 6. USER: batalkan booking (hapus dokumen)
- baris 152: 7. Tambah jadwal ke kalender HP
- baris 166: 8. WhatsApp: admin -> pelanggan, user -> studio
- baris 176: 9. USER: dialog ulasan (bintang + komentar) -> ulasan/{bookingId}

### `java/com/example/snapbook/ui/booking/FormBookingActivity.kt`
- baris 27: HALAMAN 8: FORM BOOKING (USER) - paket, add-on, jam, promo, total otomatis
- baris 41: 1. Inisialisasi
- baris 67: 2. Chip add-on (bisa pilih lebih dari satu)
- baris 79: 3. Dropdown paket dari Firestore (+ harga untuk hitung total)
- baris 91: 4. Prefill nama pelanggan
- baris 98: 5. Isi form saat mode ubah
- baris 118: 6. Pemilih tanggal (hanya hari ini dan seterusnya)
- baris 133: 7. Pemilih jam
- baris 147: 8. Terapkan kode promo dari Firestore
- baris 166: 9. Hitung ringkasan biaya (paket + add-on - diskon)
- baris 191: 10. Validasi + simpan (Create / Update)

### `java/com/example/snapbook/ui/main/BerandaFragment.kt`
- baris 29: HALAMAN BARU: BERANDA USER (sapaan, aksi cepat, promo, paket populer, ulasan)
- baris 40: 1. Tampilan
- baris 46: 2. Setup semua bagian + aksi cepat
- baris 78: 3. Chat admin (dinonaktifkan sementara, lihat Constants.CHAT_USER_AKTIF)
- baris 83: 4. Data realtime: promo, paket populer, ulasan

### `java/com/example/snapbook/ui/main/BookingFragment.kt`
- baris 25: HALAMAN 9 (User: Riwayat) & 14 (Admin: Kelola Booking) - filter status + cari
- baris 36: 1. Tampilan
- baris 42: 2. Setup list + filter status. tanpa FAB (booking lewat Detail Paket)
- baris 66: 3. Data realtime. ADMIN: semua booking. USER: hanya miliknya
- baris 89: 4. Terapkan pencarian + filter status

### `java/com/example/snapbook/ui/main/DashboardFragment.kt`
- baris 29: HALAMAN 11: DASHBOARD ADMIN (ringkasan + pendapatan + rating + aksi cepat)
- baris 39: 1. Tampilan
- baris 45: 2. Tombol aksi cepat
- baris 54: 3. Data realtime: booking, paket, promo, ulasan
- baris 90: 4. Hitung pendapatan (hanya booking Diterima/Selesai SETELAH waktu reset)
- baris 102: 5. Dialog: isi nomor WhatsApp admin
- baris 122: 6. Dialog: pilih jenis reset (khusus ADMIN, untuk data uji coba)
- baris 157: 7. Hapus seluruh isi satu koleksi (batch 400 dokumen)

### `java/com/example/snapbook/ui/main/MainActivity.kt`
- baris 26: HALAMAN 4: HOME (menu bawah berbeda untuk ADMIN dan USER)
- baris 34: 1. Inisialisasi, pilih menu sesuai role
- baris 69: 1b. Pindah tab dari fragment lain (dipakai Beranda)
- baris 74: 2. Izin notifikasi (Android 13+)
- baris 84: 3. Notifikasi saat admin mengubah status booking milik user
- baris 108: 4. Menu toolbar: Keluar

### `java/com/example/snapbook/ui/main/PaketFragment.kt`
- baris 25: HALAMAN 5 (User) & 12 (Admin): PAKET FOTOGRAFI (cari + filter)
- baris 36: 1. Tampilan
- baris 42: 2. Setup list, pencarian, chip filter. ADMIN: FAB tambah + edit/hapus
- baris 74: 3. Data realtime dari Firestore
- baris 90: 4. Terapkan pencarian + filter
- baris 104: 5. Hapus paket (ADMIN)

### `java/com/example/snapbook/ui/main/PortofolioFragment.kt`
- baris 25: HALAMAN 7 (User) & 13 (Admin): PORTOFOLIO / GALERI (filter kategori + cari)
- baris 36: 1. Tampilan
- baris 42: 2. Setup grid + chip kategori. klik = lihat foto penuh. ADMIN: FAB tambah + tombol hapus (ubah lewat layar foto)
- baris 72: 3. Data realtime
- baris 88: 4. Terapkan pencarian + filter kategori
- baris 100: 5. Hapus foto (ADMIN)

### `java/com/example/snapbook/ui/main/PromoFragment.kt`
- baris 24: HALAMAN BARU: PROMO (User: lihat + salin kode. Admin: kelola)
- baris 33: 1. Tampilan
- baris 39: 2. Setup list. USER: ketuk = salin kode. ADMIN: FAB + edit/hapus
- baris 66: 3. Data realtime. USER hanya melihat promo yang masih berlaku
- baris 85: 4. Hapus promo (ADMIN)

### `java/com/example/snapbook/ui/paket/DetailPaketActivity.kt`
- baris 19: HALAMAN 6: DETAIL PAKET (fitur, harga coret; tombol Booking hanya untuk USER)
- baris 24: 1. Inisialisasi
- baris 36: 2. Ambil data paket
- baris 65: 3. Tombol booking -> form booking dengan paket terpilih

### `java/com/example/snapbook/ui/paket/FormPaketActivity.kt`
- baris 15: HALAMAN 12: FORM TAMBAH/UBAH PAKET (ADMIN)
- baris 24: 1. Inisialisasi (mode tambah / ubah)
- baris 38: 2. Foto terpilih dari kamera/galeri
- baris 44: 3. Isi form saat mode ubah
- baris 60: 4. Validasi, upload foto (bila ada), simpan
- baris 81: 5. Simpan ke Firestore

### `java/com/example/snapbook/ui/portofolio/FormPortofolioActivity.kt`
- baris 16: HALAMAN 13: FORM PORTOFOLIO (ADMIN) - 1 foto atau BANYAK foto sekaligus
- baris 26: 1. Inisialisasi
- baris 46: 2. Satu foto terpilih dari kamera/galeri
- baris 54: 3. Banyak foto terpilih dari galeri
- baris 62: 4. Isi form saat mode ubah
- baris 72: 5. Validasi lalu simpan (1 foto / banyak foto)
- baris 103: 6. Simpan 1 foto
- baris 113: 7. Upload BANYAK foto satu per satu (judul diberi nomor otomatis)

### `java/com/example/snapbook/ui/portofolio/PhotoViewActivity.kt`
- baris 14: HALAMAN BARU: LIHAT FOTO PENUH (klik foto di Galeri). Admin ada tombol Ubah
- baris 19: 1. Inisialisasi
- baris 29: 2. Tombol Ubah hanya untuk ADMIN
- baris 36: 3. Muat foto dari Firestore (data foto Base64 terlalu besar untuk dikirim lewat Intent)

### `java/com/example/snapbook/ui/promo/FormPromoActivity.kt`
- baris 16: HALAMAN BARU: FORM TAMBAH/UBAH PROMO (ADMIN). ID dokumen = KODE promo
- baris 24: 1. Inisialisasi
- baris 41: 2. Isi form saat mode ubah (kode tidak boleh diganti)
- baris 57: 3. Pemilih tanggal kedaluwarsa
- baris 67: 4. Validasi + simpan

## Kotlin: Adapter (daftar)

### `java/com/example/snapbook/adapter/BookingAdapter.kt`
- baris 10: ADAPTER: DAFTAR BOOKING (Admin: nama pelanggan, User: lokasi)

### `java/com/example/snapbook/adapter/PaketAdapter.kt`
- baris 13: ADAPTER: DAFTAR PAKET (lencana populer, harga coret, fitur; Edit/Hapus hanya ADMIN)
- baris 23: 1. Ganti isi daftar
- baris 37: 2. Isi tiap baris

### `java/com/example/snapbook/adapter/PortofolioAdapter.kt`
- baris 12: ADAPTER: GALERI PORTOFOLIO (klik = lihat foto penuh; tombol Hapus hanya ADMIN)

### `java/com/example/snapbook/adapter/PromoAdapter.kt`
- baris 11: ADAPTER: DAFTAR PROMO (ketuk = salin kode; Edit/Hapus hanya ADMIN)

### `java/com/example/snapbook/adapter/PromoBannerAdapter.kt`
- baris 10: ADAPTER: BANNER PROMO HORIZONTAL DI BERANDA (ketuk = salin kode)

### `java/com/example/snapbook/adapter/UlasanAdapter.kt`
- baris 10: ADAPTER: ULASAN PELANGGAN

## Kotlin: Model data

### `java/com/example/snapbook/model/Booking.kt`
- baris 5: MODEL: BOOKING (koleksi "booking") - data CRUD utama
- baris 19: Rincian biaya

### `java/com/example/snapbook/model/Paket.kt`
- baris 3: MODEL: PAKET FOTOGRAFI (koleksi "paket")

### `java/com/example/snapbook/model/Portofolio.kt`
- baris 3: MODEL: PORTOFOLIO (koleksi "portofolio")

### `java/com/example/snapbook/model/Promo.kt`
- baris 5: MODEL: PROMO (koleksi "promo", ID dokumen = KODE PROMO)

### `java/com/example/snapbook/model/Ulasan.kt`
- baris 5: MODEL: ULASAN PELANGGAN (koleksi "ulasan", ID dokumen = bookingId)

## Kotlin: Utilitas & konstanta

### `java/com/example/snapbook/util/AuthHelper.kt`
- baris 8: AUTH HELPER: ambil role dari Firestore lalu buka halaman utama

### `java/com/example/snapbook/util/ChipHelper.kt`
- baris 9: CHIP HELPER: membuat chip filter (Semua / kategori / status)
- baris 12: Chip pilihan tunggal. Chip pertama aktif secara default

### `java/com/example/snapbook/util/Constants.kt`
- baris 3: 1. DATA TAMBAHAN (ADD-ON) YANG BISA DIPILIH SAAT BOOKING
- baris 7: 2. KONSTANTA UMUM
- baris 9: Identitas studio (ubah sesuai studio)
- baris 13: Chat User -> Admin. false = dinonaktifkan sementara. Ubah ke true jika ingin diaktifkan
- baris 16: Nama koleksi Firestore
- baris 26: Peran pengguna
- baris 30: Status booking
- baris 37: Tipe promo
- baris 42: Kunci Intent
- baris 47: Pilihan kategori portofolio
- baris 50: Daftar add-on

### `java/com/example/snapbook/util/NotificationHelper.kt`
- baris 24: NOTIFICATION HELPER: channel, tampilkan notifikasi, jadwalkan pengingat
- baris 28: 1. Buat channel (wajib Android 8+)
- baris 36: 2. Tampilkan notifikasi
- baris 58: 3. Jadwalkan pengingat 24 jam sebelum tanggal pemotretan

### `java/com/example/snapbook/util/PromoHelper.kt`
- baris 7: PROMO HELPER: aturan berlaku, hitung potongan, teks label
- baris 10: 1. Apakah promo masih bisa dipakai?
- baris 17: 2. Hitung potongan dari subtotal (0 jika belum memenuhi minimal)
- baris 24: 3. Label besar: "20% OFF" / "Rp 50.000 OFF"
- baris 28: 4. Keterangan masa berlaku

### `java/com/example/snapbook/util/ReminderWorker.kt`
- baris 7: WORKER: menampilkan pengingat jadwal pemotretan (H-1)

### `java/com/example/snapbook/util/Session.kt`
- baris 5: SESSION: menyimpan peran (admin/user) di SharedPreferences

### `java/com/example/snapbook/util/StorageHelper.kt`
- baris 16: STORAGE HELPER (TANPA FIREBASE STORAGE)
- baris 24: 1. Fungsi utama (nama & hasil sama seperti versi Storage)
- baris 40: 2. Baca foto, perkecil, putar sesuai EXIF, kompres, jadikan Base64

### `java/com/example/snapbook/util/StudioHelper.kt`
- baris 7: STUDIO HELPER: pengaturan studio (nomor WA admin, reset pendapatan)
- baris 13: 1. Ambil nomor WA admin (kosong jika belum diisi)
- baris 19: 2. Admin menyimpan nomor WA
- baris 25: 3. Admin mereset pendapatan: booking sebelum waktu ini tidak dihitung lagi
- baris 31: 4. User ingin chat admin

### `java/com/example/snapbook/util/Utils.kt`
- baris 23: 1. FORMAT RUPIAH, TANGGAL, BINTANG, WARNA STATUS
- baris 45: Gabungkan tanggal + jam "HH:mm" menjadi waktu (millis)
- baris 56: Samarkan nomor: 081234567890 -> 0812****7890
- baris 62: Nomor "0812.." / "+62812.." -> "62812.."
- baris 69: 2. EXTENSION: TOAST
- baris 72: 3. EXTENSION: SALIN KE CLIPBOARD (dipakai untuk kode promo)
- baris 78: 4. EXTENSION: BUKA WHATSAPP
- baris 88: 5. EXTENSION: TOOLBAR DENGAN TOMBOL KEMBALI
- baris 96: 6. EXTENSION: TAMPIL / SEMBUNYI VIEW
- baris 101: 7. EXTENSION: TEKS BERGRADASI EMAS (kesan mewah)

## Kotlin: Basis

### `java/com/example/snapbook/base/BaseImageActivity.kt`
- baris 10: BASE: pilih foto dari KAMERA atau GALERI (dipakai form Paket & Portofolio)
- baris 15: 1. Launcher galeri
- baris 21: 2. Launcher kamera
- baris 27: 2b. Launcher galeri BANYAK foto sekaligus
- baris 33: 3. Dipanggil saat foto terpilih (diimplementasi anak kelas)
- baris 36: 3b. Dipanggil saat banyak foto terpilih (opsional di-override)
- baris 39: 3c. Buka galeri untuk pilih banyak foto
- baris 42: 4. Dialog pilihan sumber foto
- baris 52: 5. Buka kamera, simpan ke cache lewat FileProvider

## Layout XML (tampilan)

### `res/layout/activity_detail_booking.xml`
- baris 2: HALAMAN 10: DETAIL BOOKING (ADMIN & USER)
- baris 33: Judul + status
- baris 63: Data booking
- baris 188: Rincian biaya
- baris 240: Tombol ADMIN
- baris 268: Tombol USER
- baris 296: Tombol UMUM (Admin & User)

### `res/layout/activity_detail_paket.xml`
- baris 2: HALAMAN 6: DETAIL PAKET
- baris 33: Foto paket
- baris 43: Nama, harga, durasi
- baris 107: Isi paket (fitur)
- baris 128: Deskripsi

### `res/layout/activity_form_booking.xml`
- baris 2: HALAMAN 8: FORM BOOKING (USER) - paket, add-on, promo, total otomatis
- baris 33: Data pelanggan
- baris 62: Pilih paket
- baris 77: Add-on (opsional)
- baris 94: Jadwal
- baris 157: Kode promo
- baris 189: Ringkasan biaya

### `res/layout/activity_form_paket.xml`
- baris 2: HALAMAN 12: FORM PAKET (ADMIN)
- baris 33: Foto paket
- baris 66: Data paket
- baris 123: Isi paket
- baris 156: Pengaturan

### `res/layout/activity_form_portofolio.xml`
- baris 2: HALAMAN 13: FORM PORTOFOLIO (ADMIN) - bisa banyak foto sekaligus
- baris 33: Foto
- baris 84: Data foto

### `res/layout/activity_form_promo.xml`
- baris 2: HALAMAN BARU: FORM PROMO (ADMIN)
- baris 33: Kode & judul
- baris 78: Nilai diskon
- baris 121: Masa berlaku

### `res/layout/activity_login.xml`
- baris 2: HALAMAN 2: LOGIN

### `res/layout/activity_main.xml`
- baris 2: HALAMAN 4: HOME (toolbar + isi fragment + menu bawah)

### `res/layout/activity_photo_view.xml`
- baris 2: LAYOUT: LIHAT FOTO PENUH (latar hitam, ketuk foto = tutup)
- baris 9: Foto penuh
- baris 17: Tombol tutup
- baris 27: Keterangan + tombol Ubah (Admin)

### `res/layout/activity_register.xml`
- baris 2: HALAMAN 3: REGISTER (akun baru berperan USER)

### `res/layout/activity_splash.xml`
- baris 2: HALAMAN 1: SPLASH SCREEN

### `res/layout/fragment_beranda.xml`
- baris 2: HALAMAN BERANDA (USER): sapaan, promo, aksi cepat, paket populer, ulasan
- baris 14: 1. Sapaan
- baris 41: 2. Aksi cepat
- baris 193: 3. Promo spesial
- baris 243: 4. Paket populer
- baris 290: 5. Ulasan pelanggan
- baris 327: 6. Hubungi studio

### `res/layout/fragment_dashboard.xml`
- baris 2: HALAMAN 11: DASHBOARD ADMIN
- baris 14: 1. Sapaan
- baris 39: 2. Kartu ringkasan
- baris 328: 3. Aksi cepat
- baris 373: Zona uji coba: reset data

### `res/layout/fragment_list.xml`
- baris 2: LAYOUT DAFTAR: dipakai Paket, Galeri, Promo, Booking (Admin & User)
- baris 9: Judul halaman
- baris 29: Kotak pencarian (tampil jika dibutuhkan)
- baris 49: Chip filter (tampil jika dibutuhkan)
- baris 67: Daftar + pesan kosong + tombol tambah

### `res/layout/item_booking.xml`
- baris 2: ITEM: BOOKING

### `res/layout/item_chip.xml`
- baris 2: ITEM: CHIP FILTER

### `res/layout/item_paket.xml`
- baris 2: ITEM: PAKET (lencana populer, harga coret, fitur; Edit/Hapus hanya ADMIN)

### `res/layout/item_portofolio.xml`
- baris 2: ITEM: PORTOFOLIO (tombol Hapus hanya ADMIN)

### `res/layout/item_promo.xml`
- baris 2: ITEM: PROMO (daftar). Ketuk = salin kode. Edit/Hapus hanya ADMIN

### `res/layout/item_promo_banner.xml`
- baris 2: ITEM: BANNER PROMO (geser samping di Beranda)

### `res/layout/item_ulasan.xml`
- baris 2: ITEM: ULASAN PELANGGAN

## Tema, warna, menu, drawable

### `res/values/colors.xml`
- baris 2: PALET NOIR & GOLD

### `res/values/strings.xml`
- (file kecil / tanpa sub judul)

### `res/values/themes.xml`
- baris 2: 1. TEMA UTAMA: gelap mewah (Noir & Gold)
- baris 33: 2. TOOLBAR
- baris 45: 3. TOMBOL
- baris 75: 4. KOTAK INPUT (efek kaca gelap, garis emas saat fokus)
- baris 97: 5. GAMBAR BERSUDUT MELENGKUNG
- baris 107: 6. KOTAK PENCARIAN

## Menu

### `res/menu/menu_bottom_admin.xml`
- baris 2: MENU BAWAH: ADMIN (FOTOGRAFER)

### `res/menu/menu_bottom_user.xml`
- baris 2: MENU BAWAH: USER (PELANGGAN)

### `res/menu/menu_main.xml`
- baris 2: MENU TOOLBAR: TOMBOL KELUAR

## Tambahan terbaru
| File | Fungsi |
|---|---|
| `util/Anim.kt` | Animasi: `munculPerKata`, `munculPerKataSaatTerlihat`, `masukBertahap`, `efekTekan` |
| `util/ErrorHelper.kt` | `pesanError(it)` / `toastError(it)` — pesan error ramah |
| `util/ListState.kt` | State loading / kosong / error + tombol Coba lagi |
| `res/values/strings.xml` | Seluruh teks aplikasi |
| `docs/` | Halaman web promo + unduh APK (GitHub Pages) |
| `PANDUAN/PANDUAN_GITHUB.md` | Cara deploy ke GitHub |
