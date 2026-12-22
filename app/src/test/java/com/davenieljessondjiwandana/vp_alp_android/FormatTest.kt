package com.davenieljessondjiwandana.vp_alp_android

import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanHarianDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatPersenBulat
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiahSingkat
import com.davenieljessondjiwandana.vp_alp_android.util.namaHariPendek
import com.davenieljessondjiwandana.vp_alp_android.util.teksPerubahan
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.pilihBerita
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.urutkanPerubahan
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {
    @Test
    fun rupiahSingkat_pakaiSatuanYangSesuai() {
        assertEquals("Rp 0", formatRupiahSingkat(0))
        assertEquals("Rp 500", formatRupiahSingkat(500))
        assertEquals("Rp 25 rb", formatRupiahSingkat(25_000))
        assertEquals("Rp 1,2 jt", formatRupiahSingkat(1_200_000))
        assertEquals("Rp 3 M", formatRupiahSingkat(3_000_000_000))
    }

    @Test
    fun rupiahSingkat_pembulatanNaikKeSatuanBerikutnya() {
        assertEquals("Rp 999,9 rb", formatRupiahSingkat(999_900))
        assertEquals("Rp 1 jt", formatRupiahSingkat(999_999))
    }

    @Test
    fun rupiah_bisaLebihBesarDariInt() {
        assertEquals("Rp 3.000.000.000", formatRupiah(3_000_000_000))
    }

    @Test
    fun namaHari_sesuaiTanggal() {
        assertEquals("Min", namaHariPendek("2026-12-20"))
        assertEquals("Sen", namaHariPendek("2026-12-14"))
        assertEquals("bukan tanggal", namaHariPendek("bukan tanggal"))
    }

    @Test
    fun persenBulat_pakaiTandaNaikDanTurun() {
        assertEquals("+57%", formatPersenBulat(56.83))
        assertEquals("−18%", formatPersenBulat(-17.6))
    }

    @Test
    fun perubahan_terbesarDulu_naikDanTurunDigabung() {
        fun item(nama: String, persen: Double) = SorotanItemDto(nama, nama, "kg", 1, 1, persen)
        val sorotan = SorotanResponseDto(
            kabkota = "surabayakota",
            tanggalTerbaru = "2026-12-20",
            tanggalPembanding = "2026-12-13",
            naik = listOf(item("Cabe", 20.3), item("Tomat", 10.7)),
            turun = listOf(item("Buncis", -17.6)),
        )
        assertEquals(listOf("Cabe", "Buncis", "Tomat"), urutkanPerubahan(sorotan).map { it.nama })
    }

    @Test
    fun teksPerubahan_untukJudulBerita() {
        assertEquals("naik 57%", teksPerubahan(56.83))
        assertEquals("turun 0,4%", teksPerubahan(-0.42))
    }

    @Test
    fun berita_pakaiHarian_laluMingguanKalauTidakAda() {
        val cabe = SorotanItemDto("cabe", "Cabe", "kg", 2, 1, 100.0)
        val buncis = SorotanItemDto("buncis", "Buncis", "kg", 9, 10, -10.0)
        val mingguan = SorotanResponseDto("surabayakota", "2026-12-20", "2026-12-13", listOf(cabe), emptyList())
        val harian = SorotanHarianDto("surabayakota", "2026-12-19", "2026-12-18", buncis)

        assertEquals("Buncis", pilihBerita(harian, mingguan, listOf(cabe))?.item?.nama)
        assertEquals("2026-12-19", pilihBerita(harian, mingguan, listOf(cabe))?.tanggal)
        assertEquals("Cabe", pilihBerita(null, mingguan, listOf(cabe))?.item?.nama)
        assertEquals(null, pilihBerita(null, mingguan, emptyList()))
    }
}
