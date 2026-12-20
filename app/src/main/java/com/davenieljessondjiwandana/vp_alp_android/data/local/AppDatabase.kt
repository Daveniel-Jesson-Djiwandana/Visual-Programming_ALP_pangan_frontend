package com.davenieljessondjiwandana.vp_alp_android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Cache harga supaya daftar dan grafik tetap tampil tanpa sinyal.
@Database(
    entities = [KabkotaEntity::class, HargaEntity::class, HargaSeriesEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun hargaDao(): HargaDao

    companion object {
        private lateinit var db: AppDatabase

        val hargaDao: HargaDao
            get() = db.hargaDao()

        // Dipanggil di MainActivity. onCreate bisa jalan lagi (misalnya layar diputar), database cukup dibuat sekali.
        fun init(context: Context) {
            if (!::db.isInitialized) {
                db = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "pangan.db").build()
            }
        }
    }
}
