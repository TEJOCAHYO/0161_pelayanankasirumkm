package com.example.pelayanankasir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pelayanankasir.ui.theme.PelayananKasirTheme
import com.example.pelayanankasir.view.uicontroller.NavigasiUtama

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PelayananKasirTheme {
                NavigasiUtama()
            }
        }
    }
}