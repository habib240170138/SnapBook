package com.example.snapbook.util

import com.example.snapbook.databinding.FragmentListBinding

// ===== STATE DAFTAR: loading / kosong / error (+ tombol coba lagi) untuk fragment_list =====
class ListState(private val b: FragmentListBinding) {

    // --- 1. Sedang memuat ---
    fun loading() {
        b.progress.visibleIf(true)
        b.boxError.visibleIf(false)
        b.tvEmpty.visibleIf(false)
    }

    // --- 2. Data tiba: tampilkan daftar atau pesan kosong ---
    fun siap(kosong: Boolean) {
        b.progress.visibleIf(false)
        b.boxError.visibleIf(false)
        b.tvEmpty.visibleIf(kosong)
        b.recycler.visibleIf(!kosong)
    }

    // --- 3. Gagal: pesan ramah + tombol coba lagi ---
    fun error(pesan: String, ulang: () -> Unit) {
        b.progress.visibleIf(false)
        b.tvEmpty.visibleIf(false)
        b.recycler.visibleIf(false)
        b.tvError.text = pesan
        b.boxError.visibleIf(true)
        b.btnRetry.setOnClickListener { loading(); ulang() }
    }
}
