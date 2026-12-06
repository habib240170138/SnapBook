package com.example.snapbook.util

import android.content.Context
import com.example.snapbook.R
import com.example.snapbook.model.Promo
import java.util.concurrent.TimeUnit
import kotlin.math.min

// ===== PROMO HELPER: aturan berlaku, hitung potongan, teks label =====
object PromoHelper {

    // --- 1. Apakah promo masih bisa dipakai? ---
    fun isBerlaku(p: Promo): Boolean {
        if (!p.aktif) return false
        val akhir = p.berlakuSampai ?: return true
        return System.currentTimeMillis() <= akhir.time + TimeUnit.DAYS.toMillis(1)
    }

    // --- 2. Hitung potongan dari subtotal (0 jika belum memenuhi minimal) ---
    fun potongan(p: Promo, subtotal: Long): Long {
        if (subtotal <= 0 || subtotal < p.minTransaksi) return 0
        val v = if (p.tipe == Constants.TIPE_PERSEN) subtotal * p.nilai / 100 else p.nilai
        return min(v, subtotal)
    }

    // --- 3. Label besar: "20% OFF" / "Rp 50.000 OFF" ---
    fun label(ctx: Context, p: Promo): String =
        if (p.tipe == Constants.TIPE_PERSEN) ctx.getString(R.string.diskon_persen, p.nilai) else ctx.getString(R.string.diskon_nominal, Utils.rupiah(p.nilai))

    // --- 4. Keterangan masa berlaku ---
    fun keterangan(ctx: Context, p: Promo): String {
        if (!p.aktif) return ctx.getString(R.string.promo_nonaktif)
        if (!isBerlaku(p)) return ctx.getString(R.string.promo_kedaluwarsa)
        val sampai = if (p.berlakuSampai == null) ctx.getString(R.string.tanpa_batas_waktu) else ctx.getString(R.string.berlaku_s_d, Utils.tanggal(p.berlakuSampai))
        val min = if (p.minTransaksi > 0) ctx.getString(R.string.min_transaksi_format, Utils.rupiah(p.minTransaksi)) else ""
        return sampai + min
    }
}
