package com.example.snapbook.util

import android.content.Context
import com.example.snapbook.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

// ===== PESAN ERROR RAMAH (menggantikan pesan teknis seperti "PERMISSION_DENIED ...") =====

// --- 1. Ubah exception Firebase menjadi kalimat yang dimengerti pengguna ---
fun Context.pesanError(t: Throwable?): String = getString(
    when (t) {
        null -> R.string.err_umum
        is FirebaseNetworkException -> R.string.err_jaringan
        is FirebaseAuthWeakPasswordException -> R.string.err_sandi_lemah
        is FirebaseAuthUserCollisionException -> R.string.err_email_terpakai
        is FirebaseAuthInvalidUserException -> R.string.err_akun_tidak_ada
        is FirebaseAuthInvalidCredentialsException -> R.string.err_login_salah
        is FirebaseAuthException ->
            if (t.errorCode == "ERROR_TOO_MANY_REQUESTS") R.string.err_terlalu_banyak else R.string.err_umum
        is FirebaseFirestoreException -> when (t.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> R.string.err_izin
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> R.string.err_jaringan
            FirebaseFirestoreException.Code.NOT_FOUND -> R.string.err_tidak_ditemukan
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> R.string.err_belum_login
            else -> R.string.err_umum
        }
        else -> R.string.err_umum
    }
)

// --- 2. Toast error siap pakai: toastError(it) ---
fun Context.toastError(t: Throwable?) = toast(pesanError(t))
