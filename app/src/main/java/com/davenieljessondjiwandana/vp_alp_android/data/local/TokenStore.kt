package com.davenieljessondjiwandana.vp_alp_android.data.local

import android.content.Context
import android.content.SharedPreferences

// Menyimpan token login dan userId supaya user tidak perlu login ulang setiap buka aplikasi.
object TokenStore {

    private const val NAMA_FILE = "auth"
    private const val KEY_TOKEN = "access_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_KABKOTA = "kabkota"

    private lateinit var prefs: SharedPreferences

    // Dipanggil sekali di MainActivity sebelum ada request ke server.
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)
    }

    val token: String?
        get() = prefs.getString(KEY_TOKEN, null)

    val userId: String?
        get() = prefs.getString(KEY_USER_ID, null)

    // Kode daerah default user (dari /api/auth/me), dipakai sebagai pilihan awal di Beranda dan Harga.
    val kabkota: String?
        get() = prefs.getString(KEY_KABKOTA, null)

    fun sudahLogin(): Boolean {
        return token != null && userId != null
    }

    fun simpanToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun simpanUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun simpanKabkota(kode: String?) {
        prefs.edit().putString(KEY_KABKOTA, kode).apply()
    }

    fun hapus() {
        prefs.edit().clear().apply()
    }
}
