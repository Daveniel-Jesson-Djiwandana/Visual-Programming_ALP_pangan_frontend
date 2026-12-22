package com.davenieljessondjiwandana.vp_alp_android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.davenieljessondjiwandana.vp_alp_android.data.local.AppDatabase
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.navigation.AppNavHost
import com.davenieljessondjiwandana.vp_alp_android.ui.theme.VP_ALP_AndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Harus sebelum request pertama, karena interceptor di ApiClient membaca token dari sini.
        TokenStore.init(applicationContext)
        AppDatabase.init(applicationContext)
        // Aplikasi selalu terang, jadi ikon status bar selalu gelap.
        val terang = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = terang, navigationBarStyle = terang)
        setContent {
            VP_ALP_AndroidTheme {
                AppNavHost()
            }
        }
    }
}
