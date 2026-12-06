package com.example.snapbook.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.snapbook.R
import com.example.snapbook.util.AuthHelper
import com.example.snapbook.util.applyGoldGradient
import com.google.firebase.auth.FirebaseAuth

// ===== HALAMAN 1: SPLASH SCREEN (animasi fade-in bernuansa emas) =====
class SplashActivity : AppCompatActivity() {

    // --- 1. Tampilan + animasi, lalu pindah halaman setelah 2 detik ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logo = findViewById<TextView>(R.id.tvLogo)
        logo.applyGoldGradient()

        // Fade-in + naik pelan untuk cincin, judul, dan tagline
        listOf<View>(
            findViewById(R.id.logoRing), logo, findViewById(R.id.tvTagline)
        ).forEachIndexed { index, v ->
            v.alpha = 0f
            v.translationY = 30f
            v.animate().alpha(1f).translationY(0f)
                .setStartDelay(150L * index).setDuration(700).start()
        }

        Handler(Looper.getMainLooper()).postDelayed({ routeUser() }, 2000)
    }

    // --- 2. Belum login -> Login. Sudah login -> cek role -> Main ---
    private fun routeUser() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            goLogin()
        } else {
            AuthHelper.loadRoleAndOpenMain(this, user.uid) { goLogin() }
        }
    }

    private fun goLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
