# PANDUAN UBAH CEPAT - "Ingin mengubah X, buka file Y"

Semua path relatif terhadap `app/src/main/`. Nomor baris lengkap ada di `DAFTAR_ISI.md`.
Setiap file punya sub judul `// --- N. ... ---` (Kotlin) atau `<!-- ### ... ### -->` (XML).

## A. Data studio
| Ingin mengubah | Buka file | Bagian |
|---|---|---|
| Nama studio | java/.../util/Constants.kt | `STUDIO_NAMA` |
| Aktifkan chat User ke Admin | java/.../util/Constants.kt | `CHAT_USER_AKTIF` (false = nonaktif sementara) |
| Nomor WhatsApp admin | di aplikasi: login Admin > Dashboard > Atur Nomor WhatsApp Admin | tersimpan di Firestore `settings/studio` |
| Reset pendapatan / hapus riwayat (uji coba) | ui/main/DashboardFragment.kt | bagian 4-7 |
| Samarkan nomor HP | util/Utils.kt `samarkan()`, ui/booking/DetailBookingActivity.kt `tampilTelepon()` |
| Lihat foto penuh | ui/portofolio/PhotoViewActivity.kt, res/layout/activity_photo_view.xml |
| Daftar add-on (nama + harga) | java/.../util/Constants.kt | `ADD_ONS` |
| Kategori galeri | java/.../util/Constants.kt | `KATEGORI` |
| Status booking | java/.../util/Constants.kt | `DAFTAR_STATUS` |
| Tipe promo (Persen / Nominal) | java/.../util/Constants.kt + util/PromoHelper.kt | `potongan()` |

## B. Tampilan / tema
| Ingin mengubah | Buka file |
|---|---|
| Warna emas / hitam / krem | res/values/colors.xml |
| Gaya tombol, input, kartu, font serif | res/values/themes.xml |
| Gradasi tombol emas | res/drawable/bg_gold_button.xml |
| Kartu promo emas | res/drawable/bg_gold_card.xml |
| Lencana POPULER | res/drawable/bg_badge_gold.xml |
| Latar kartu gelap | res/drawable/bg_card.xml |
| Ikon (Beranda, Promo, Cari, Bintang, Chat, dll) | res/drawable/ic_*.xml |
| Menu bawah User | res/menu/menu_bottom_user.xml |
| Menu bawah Admin | res/menu/menu_bottom_admin.xml |

## C. Halaman User
| Ingin mengubah | Layout | Kotlin |
|---|---|---|
| Beranda (sapaan, aksi cepat, promo, populer, ulasan) | res/layout/fragment_beranda.xml | ui/main/BerandaFragment.kt |
| Daftar Paket (cari + filter) | res/layout/fragment_list.xml, item_paket.xml | ui/main/PaketFragment.kt, adapter/PaketAdapter.kt |
| Detail Paket (fitur centang) | res/layout/activity_detail_paket.xml | ui/paket/DetailPaketActivity.kt |
| Form Booking (add-on, jam, promo, total) | res/layout/activity_form_booking.xml | ui/booking/FormBookingActivity.kt |
| Cara hitung total / diskon | - | FormBookingActivity.kt bagian "Hitung ringkasan biaya" |
| Promo (salin kode) | res/layout/item_promo.xml | ui/main/PromoFragment.kt, adapter/PromoAdapter.kt |
| Galeri (filter kategori) | res/layout/item_portofolio.xml | ui/main/PortofolioFragment.kt |
| Riwayat booking (filter status) | res/layout/item_booking.xml | ui/main/BookingFragment.kt |
| Detail booking: WhatsApp, kalender, ulasan | res/layout/activity_detail_booking.xml | ui/booking/DetailBookingActivity.kt |

## D. Halaman Admin
| Ingin mengubah | Layout | Kotlin |
|---|---|---|
| Dashboard (pendapatan, rating, aksi cepat) | res/layout/fragment_dashboard.xml | ui/main/DashboardFragment.kt |
| Form Paket (harga coret, fitur, populer) | res/layout/activity_form_paket.xml | ui/paket/FormPaketActivity.kt |
| Form Promo | res/layout/activity_form_promo.xml | ui/promo/FormPromoActivity.kt |
| Upload banyak foto | res/layout/activity_form_portofolio.xml | ui/portofolio/FormPortofolioActivity.kt (bagian "Upload BANYAK foto") |
| Kualitas / ukuran foto (Base64) | - | util/StorageHelper.kt: `MAX_SIZE`, `JPEG_QUALITY` |

## E. Firebase
| Ingin mengubah | File |
|---|---|
| Aturan keamanan (promo & ulasan sudah ada) | firebase/firestore.rules (salin ke Firebase > Firestore > Rules > Publish) |
| Nama koleksi | util/Constants.kt (`COL_*`) |
| Teks notifikasi | util/NotificationHelper.kt, ui/main/MainActivity.kt |

## F. Cara menambah fitur baru (pola)
1. Tambah field di model (`model/`).
2. Tambah view di layout XML (beri `android:id`).
3. Pakai di Kotlin lewat ViewBinding: `b.namaId`.
4. Simpan/baca lewat Firestore (lihat pola di `FormPaketActivity.kt`).
