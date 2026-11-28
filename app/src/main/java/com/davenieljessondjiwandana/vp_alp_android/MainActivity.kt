package com.davenieljessondjiwandana.vp_alp_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.davenieljessondjiwandana.vp_alp_android.navigation.AppNavHost
import com.davenieljessondjiwandana.vp_alp_android.ui.theme.VP_ALP_AndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VP_ALP_AndroidTheme() {
                AppNavHost()
            }
        }
    }
}
