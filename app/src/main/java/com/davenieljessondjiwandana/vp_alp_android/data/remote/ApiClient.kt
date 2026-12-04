package com.davenieljessondjiwandana.vp_alp_android.data.remote

import com.davenieljessondjiwandana.vp_alp_android.BuildConfig
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object ApiClient {

    // Field baru dari backend tidak membuat aplikasi crash.
    private val json = Json { ignoreUnknownKeys = true }

    // Menempelkan "Authorization: Bearer <token>" ke setiap request kalau user sudah login.
    // Endpoint publik (harga, kabkota) mengabaikan header ini.
    private val authInterceptor = Interceptor { chain ->
        val token = TokenStore.token
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}
