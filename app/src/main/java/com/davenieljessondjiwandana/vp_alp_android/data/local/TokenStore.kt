package com.davenieljessondjiwandana.vp_alp_android.data.local

import android.content.Context
import android.content.SharedPreferences

// Menyimpan token login dan userId supaya user tidak perlu login ulang setiap buka aplikasi.
// userId dipakai untuk header X-User-Id di /api/riwayat (sampai riwayat pindah ke Bearer).
object TokenStore {

    private const val NAMA_FILE = "auth"
    private const val KEY_TOKEN = "access_token"
    private const val KEY_USER_ID = "user_id"

    private lateinit var prefs: SharedPreferences

    // Dipanggil sekali di MainActivity sebelum ada request ke server.
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)
    }

    val token: String?
        get() = prefs.getString(KEY_TOKEN, null)

    val userId: String?
        get() = prefs.getString(KEY_USER_ID, null)

    fun sudahLogin(): Boolean {
        return token != null && userId != null
    }

    fun simpanToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun simpanUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun hapus() {
        prefs.edit().clear().apply()
    }
}
