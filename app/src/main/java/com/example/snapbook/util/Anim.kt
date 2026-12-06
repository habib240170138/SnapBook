package com.example.snapbook.util

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.graphics.Rect
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView

// ===== ANIMASI NATIVE (pengganti GSAP / ScrollTrigger / Motion untuk aplikasi Android) =====

// --- 1. Span yang transparansinya bisa diubah per kata ---
private class AlphaSpan(private val warna: Int) : CharacterStyle() {
    var alpha = 0f
    override fun updateDrawState(tp: TextPaint) {
        tp.color = (warna and 0x00FFFFFF) or ((((warna ushr 24) * alpha).toInt().coerceIn(0, 255)) shl 24)
    }
}

// --- 2. Judul muncul PER KATA (fade bertahap). Dijalankan langsung ---
fun TextView.munculPerKata(jedaAwal: Long = 0L, jedaTiapKata: Long = 90L) {
    val teks = text?.toString().orEmpty()
    if (teks.isBlank()) return
    val spannable = SpannableString(teks)
    val spans = mutableListOf<AlphaSpan>()
    var i = 0
    while (i < teks.length) {
        if (teks[i].isWhitespace()) { i++; continue }
        var j = i
        while (j < teks.length && !teks[j].isWhitespace()) j++
        val sp = AlphaSpan(currentTextColor)
        spannable.setSpan(sp, i, j, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        spans.add(sp)
        i = j
    }
    text = spannable
    spans.forEachIndexed { n, sp ->
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 420
            startDelay = jedaAwal + n * jedaTiapKata
            interpolator = DecelerateInterpolator()
            addUpdateListener { sp.alpha = it.animatedValue as Float; invalidate() }
            start()
        }
    }
}

// --- 3. Sama seperti ScrollTrigger: baru jalan SAAT judul terlihat di layar (sekali saja) ---
fun TextView.munculPerKataSaatTerlihat() {
    val teks = text?.toString().orEmpty()
    if (teks.isBlank()) return
    // sembunyikan dulu agar tidak "berkedip"
    val sembunyi = SpannableString(teks).apply {
        setSpan(AlphaSpan(currentTextColor), 0, teks.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    text = sembunyi
    var sudah = false
    val rect = Rect()
    lateinit var cek: () -> Unit
    val scrollL = android.view.ViewTreeObserver.OnScrollChangedListener { cek() }
    val layoutL = android.view.ViewTreeObserver.OnGlobalLayoutListener { cek() }
    cek = {
        if (!sudah && isAttachedToWindow && getGlobalVisibleRect(rect) && rect.height() >= height * 0.6f) {
            sudah = true
            viewTreeObserver.run {
                if (isAlive) { removeOnScrollChangedListener(scrollL); removeOnGlobalLayoutListener(layoutL) }
            }
            text = teks
            munculPerKata()
        }
    }
    viewTreeObserver.addOnScrollChangedListener(scrollL)
    viewTreeObserver.addOnGlobalLayoutListener(layoutL)
}

// --- 4. Kartu masuk: fade + naik, bertahap sesuai urutan (stagger) ---
fun View.masukBertahap(posisi: Int) {
    alpha = 0f
    translationY = 48f
    animate().alpha(1f).translationY(0f)
        .setStartDelay((posisi.coerceAtMost(8)) * 55L)
        .setDuration(380)
        .setInterpolator(DecelerateInterpolator())
        .start()
}

// --- 5. Efek tekan (pengganti hover): mengecil sedikit saat disentuh, membal saat dilepas ---
@SuppressLint("ClickableViewAccessibility")
fun View.efekTekan() {
    setOnTouchListener { v, e ->
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN ->
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(110).setInterpolator(DecelerateInterpolator()).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(OvershootInterpolator(2.2f)).start()
        }
        false // klik tetap diteruskan
    }
}
