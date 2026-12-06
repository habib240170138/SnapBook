package com.example.snapbook.util

import com.example.snapbook.R
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.net.Uri
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ===== 1. FORMAT RUPIAH, TANGGAL, BINTANG, WARNA STATUS =====
object Utils {
    private val localeId = Locale("id", "ID")

    fun rupiah(value: Long): String = NumberFormat.getCurrencyInstance(localeId).format(value)

    fun tanggal(date: Date?): String =
        if (date == null) "-" else SimpleDateFormat("dd MMMM yyyy", localeId).format(date)

    fun bintang(rating: Int): String {
        val r = rating.coerceIn(0, 5)
        return "★".repeat(r) + "☆".repeat(5 - r)
    }

    fun statusColor(status: String): Int = when (status) {
        Constants.STATUS_MENUNGGU -> Color.parseColor("#FFB74D")
        Constants.STATUS_DITERIMA -> Color.parseColor("#66D18F")
        Constants.STATUS_DITOLAK -> Color.parseColor("#FF7A7A")
        Constants.STATUS_SELESAI -> Color.parseColor("#7FB7FF")
        else -> Color.GRAY
    }

    // --- Gabungkan tanggal + jam "HH:mm" menjadi waktu (millis) ---
    fun waktuMulai(date: Date?, jam: String): Long {
        val cal = Calendar.getInstance()
        if (date != null) cal.time = date
        val p = jam.split(":")
        cal.set(Calendar.HOUR_OF_DAY, p.getOrNull(0)?.toIntOrNull() ?: 9)
        cal.set(Calendar.MINUTE, p.getOrNull(1)?.toIntOrNull() ?: 0)
        cal.set(Calendar.SECOND, 0)
        return cal.timeInMillis
    }

    // --- Samarkan nomor: 081234567890 -> 0812****7890 ---
    fun samarkan(nomor: String): String {
        if (nomor.length <= 6) return "*".repeat(nomor.length)
        return nomor.take(4) + "*".repeat(nomor.length - 8) + nomor.takeLast(4)
    }

    // --- Nomor "0812.." / "+62812.." -> "62812.." ---
    fun normalisasiNomor(nomor: String): String {
        val d = nomor.filter { it.isDigit() }
        return if (d.startsWith("0")) "62" + d.substring(1) else d
    }
}

// ===== 2. EXTENSION: TOAST =====
fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

// ===== 3. EXTENSION: SALIN KE CLIPBOARD (dipakai untuk kode promo) =====
fun Context.copyToClipboard(label: String, text: String) {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

// ===== 4. EXTENSION: BUKA WHATSAPP =====
fun Context.openWhatsApp(nomor: String, pesan: String) {
    val url = "https://wa.me/${Utils.normalisasiNomor(nomor)}?text=${Uri.encode(pesan)}"
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        toast(getString(R.string.err_no_whatsapp))
    }
}

// ===== 5. EXTENSION: TOOLBAR DENGAN TOMBOL KEMBALI =====
fun AppCompatActivity.setupToolbar(toolbar: MaterialToolbar, title: String) {
    setSupportActionBar(toolbar)
    supportActionBar?.title = title
    supportActionBar?.setDisplayHomeAsUpEnabled(true)
    toolbar.setNavigationOnClickListener { finish() }
}

// ===== 6. EXTENSION: TAMPIL / SEMBUNYI VIEW =====
fun View.visibleIf(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

// ===== 7. EXTENSION: TEKS BERGRADASI EMAS (kesan mewah) =====
fun TextView.applyGoldGradient() {
    post {
        val width = paint.measureText(text.toString()).coerceAtLeast(1f)
        paint.shader = LinearGradient(
            0f, 0f, width, textSize,
            intArrayOf(Color.parseColor("#F7E7A1"), Color.parseColor("#D4AF37"), Color.parseColor("#A67C00")),
            null, Shader.TileMode.CLAMP
        )
        invalidate()
    }
}
