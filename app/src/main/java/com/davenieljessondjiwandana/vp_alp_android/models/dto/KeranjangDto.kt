package com.davenieljessondjiwandana.vp_alp_android.data.dto

data class ItemKeranjangDto(
    val id: String,
    val bahanId: String,
    val namaBahan: String,
    val satuan: String,
    val jumlah: Double,
    val hargaEstimasi: Int,
) {
    val subtotalEstimasi: Int
        get() = (jumlah * hargaEstimasi).toInt()
}