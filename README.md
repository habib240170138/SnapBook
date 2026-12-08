# SnapBook - Aplikasi Booking Jasa Fotografi

Aplikasi Android untuk memesan jasa fotografi. Pelanggan (User) memilih paket, memesan jadwal, dan memantau status booking. Fotografer (Admin) mengelola paket, galeri, promo, dan pesanan.

Proyek UAS Mobile Programming - Habib Habsyi Al-Qudsyi (NIM 240170138).

## Unduh dan pasang
- **APK terbaru:** https://github.com/habib240170138/SnapBook/releases/latest/download/SnapBook.apk
- **Halaman web:** https://habib240170138.github.io/SnapBook/
- Semua versi: https://github.com/habib240170138/SnapBook/releases

Cara pasang: buka file APK di HP Android (7.0 atau lebih baru), izinkan **Install unknown apps** bila diminta, lalu buka SnapBook dan daftar akun baru. Karena tidak berasal dari Play Store, Android dapat menampilkan peringatan keamanan saat memasang.

## Fitur

### User (pelanggan)
- Registrasi dan login (Firebase Authentication)
- Beranda: banner promo, paket populer, ulasan
- Paket foto dengan pencarian dan filter (Semua, Populer, Termurah)
- Galeri portofolio
- Booking: pilih paket, tanggal, jam, lokasi, add-on, dan kode promo (total dihitung otomatis)
- Riwayat booking, ubah atau batalkan selama status Menunggu, beri ulasan bintang setelah Selesai
- **Jadwal Terisi:** melihat tanggal dan jam yang sudah dipesan orang lain agar tidak bentrok (nama disamarkan, tanpa nomor HP, lokasi, atau harga)
- Foto dari kamera atau galeri, notifikasi pengingat jadwal, tambah ke kalender, chat WhatsApp studio

### Admin (fotografer)
- Dashboard pendapatan dan rating
- Kelola paket, galeri, dan promo (tambah, ubah, hapus)
- Kelola booking: terima, tolak, selesaikan; nomor pelanggan tampil lengkap
- Atur nomor WhatsApp studio

## Teknologi
Kotlin, ViewBinding, Material 3 (tema Noir & Gold), Firebase Authentication, Cloud Firestore, WorkManager. Foto disimpan sebagai Base64 terkompres di Firestore sehingga **tidak memerlukan Firebase Storage atau paket Blaze**.

Arsitektur berlapis: Activity/Fragment, kelas helper di paket `util`, lalu Firebase.

## Struktur data (Cloud Firestore)
| Koleksi | Isi |
|---|---|
| `users` | uid, nama, email, role (`user` / `admin`) |
| `booking` | data utama (CRUD): pelanggan, paket, tanggal, jam, lokasi, status, rincian biaya |
| `jadwal` | jadwal publik tanpa data pribadi: tanggal, jam, paket, status, nama berinisial |
| `paket`, `portofolio`, `promo` | katalog, galeri, kode promo |
| `ulasan` | ulasan pelanggan (ID dokumen = bookingId) |
| `settings` | nomor WhatsApp studio dan penanda reset pendapatan |

Aturan keamanan ada di `firebase/firestore.rules`: booking hanya bisa dibaca pemilik dan admin; katalog hanya bisa diubah admin.

## Menjalankan dari kode
1. Buka folder proyek di Android Studio (File > Open) dan tunggu Gradle sync.
2. Buat proyek di Firebase Console, tambahkan aplikasi Android dengan package `com.example.snapbook`, lalu taruh `google-services.json` asli di folder `app/`. File ini tidak disertakan di repositori.
3. Aktifkan **Authentication > Email/Password** dan **Firestore Database**.
4. Salin isi `firebase/firestore.rules` ke Firestore > Rules, lalu Publish.
5. Jalankan di emulator atau HP.

## Membuat akun Admin
1. Daftar akun biasa lewat aplikasi (role otomatis `user`).
2. Firebase Console > Firestore > koleksi `users` > dokumen akun itu > ubah field `role` menjadi `admin`.
3. Logout lalu login lagi.

## Halaman web
Folder `docs/` berisi halaman web promosi (GSAP, ScrollTrigger, Lenis, Motion) yang dipublikasikan lewat GitHub Pages.

## Panduan kode
Folder `PANDUAN/` berisi daftar isi file dan panduan mengubah bagian tertentu. Setiap file kode memakai komentar sub judul bernomor agar mudah dicari.