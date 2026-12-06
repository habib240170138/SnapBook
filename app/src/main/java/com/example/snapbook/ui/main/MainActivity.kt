package com.example.snapbook.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityMainBinding
import com.example.snapbook.model.Booking
import com.example.snapbook.ui.auth.LoginActivity
import com.example.snapbook.util.Constants
import com.example.snapbook.util.NotificationHelper
import com.example.snapbook.util.Session
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// ===== HALAMAN 4: HOME (menu bawah berbeda untuk ADMIN dan USER) =====
class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private var bookingListener: ListenerRegistration? = null
    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // --- 1. Inisialisasi, pilih menu sesuai role ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)

        val admin = Session.isAdmin(this)
        supportActionBar?.title = "SnapBook"
        supportActionBar?.subtitle = if (admin) "Mode Admin" else "Mode Pelanggan"

        NotificationHelper.createChannel(this)
        requestNotifPermission()

        b.bottomNav.inflateMenu(if (admin) R.menu.menu_bottom_admin else R.menu.menu_bottom_user)
        b.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_dashboard -> DashboardFragment()
                R.id.nav_beranda -> BerandaFragment()
                R.id.nav_promo -> PromoFragment()
                R.id.nav_paket -> PaketFragment()
                R.id.nav_portofolio -> PortofolioFragment()
                else -> BookingFragment()
            }
            supportFragmentManager.beginTransaction().replace(R.id.container, fragment).commit()
            true
        }
        if (savedInstanceState == null) {
            b.bottomNav.selectedItemId = if (admin) R.id.nav_dashboard else R.id.nav_beranda
        }

        // User: pantau perubahan status booking untuk notifikasi
        if (!admin) listenBookingStatus()
    }

    // --- 1b. Pindah tab dari fragment lain (dipakai Beranda) ---
    fun selectTab(id: Int) {
        b.bottomNav.selectedItemId = id
    }

    // --- 2. Izin notifikasi (Android 13+) ---
    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // --- 3. Notifikasi saat admin mengubah status booking milik user ---
    private fun listenBookingStatus() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        bookingListener = FirebaseFirestore.getInstance()
            .collection(Constants.COL_BOOKING)
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snap, _ ->
                snap?.documentChanges?.forEach { change ->
                    if (change.type != DocumentChange.Type.MODIFIED) return@forEach
                    if (change.document.metadata.hasPendingWrites()) return@forEach // abaikan ubahan lokal
                    val bk = change.document.toObject(Booking::class.java)
                    bk.bookingId = change.document.id
                    NotificationHelper.show(
                        this, bk.bookingId.hashCode(),
                        "Status Booking Diperbarui",
                        "Booking ${bk.jenisPaket} kini berstatus ${bk.status}"
                    )
                    if (bk.status == Constants.STATUS_DITERIMA) {
                        NotificationHelper.scheduleReminder(this, bk)
                    }
                }
            }
    }

    // --- 4. Menu toolbar: Keluar ---
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut()
            Session.clear(this)
            startActivity(
                Intent(this, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroy() {
        bookingListener?.remove()
        super.onDestroy()
    }
}
