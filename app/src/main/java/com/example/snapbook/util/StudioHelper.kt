package com.example.snapbook.util

import com.example.snapbook.R
import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

// ===== STUDIO HELPER: pengaturan studio (nomor WA admin, reset pendapatan) =====
object StudioHelper {

    private fun doc() = FirebaseFirestore.getInstance()
        .collection(Constants.COL_SETTINGS).document(Constants.DOC_STUDIO)

    // --- 1. Ambil nomor WA admin (kosong jika belum diisi) ---
    fun ambilWa(onResult: (String) -> Unit) {
        doc().get().addOnSuccessListener { onResult(it.getString("wa") ?: "") }
            .addOnFailureListener { onResult("") }
    }

    // --- 2. Admin menyimpan nomor WA ---
    fun simpanWa(nomor: String, onDone: (Boolean) -> Unit) {
        doc().set(hashMapOf<String, Any>("wa" to Utils.normalisasiNomor(nomor)), com.google.firebase.firestore.SetOptions.merge())
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    // --- 3. Admin mereset pendapatan: booking sebelum waktu ini tidak dihitung lagi ---
    fun resetPendapatan(onDone: (Boolean) -> Unit) {
        doc().set(hashMapOf<String, Any>("resetPendapatanAt" to Date()), com.google.firebase.firestore.SetOptions.merge())
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    // --- 4. User ingin chat admin ---
    // Dinonaktifkan sementara (CHAT_USER_AKTIF = false). Jika diaktifkan: butuh nomor yang diisi admin.
    fun chatAdmin(ctx: Context, pesan: String) {
        if (!Constants.CHAT_USER_AKTIF) {
            ctx.toast(ctx.getString(R.string.chat_nonaktif))
            return
        }
        ambilWa { nomor ->
            if (nomor.isBlank()) ctx.toast(ctx.getString(R.string.chat_nomor_kosong))
            else ctx.openWhatsApp(nomor, pesan)
        }
    }
}
