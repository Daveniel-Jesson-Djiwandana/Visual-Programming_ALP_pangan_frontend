package com.davenieljessondjiwandana.vp_alp_android.util

import android.util.Log
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ErrorResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()

    // code = status HTTP (401, 404, 409, ...), null kalau gagal sebelum sampai server.
    // ViewModel memakai code untuk memilih pesan atau aksi (misalnya 401 = kembali ke Login).
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

private val errorJson = Json { ignoreUnknownKeys = true }

suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        // Jangan ditelan, supaya coroutine yang dibatalkan benar-benar berhenti.
        throw e
    } catch (e: HttpException) {
        val pesanServer = bacaPesanError(e)
        ApiResult.Error(pesanServer ?: "Server membalas error (${e.code()})", e.code())
    } catch (e: IOException) {
        Log.w("SafeCall", "Gagal terhubung ke server", e)
        ApiResult.Error("Tidak bisa terhubung ke server. Cek koneksi internet.")
    } catch (e: SerializationException) {
        ApiResult.Error("Format data dari server tidak sesuai")
    }
}

// Backend membalas error dengan { "error": "pesan" }. null kalau body kosong atau bentuknya lain.
private fun bacaPesanError(e: HttpException): String? {
    return try {
        val body = e.response()?.errorBody()?.string() ?: return null
        errorJson.decodeFromString<ErrorResponseDto>(body).error
    } catch (ex: SerializationException) {
        null
    } catch (ex: IllegalArgumentException) {
        null
    } catch (ex: IOException) {
        null
    }
}
