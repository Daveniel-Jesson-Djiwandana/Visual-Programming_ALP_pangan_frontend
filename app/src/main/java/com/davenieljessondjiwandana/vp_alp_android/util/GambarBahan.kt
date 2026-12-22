package com.davenieljessondjiwandana.vp_alp_android.util

import androidx.annotation.DrawableRes
import com.davenieljessondjiwandana.vp_alp_android.R

// Foto bahan (res/drawable/bahan_*.webp), dicocokkan lewat nama bahan dari API.
// Sumber dan lisensi tiap foto ada di gambar-bahan/SUMBER.md.
private val petaGambarBahan = mapOf(
    "bahan_beras_premium" to R.drawable.bahan_beras_premium,
    "bahan_beras_medium" to R.drawable.bahan_beras_medium,
    "bahan_gula_kristal_putih" to R.drawable.bahan_gula_kristal_putih,
    "bahan_minyak_goreng_curah" to R.drawable.bahan_minyak_goreng_curah,
    "bahan_daging_sapi_paha_belakang" to R.drawable.bahan_daging_sapi_paha_belakang,
    "bahan_daging_ayam_ras" to R.drawable.bahan_daging_ayam_ras,
    "bahan_daging_ayam_kampung" to R.drawable.bahan_daging_ayam_kampung,
    "bahan_telur_ayam_ras" to R.drawable.bahan_telur_ayam_ras,
    "bahan_telur_ayam_kampung" to R.drawable.bahan_telur_ayam_kampung,
    "bahan_susu_kental_manis_bendera_370_gr" to R.drawable.bahan_susu_kental_manis_bendera_370_gr,
    "bahan_susu_kental_manis_indomilk_370_gr" to R.drawable.bahan_susu_kental_manis_indomilk_370_gr,
    "bahan_susu_bubuk_bendera_400_gr" to R.drawable.bahan_susu_bubuk_bendera_400_gr,
    "bahan_susu_bubuk_indomilk_400_gr" to R.drawable.bahan_susu_bubuk_indomilk_400_gr,
    "bahan_jagung_pipilan_kering" to R.drawable.bahan_jagung_pipilan_kering,
    "bahan_garam_beryodium_bata" to R.drawable.bahan_garam_beryodium_bata,
    "bahan_garam_beryodium_halus" to R.drawable.bahan_garam_beryodium_halus,
    "bahan_tepung_terigu" to R.drawable.bahan_tepung_terigu,
    "bahan_kacang_kedelai_impor" to R.drawable.bahan_kacang_kedelai_impor,
    "bahan_kacang_kedelai_lokal" to R.drawable.bahan_kacang_kedelai_lokal,
    "bahan_indomie_rasa_kari_ayam" to R.drawable.bahan_indomie_rasa_kari_ayam,
    "bahan_cabe_merah_keriting" to R.drawable.bahan_cabe_merah_keriting,
    "bahan_cabe_merah_besar" to R.drawable.bahan_cabe_merah_besar,
    "bahan_bawang_merah" to R.drawable.bahan_bawang_merah,
    "bahan_ikan_asin_teri" to R.drawable.bahan_ikan_asin_teri,
    "bahan_kacang_hijau" to R.drawable.bahan_kacang_hijau,
    "bahan_kacang_tanah" to R.drawable.bahan_kacang_tanah,
    "bahan_ketela_pohon" to R.drawable.bahan_ketela_pohon,
    "bahan_kol_kubis" to R.drawable.bahan_kol_kubis,
    "bahan_kentang" to R.drawable.bahan_kentang,
    "bahan_tomat" to R.drawable.bahan_tomat,
    "bahan_wortel" to R.drawable.bahan_wortel,
    "bahan_buncis" to R.drawable.bahan_buncis,
    "bahan_bawang_putih" to R.drawable.bahan_bawang_putih,
    "bahan_cabe_rawit_merah" to R.drawable.bahan_cabe_rawit_merah,
    "bahan_ikan_bandeng" to R.drawable.bahan_ikan_bandeng,
    "bahan_ikan_kembung" to R.drawable.bahan_ikan_kembung,
    "bahan_ikan_tongkol" to R.drawable.bahan_ikan_tongkol,
    "bahan_ikan_tuna" to R.drawable.bahan_ikan_tuna,
    "bahan_ikan_cakalang" to R.drawable.bahan_ikan_cakalang,
)

// "Kol/Kubis" -> "bahan_kol_kubis", "Susu Kental Manis Bendera 370 gr" -> "bahan_susu_kental_manis_bendera_370_gr"
fun slugBahan(nama: String): String =
    "bahan_" + nama.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

// null kalau bahan belum punya foto, pemanggil menampilkan huruf awal sebagai gantinya.
@DrawableRes
fun gambarBahan(nama: String): Int? = petaGambarBahan[slugBahan(nama)]

// Foto penuh untuk kartu utama Beranda. null = pakai gambarBahan().
// shortcut: satu foto cabe rawit dipakai untuk semua cabe merah, ganti kalau sudah ada foto per jenis.
@DrawableRes
fun fotoBesarBahan(nama: String): Int? = when (slugBahan(nama)) {
    "bahan_cabe_rawit_merah", "bahan_cabe_merah_besar", "bahan_cabe_merah_keriting" -> R.drawable.foto_cabe
    else -> null
}
