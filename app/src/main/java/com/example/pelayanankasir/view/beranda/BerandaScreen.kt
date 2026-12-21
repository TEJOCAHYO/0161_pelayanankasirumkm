package com.example.pelayanankasir.view.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.BerandaViewModel

@Composable
fun BerandaScreen(
    onNavigateKasir: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onNavigateMenu: () -> Unit,
    onNavigatePengeluaran: () -> Unit,
    onNavigateTutupKas: () -> Unit,
    onNavigateLaporan: () -> Unit,
    onNavigatePengaturan: () -> Unit,
    viewModel: BerandaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSummary()
    }

    Scaffold(
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradientBrush())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Selamat Datang,",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SeaTintSoft
                            )
                            Text(
                                text = uiState.name.ifBlank { "Kasir Warung" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        RoleBadge(role = uiState.role)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Omset Penjualan Hari Ini",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaTextDark.copy(alpha = 0.72f)
                                )
                                StatusChipBadge(
                                    text = if (uiState.isDitutup) "Kas Ditutup" else "Kas Terbuka",
                                    isPositive = !uiState.isDitutup
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatRupiah(uiState.totalSales),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OceanBlueDark
                            )
                            HorizontalDivider(color = SeaTintSoft)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${uiState.transactionCount} Transaksi Selesai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaTextDark.copy(alpha = 0.72f)
                                )
                                if (uiState.isPemilik) {
                                    Text(
                                        text = "Pengeluaran: ${CurrencyFormatter.formatRupiah(uiState.totalExpenses)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoralRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatusBanner(errorMessage = uiState.errorMessage)

                Text(
                    text = "Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SeaTextDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BerandaMenuItem(
                        icon = Icons.Default.PointOfSale,
                        title = "Buka Kasir",
                        subtitle = "Catat Transaksi",
                        bgColor = SeaTintSoft,
                        iconTint = MarineTeal,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateKasir
                    )
                    BerandaMenuItem(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "Riwayat Nota",
                        subtitle = "Daftar Transaksi",
                        bgColor = InfoBg,
                        iconTint = InfoBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateRiwayat
                    )
                }

                if (uiState.isPemilik) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BerandaMenuItem(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "Kelola Menu",
                            subtitle = "Daftar & Kategori",
                            bgColor = WarningBg,
                            iconTint = WarningOrange,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateMenu
                        )
                        BerandaMenuItem(
                            icon = Icons.Default.MoneyOff,
                            title = "Pengeluaran",
                            subtitle = "Belanja & Biaya",
                            bgColor = CoralRed.copy(alpha = 0.12f),
                            iconTint = CoralRed,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigatePengeluaran
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BerandaMenuItem(
                            icon = Icons.Default.LockClock,
                            title = "Tutup Kas",
                            subtitle = "Rekap Harian",
                            bgColor = SeaTintSoft,
                            iconTint = OceanBlueDark,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateTutupKas
                        )
                        BerandaMenuItem(
                            icon = Icons.Default.Assessment,
                            title = "Laporan Labarugi",
                            subtitle = "Grafik & Ekspor",
                            bgColor = InfoBg,
                            iconTint = MarineTeal,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateLaporan
                        )
                    }

                    BerandaMenuItem(
                        icon = Icons.Default.Settings,
                        title = "Pengaturan Aplikasi & Staf",
                        subtitle = "Kelola akun kasir, log aktivitas, dan bantuan",
                        bgColor = SeafoamLight,
                        iconTint = SeaTextDark.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigatePengaturan
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BerandaMenuItem(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "Daftar Menu",
                            subtitle = "Cek Ketersediaan",
                            bgColor = WarningBg,
                            iconTint = WarningOrange,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateMenu
                        )
                        BerandaMenuItem(
                            icon = Icons.Default.Settings,
                            title = "Pengaturan",
                            subtitle = "Akun & Bantuan",
                            bgColor = SeafoamLight,
                            iconTint = SeaTextDark.copy(alpha = 0.72f),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigatePengaturan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BerandaMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    bgColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bgColor, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeaTextDark
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
            }
        }
    }
}
