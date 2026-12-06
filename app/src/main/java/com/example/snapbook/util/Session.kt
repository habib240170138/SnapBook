package com.example.snapbook.util

import android.content.Context

// ===== SESSION: menyimpan peran (admin/user) di SharedPreferences =====
object Session {
    private const val PREF = "snapbook_session"
    private const val KEY_ROLE = "role"

    fun setRole(ctx: Context, role: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_ROLE, role).apply()
    }

    fun getRole(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_ROLE, Constants.ROLE_USER) ?: Constants.ROLE_USER

    fun isAdmin(ctx: Context): Boolean = getRole(ctx) == Constants.ROLE_ADMIN

    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
