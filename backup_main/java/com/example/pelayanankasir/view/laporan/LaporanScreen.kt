package com.example.pelayanankasir.view.laporan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.util.ExportHelper
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.LaporanViewModel
import com.example.pelayanankasir.viewmodel.PeriodeLaporan

@Composable
fun LaporanScreen(
    onBack: () -> Unit,
    viewModel: LaporanViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val report = uiState.report

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Laporan Keuangan",
                subtitle = "${FormatTanggal.formatIndo(uiState.fromDate)} - ${FormatTanggal.formatIndo(uiState.toDate)}",
                onBack = onBack
            )
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.exportMessage)

            // Filter Periode
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PeriodeLaporan.entries) { item ->
                    FilterChip(
                        selected = uiState.periode == item,
                        onClick = { viewModel.selectPeriode(item) },
                        label = { Text(item.label) }
                    )
                }
            }

            if (uiState.periode == PeriodeLaporan.KUSTOM) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.fromDate,
                        onValueChange = viewModel::onFromDateChange,
                        label = { Text("Dari (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = uiState.toDate,
                        onValueChange = viewModel::onToDateChange,
                        label = { Text("Sampai (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = viewModel::loadReport,
                    colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tampilkan Laporan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MarineTeal)
                }
            } else {
                // Kartu Laba Bersih Utama
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = OceanBlueDark)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Laba Bersih Periode Ini", style = MaterialTheme.typography.labelMedium, color = SeaTintSoft)
                        Text(
                            text = CurrencyFormatter.formatRupiah(report.netProfit),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (report.netProfit >= 0) Color.White else SandyGold.copy(alpha = 0.2f)
                        )
                        Text(
                            text = "Total ${report.transactionCount} transaksi selesai",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaTintSoft
                        )
                    }
                }

                // Rincian Penjualan vs Pengeluaran
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SeaCardBg)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Ringkasan Arus Kas", fontWeight = FontWeight.Bold)
                        HorizontalDivider(color = SeaTintSoft)
                        ReportRow("Total Penjualan", CurrencyFormatter.formatRupiah(report.totalSales), MarineTeal)
                        ReportRow("• Penjualan Tunai", CurrencyFormatter.formatRupiah(report.cashSales))
                        ReportRow("• Penjualan Non-Tunai", CurrencyFormatter.formatRupiah(report.nonCashSales))
                        ReportRow("Total Pengeluaran", CurrencyFormatter.formatRupiah(report.totalExpenses), CoralRed)
                    }
                }

                // Tombol Ekspor PDF & CSV (UC-19)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            ExportHelper.exportLaporanPdf(context, report)
                                .onSuccess { file ->
                                    viewModel.setExportMessage("PDF disimpan: ${file.name}")
                                    ExportHelper.shareFile(context, file, "application/pdf")
                                }
                                .onFailure { viewModel.setExportMessage("Gagal ekspor PDF: ${it.message}") }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralRed),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor PDF", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Button(
                        onClick = {
                            ExportHelper.exportLaporanCsv(context, report)
                                .onSuccess { file ->
                                    viewModel.setExportMessage("CSV disimpan: ${file.name}")
                                    ExportHelper.shareFile(context, file, "text/csv")
                                }
                                .onFailure { viewModel.setExportMessage("Gagal ekspor CSV: ${it.message}") }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InfoBlue),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor CSV", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Menu Terlaris
                if (report.topMenus.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SeaCardBg)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Menu Terlaris", fontWeight = FontWeight.Bold)
                            HorizontalDivider(color = SeaTintSoft)
                            report.topMenus.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${idx + 1}. ${item.menuName} (${item.totalQty}x)")
                                    Text(
                                        CurrencyFormatter.formatRupiah(item.totalRevenue),
                                        fontWeight = FontWeight.Bold,
                                        color = MarineTeal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String, color: Color = SeaTextDark) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = SeaTextDark.copy(alpha = 0.72f))
        Text(value, fontWeight = FontWeight.Bold, color = color)
    }
}

