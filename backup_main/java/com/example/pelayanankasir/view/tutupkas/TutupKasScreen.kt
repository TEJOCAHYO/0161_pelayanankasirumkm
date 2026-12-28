package com.example.pelayanankasir.view.tutupkas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.TutupKasViewModel

@Composable
fun TutupKasScreen(
    isPemilik: Boolean,
    onBack: () -> Unit,
    viewModel: TutupKasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showReopenDialog by remember { mutableStateOf(false) }
    var reopenReason by remember { mutableStateOf("") }

    val recap = uiState.recap
    val isClosed = recap.isDitutup
    val diff = if (isClosed && recap.difference != null) recap.difference else uiState.difference

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Rekap & Tutup Kas Harian",
                subtitle = FormatTanggal.formatIndo(uiState.selectedDate),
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
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)

            // Kartu Ringkasan Sistem
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Status Kas Harian", fontWeight = FontWeight.Bold)
                        StatusChipBadge(
                            text = if (isClosed) "DITUTUP" else "TERBUKA",
                            isPositive = !isClosed
                        )
                    }
                    HorizontalDivider(color = SeaTintSoft)
                    RecapRow("Total Penjualan (${recap.transactionCount}x)", CurrencyFormatter.formatRupiah(recap.totalSales), MarineTeal)
                    RecapRow("• Penjualan Tunai", CurrencyFormatter.formatRupiah(recap.cashSales))
                    RecapRow("• Penjualan Non-Tunai", CurrencyFormatter.formatRupiah(recap.nonCashSales))
                    RecapRow("Total Pengeluaran Kas", "- ${CurrencyFormatter.formatRupiah(recap.cashExpenses)}", CoralRed)
                    HorizontalDivider(color = SeaTintSoft)
                    RecapRow(
                        "Saldo Kas Seharusnya",
                        CurrencyFormatter.formatRupiah(
                            if (isClosed && recap.expectedCash > 0) recap.expectedCash
                            else uiState.calculatedExpectedCash
                        ),
                        OceanBlueDark,
                        bold = true
                    )
                }
            }

            // Form Input Uang Fisik
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SeaCardBg)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Perhitungan Uang Laci Kasir", fontWeight = FontWeight.Bold, color = SeaTextDark)

                    OutlinedTextField(
                        value = uiState.openingCashText,
                        onValueChange = { viewModel.onOpeningCashChange(it.filter { c -> c.isDigit() }) },
                        enabled = !isClosed,
                        label = { Text("Modal Kas Awal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.actualCashText,
                        onValueChange = { viewModel.onActualCashChange(it.filter { c -> c.isDigit() }) },
                        enabled = !isClosed,
                        label = { Text("Uang Fisik Aktual di Laci (Rp) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Indikator Selisih Kas Real-Time
                    val diffColor = when {
                        diff == 0.0 -> SuccessGreen
                        diff > 0.0 -> InfoBlue
                        else -> CoralRed
                    }
                    val diffLabel = when {
                        diff == 0.0 -> "Pas / Seimbang"
                        diff > 0.0 -> "Lebih (+${CurrencyFormatter.formatRupiah(diff)})"
                        else -> "Kurang (${CurrencyFormatter.formatRupiah(diff)})"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SeafoamLight
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Selisih Kas:", fontWeight = FontWeight.SemiBold)
                            Text(diffLabel, fontWeight = FontWeight.ExtraBold, color = diffColor)
                        }
                    }

                    OutlinedTextField(
                        value = uiState.notesText,
                        onValueChange = viewModel::onNotesChange,
                        enabled = !isClosed,
                        label = { Text("Catatan Tutup Kas (Opsional)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isClosed) {
                        Button(
                            onClick = viewModel::submitTutupKas,
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Simpan & Tutup Kas Hari Ini", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else if (isPemilik) {
                        OutlinedButton(
                            onClick = {
                                reopenReason = ""
                                showReopenDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Buka Kembali Kas (Otoritas Pemilik)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showReopenDialog) {
        AlertDialog(
            onDismissRequest = { showReopenDialog = false },
            title = { Text("Buka Kembali Kas?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan alasan pembukaan kembali kas tanggal ${uiState.selectedDate}:")
                    OutlinedTextField(
                        value = reopenReason,
                        onValueChange = { reopenReason = it },
                        label = { Text("Alasan Pembukaan Kembali *") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reopenKas(reopenReason)
                        showReopenDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningOrange)
                ) {
                    Text("Buka Kas", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReopenDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun RecapRow(
    label: String,
    value: String,
    valueColor: Color = SeaTextDark,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = SeaTextDark.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

