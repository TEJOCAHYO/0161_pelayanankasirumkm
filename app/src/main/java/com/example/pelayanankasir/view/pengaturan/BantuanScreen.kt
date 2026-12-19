package com.example.pelayanankasir.view.pengaturan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pelayanankasir.ui.theme.*

@Composable
fun BantuanScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            KasirTopBar(title = "Bantuan & Panduan", onBack = onBack)
        },
        containerColor = SeafoamLight
