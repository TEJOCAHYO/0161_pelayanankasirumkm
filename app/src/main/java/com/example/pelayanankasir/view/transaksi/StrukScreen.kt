package com.example.pelayanankasir.view.transaksi

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.TransaksiViewModel

@Composable
fun StrukScreen(
    transactionId: Long,
    isPemilik: Boolean,
    onBack: () -> Unit,
    viewModel: TransaksiViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }

    LaunchedEffect(transactionId) {
        if (transactionId > 0L) {
            viewModel.loadTransactionDetail(transactionId)
        }
    }

    val trx = uiState.selectedTransaction

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Struk Pembayaran",
                subtitle = trx?.transactionNumber ?: "",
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

            if (trx == null) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MarineTeal)
                }
            } else {
                val isSelesai = trx.status.equals("Selesai", ignoreCase = true)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = trx.transactionNumber,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            StatusChipBadge(text = trx.status, isPositive = isSelesai)
                        }

                        Text(
                            text = "Tanggal: ${FormatTanggal.formatIndo(trx.transactionDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaTextDark.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "Kasir: ${trx.cashierName ?: "-"} | ${trx.serviceType} (${trx.paymentMethod})",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaTextDark.copy(alpha = 0.72f)
                        )

                        if (!trx.cancelReason.isNullOrBlank()) {
                            Text(
                                text = "Alasan Batal: ${trx.cancelReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoralRed,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(color = SeaTintSoft)

                        Text("Item Pesanan", fontWeight = FontWeight.Bold)
                        trx.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.quantity}x ${item.menuName}", fontWeight = FontWeight.Medium)
                                    if (!item.note.isNullOrBlank()) {
                                        Text(
                                            text = "Catatan: ${item.note}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaTextDark.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                                Text(
                                    text = CurrencyFormatter.formatRupiah(item.subtotal),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        HorizontalDivider(color = SeaTintSoft)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = SeaTextDark.copy(alpha = 0.72f))
                            Text(CurrencyFormatter.formatRupiah(trx.subtotal))
                        }
                        if (trx.discount > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Diskon", color = CoralRed)
                                Text("- ${CurrencyFormatter.formatRupiah(trx.discount)}", color = CoralRed)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Tagihan", fontWeight = FontWeight.Bold)
                            Text(
                                CurrencyFormatter.formatRupiah(trx.grandTotal),
                                fontWeight = FontWeight.ExtraBold,
                                color = MarineTeal
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Uang Diterima", color = SeaTextDark.copy(alpha = 0.72f))
                            Text(CurrencyFormatter.formatRupiah(trx.amountPaid))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kembalian", color = SeaTextDark.copy(alpha = 0.72f))
                            Text(CurrencyFormatter.formatRupiah(trx.changeAmount), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // UC-15: Hanya Pemilik yang dapat membatalkan transaksi selesai
                if (isPemilik && isSelesai) {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Batalkan Transaksi (Otoritas Pemilik)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCancelDialog && trx != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Batalkan Transaksi?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan alasan pembatalan nota ${trx.transactionNumber} (wajib tercatat di log aktivitas):")
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text("Alasan Pembatalan *") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelTransaction(trx.id, cancelReason)
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                ) {
                    Text("Konfirmasi Batal", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Tutup") }
            }
        )
    }
}

