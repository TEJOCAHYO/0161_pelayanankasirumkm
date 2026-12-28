package com.example.pelayanankasir.view.transaksi

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.SalesTransactionDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.TransaksiViewModel

@Composable
fun RiwayatTransaksiScreen(
    onBack: () -> Unit,
    onSelectTransaction: (Long) -> Unit,
    viewModel: TransaksiViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Riwayat Transaksi",
                subtitle = "${uiState.transactions.size} nota tercatat",
                onBack = onBack
            )
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage)

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchTransactions,
                placeholder = { Text("Cari nomor nota / nama kasir...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.filterPayment == null,
                        onClick = { viewModel.onFilterPayment(null) },
                        label = { Text("Semua Bayar") }
                    )
                }
                items(listOf("Tunai", "QRIS", "Transfer")) { method ->
                    FilterChip(
                        selected = uiState.filterPayment == method,
                        onClick = { viewModel.onFilterPayment(method) },
                        label = { Text(method) }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MarineTeal)
                }
            } else if (uiState.transactions.isEmpty()) {
                EmptyDataView(
                    title = "Belum Ada Riwayat Transaksi",
                    subtitle = "Transaksi yang disimpan dari kasir akan tampil di halaman ini."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.transactions, key = { it.id }) { trx ->
                        TransactionCardItem(trx = trx, onClick = { onSelectTransaction(trx.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionCardItem(
    trx: SalesTransactionDto,
    onClick: () -> Unit
) {
    val isSelesai = trx.status.equals("Selesai", ignoreCase = true)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trx.transactionNumber.ifBlank { "TRX-#${trx.id}" },
                    fontWeight = FontWeight.ExtraBold,
                    color = SeaTextDark
                )
                StatusChipBadge(text = trx.status, isPositive = isSelesai)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${FormatTanggal.formatIndo(trx.transactionDate)} •${trx.serviceType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
                Text(
                    text = trx.paymentMethod,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InfoBlue
                )
            }

            HorizontalDivider(color = SeaTintSoft)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kasir: ${trx.cashierName ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.5f)
                )
                Text(
                    text = CurrencyFormatter.formatRupiah(trx.grandTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelesai) MarineTeal else SeaTextDark.copy(alpha = 0.5f)
                )
            }
        }
    }
}

