package com.example.snapbook.util

import android.app.Activity
import android.content.Intent
import com.example.snapbook.ui.main.MainActivity
import com.google.firebase.firestore.FirebaseFirestore

// ===== AUTH HELPER: ambil role dari Firestore lalu buka halaman utama =====
object AuthHelper {
    fun loadRoleAndOpenMain(activity: Activity, uid: String, onError: (String) -> Unit) {
        FirebaseFirestore.getInstance().collection(Constants.COL_USERS).document(uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: Constants.ROLE_USER
                Session.setRole(activity, role)
                activity.startActivity(Intent(activity, MainActivity::class.java))
                activity.finish()
            }
            .addOnFailureListener { onError(activity.pesanError(it)) }
    }
}
