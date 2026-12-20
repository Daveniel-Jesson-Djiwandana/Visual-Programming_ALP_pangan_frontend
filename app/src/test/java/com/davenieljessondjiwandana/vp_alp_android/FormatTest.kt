package com.davenieljessondjiwandana.vp_alp_android

import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiahSingkat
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
}
