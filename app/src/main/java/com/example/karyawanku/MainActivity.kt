package com.example.karyawanku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.karyawanku.ui.navigation.AppNavigation
import com.example.karyawanku.ui.theme.KaryawankuTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            KaryawankuTheme {
                AppNavigation()
            }
        }
    }
}