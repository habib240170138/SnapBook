package com.example.snapbook.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityLoginBinding
import com.example.snapbook.util.AuthHelper
import com.example.snapbook.util.applyGoldGradient
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.auth.FirebaseAuth

// ===== HALAMAN 2: LOGIN (Admin & User memakai halaman yang sama) =====
class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.tvJudul.applyGoldGradient()

        b.btnLogin.setOnClickListener { login() }
        b.tvRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }

    // --- 2. Validasi + login Firebase Auth ---
    private fun login() {
        val email = b.etEmail.text.toString().trim()
        val password = b.etPassword.text.toString()
        if (email.isEmpty() || password.isEmpty()) {
            toast(getString(R.string.email_dan_password_wajib_diisi))
            return
        }
        setLoading(true)
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                // --- 3. Ambil role (admin/user) lalu buka halaman utama ---
                val uid = result.user?.uid ?: return@addOnSuccessListener
                AuthHelper.loadRoleAndOpenMain(this, uid) { err ->
                    setLoading(false)
                    toast(err)
                }
            }
            .addOnFailureListener {
                setLoading(false)
                toastError(it)
            }
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnLogin.isEnabled = !loading
    }
}
