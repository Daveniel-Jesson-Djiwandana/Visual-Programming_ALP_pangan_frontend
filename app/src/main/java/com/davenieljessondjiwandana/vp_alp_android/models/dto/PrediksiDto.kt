package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PrediksiPointDto(
    val tanggal: String,
    val prediksi: Int,
    val bawah: Int,
    val atas: Int,
)

// Respons GET /api/prediksi. Data latih terlalu sedikit = data kosong dan metode null.
@Serializable
data class PrediksiDto(
    val kabkota: String,
    val bahanId: String,
    val metode: String?,
    val jumlahDataLatih: Int,
    // Rata-rata error backtest dalam persen
    val mape: Double?,
    val tanggalTerakhir: String?,
    val data: List<PrediksiPointDto>,
)
