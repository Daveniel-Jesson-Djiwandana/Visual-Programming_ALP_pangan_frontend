package com.davenieljessondjiwandana.vp_alp_android.util

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        // Jangan ditelan, supaya coroutine yang dibatalkan benar-benar berhenti.
        throw e
    } catch (e: HttpException) {
        ApiResult.Error("Server membalas error (${e.code()})")
    } catch (e: IOException) {
        Log.w("SafeCall", "Gagal terhubung ke server", e)
        ApiResult.Error("Tidak bisa terhubung ke server. Cek koneksi internet.")
    } catch (e: SerializationException) {
        ApiResult.Error("Format data dari server tidak sesuai")
    }
}
