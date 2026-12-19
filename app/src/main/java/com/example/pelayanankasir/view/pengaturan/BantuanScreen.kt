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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GuideCard(
                title = "1. Mencatat Transaksi Kasir",
                body = "Buka menu 'Buka Kasir', pilih makanan/minuman yang dipesan pelanggan, tekan tombol 'Bayar', pilih metode pembayaran (Tunai/QRIS/Transfer), lalu simpan untuk melihat struk."
            )
            GuideCard(
                title = "2. Mencatat Pengeluaran & Bukti Nota",
                body = "Masuk ke menu 'Pengeluaran', tekan '+ Catat Keluar', pilih sumber dana (Kas Laci atau Non-Kas), lalu lampirkan foto struk belanja bila tersedia."
            )
            GuideCard(
                title = "3. Tutup Kas Harian",
                body = "Di akhir jam operasional, buka 'Tutup Kas', masukkan modal awal serta uang fisik aktual di laci kasir. Sistem otomatis menghitung selisih kas."
            )
            GuideCard(
                title = "4. Hak Akses Pemilik vs Kasir",
                body = "Kasir dapat mencatat penjualan, pengeluaran, dan tutup kas. Pemilik memiliki akses tambahan untuk mengelola menu, akun kasir, membatalkan nota, membuka kembali kas, melihat laporan laba bersih, serta ekspor PDF/CSV."
            )
        }
    }
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold, color = MarineTeal)
            Text(body, style = MaterialTheme.typography.bodySmall, color = SeaTextDark.copy(alpha = 0.72f))
        }
    }
}

