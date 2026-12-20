package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.LoginRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RegisterRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UserDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

class AuthRepository(
    private val api: ApiService = ApiClient.api,
) {

    suspend fun register(request: RegisterRequest): ApiResult<UserDto> {
        return safeCall { api.register(request) }
    }

    // Login hanya mengembalikan token, jadi userId diambil lewat /me lalu keduanya disimpan.
    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        val token = when (val hasilLogin = safeCall { api.login(LoginRequest(email, password)) }) {
            is ApiResult.Success -> hasilLogin.data.accessToken
            is ApiResult.Error -> return hasilLogin
        }
        TokenStore.simpanToken(token)

        val hasilMe = safeCall { api.getMe() }
        if (hasilMe is ApiResult.Success) {
            TokenStore.simpanUserId(hasilMe.data.id)
            TokenStore.simpanKabkota(hasilMe.data.kabkotaDefault)
        } else {
            // Jangan simpan setengah: token tanpa userId membuat riwayat tidak bisa dibuka.
            TokenStore.hapus()
        }
        return hasilMe
    }

    suspend fun getMe(): ApiResult<UserDto> {
        return safeCall { api.getMe() }
    }

    fun sudahLogin(): Boolean {
        return TokenStore.sudahLogin()
    }

    fun logout() {
        TokenStore.hapus()
    }
}
