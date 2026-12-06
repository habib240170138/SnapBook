package com.example.snapbook.ui.auth

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.databinding.ActivityRegisterBinding
import com.example.snapbook.util.AuthHelper
import com.example.snapbook.util.applyGoldGradient
import com.example.snapbook.util.Constants
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// ===== HALAMAN 3: REGISTER (selalu membuat akun dengan role USER) =====
class RegisterActivity : AppCompatActivity() {

    private lateinit var b: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // --- 1. Inisialisasi ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.tvJudul.applyGoldGradient()

        b.btnRegister.setOnClickListener { register() }
        b.tvLogin.setOnClickListener { finish() }
    }

    // --- 2. Validasi input ---
    private fun register() {
        val nama = b.etNama.text.toString().trim()
        val email = b.etEmail.text.toString().trim()
        val pass = b.etPassword.text.toString()
        val konfirmasi = b.etKonfirmasi.text.toString()

        when {
            nama.isEmpty() || email.isEmpty() || pass.isEmpty() -> toast(getString(R.string.semua_kolom_wajib_diisi))
            pass.length < 6 -> toast(getString(R.string.password_minimal_6_karakter))
            pass != konfirmasi -> toast(getString(R.string.konfirmasi_password_tidak_sama))
            else -> createAccount(nama, email, pass)
        }
    }

    // --- 3. Buat akun Auth, simpan profil (role = user) di Firestore ---
    private fun createAccount(nama: String, email: String, pass: String) {
        setLoading(true)
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val profil = hashMapOf(
                    "uid" to uid,
                    "nama" to nama,
                    "email" to email,
                    "role" to Constants.ROLE_USER
                )
                db.collection(Constants.COL_USERS).document(uid).set(profil)
                    .addOnSuccessListener {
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
            .addOnFailureListener {
                setLoading(false)
                toastError(it)
            }
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
        b.btnRegister.isEnabled = !loading
    }
}
