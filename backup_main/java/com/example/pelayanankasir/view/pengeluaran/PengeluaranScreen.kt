package com.example.pelayanankasir.view.pengeluaran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.ExpenseDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengeluaranViewModel

@Composable
fun PengeluaranScreen(
    isPemilik: Boolean,
    onBack: () -> Unit,
    onNavigateTambahPengeluaran: () -> Unit,
    onNavigateKategoriPengeluaran: () -> Unit,
    viewModel: PengeluaranViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var expenseToCancel by remember { mutableStateOf<ExpenseDto?>(null) }
    var cancelReason by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    val activeExpenses = remember(uiState.expenses) {
        uiState.expenses.filter { it.status.equals("Aktif", ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Pengeluaran Warung",
                subtitle = "Belanja bahan & biaya operasional",
                onBack = onBack,
                actions = {
                    if (isPemilik) {
                        IconButton(onClick = onNavigateKategoriPengeluaran) {
                            Icon(Icons.Default.Category, contentDescription = "Kategori Pengeluaran")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateTambahPengeluaran,
                containerColor = MarineTeal,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Catat Keluar", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KartuRingkasanPengeluaran(
                totalPengeluaran = activeExpenses.sumOf { it.amount },
                jumlahCatatan = activeExpenses.size
            )

            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari deskripsi / pemasok / nomor...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MarineTeal)
                }
            } else if (uiState.expenses.isEmpty()) {
                EmptyDataView(
                    title = "Belum Ada Catatan Pengeluaran",
                    subtitle = "Catat pembelian bahan baku, gas, listrik, atau biaya operasional harian."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(uiState.expenses, key = { it.id }) { exp ->
                        ExpenseCardItem(
                            expense = exp,
                            isPemilik = isPemilik,
                            onRequestCancel = {
                                expenseToCancel = exp
                                cancelReason = ""
                            }
                        )
                    }
                }
            }
        }
    }

    if (expenseToCancel != null) {
        AlertDialog(
            onDismissRequest = { expenseToCancel = null },
            title = { Text("Batalkan Pengeluaran?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan alasan pembatalan catatan ${expenseToCancel?.expenseNumber}:")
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
                        expenseToCancel?.let { viewModel.cancelExpense(it.id, cancelReason) }
                        expenseToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                ) {
                    Text("Batalkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToCancel = null }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun ExpenseCardItem(
    expense: ExpenseDto,
    isPemilik: Boolean,
    onRequestCancel: () -> Unit
) {
    val isAktif = expense.status.equals("Aktif", ignoreCase = true)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!expense.receiptFilePath.isNullOrBlank()) {
                FotoMenuThumbnail(
                    imagePath = expense.receiptFilePath,
                    contentDescription = "Bukti Nota",
                    size = 54.dp
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = expense.description,
                        fontWeight = FontWeight.Bold,
                        color = SeaTextDark,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChipBadge(text = expense.status, isPositive = isAktif)
                }
                Text(
                    text = "${expense.categoryName ?: "Umum"} • Sumber: ${expense.fundingSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
                Text(
                    text = "${FormatTanggal.formatIndo(expense.expenseDate)} • Oleh: ${expense.userName ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.5f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CurrencyFormatter.formatRupiah(expense.amount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isAktif) CoralRed else SeaTextDark.copy(alpha = 0.5f)
                    )
                    if (isPemilik && isAktif) {
                        TextButton(onClick = onRequestCancel) {
                            Text("Batalkan", color = CoralRed, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

