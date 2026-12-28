package com.example.pelayanankasir.view.transaksi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.data.model.SalesTransactionDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.CartItem
import com.example.pelayanankasir.viewmodel.TransaksiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    onBack: () -> Unit,
    onTransactionCreated: (SalesTransactionDto) -> Unit,
    viewModel: TransaksiViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchMenu by remember { mutableStateOf("") }
    var showCheckoutSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAvailableMenus()
    }

    LaunchedEffect(uiState.lastCreatedTransaction) {
        val trx = uiState.lastCreatedTransaction
        if (trx != null) {
            showCheckoutSheet = false
            viewModel.clearMessage()
            onTransactionCreated(trx)
        }
    }

    val filteredMenus = remember(uiState.availableMenus, searchMenu) {
        if (searchMenu.isBlank()) uiState.availableMenus
        else uiState.availableMenus.filter {
            it.name.contains(searchMenu, ignoreCase = true) ||
                    it.categoryName.contains(searchMenu, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Kasir POS",
                subtitle = "${uiState.cart.sumOf { it.quantity }} item di keranjang",
                onBack = onBack
            )
        },
        bottomBar = {
            if (uiState.cart.isNotEmpty()) {
                Surface(
                    shadowElevation = 12.dp,
                    color = SeaCardBg,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Tagihan (${uiState.cart.sumOf { it.quantity }} item)",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaTextDark.copy(alpha = 0.72f)
                            )
                            Text(
                                text = CurrencyFormatter.formatRupiah(uiState.grandTotal),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MarineTeal
                            )
                        }
                        Button(
                            onClick = { showCheckoutSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SandyGold),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null, tint = SeaTextDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bayar", fontWeight = FontWeight.ExtraBold, color = SeaTextDark)
                        }
                    }
                }
            }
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
            StatusBanner(errorMessage = uiState.errorMessage)

            OutlinedTextField(
                value = searchMenu,
                onValueChange = { searchMenu = it },
                placeholder = { Text("Cari menu siap jual...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (filteredMenus.isEmpty()) {
                EmptyDataView(
                    title = "Menu Tersedia Kosong",
                    subtitle = "Pastikan ada menu dengan status 'Tersedia' di daftar menu."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filteredMenus, key = { it.id }) { menu ->
                        val qtyInCart = uiState.cart.find { it.menu.id == menu.id }?.quantity ?: 0
                        PosMenuRow(
                            menu = menu,
                            quantity = qtyInCart,
                            onAdd = { viewModel.addToCart(menu) },
                            onIncrease = { viewModel.updateCartQuantity(menu.id, 1) },
                            onDecrease = { viewModel.updateCartQuantity(menu.id, -1) }
                        )
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            containerColor = SeaCardBg
        ) {
            CheckoutSheetContent(
                cart = uiState.cart,
                serviceType = uiState.serviceType,
                paymentMethod = uiState.paymentMethod,
                discountText = uiState.discountText,
                amountPaidText = uiState.amountPaidText,
                subtotal = uiState.subtotal,
                grandTotal = uiState.grandTotal,
                changeAmount = uiState.changeAmount,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onServiceTypeChange = viewModel::setServiceType,
                onPaymentMethodChange = viewModel::setPaymentMethod,
                onDiscountChange = viewModel::setDiscountText,
                onAmountPaidChange = viewModel::setAmountPaidText,
                onNoteChange = viewModel::updateItemNote,
                onConfirm = viewModel::submitTransaction
            )
        }
    }
}

@Composable
private fun PosMenuRow(
    menu: MenuDto,
    quantity: Int,
    onAdd: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.clickable { onAdd() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FotoMenuThumbnail(
                imagePath = menu.imagePath,
                contentDescription = menu.name,
                size = 54.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(menu.name, fontWeight = FontWeight.Bold, color = SeaTextDark)
                Text(
                    text = menu.categoryName.ifBlank { "Menu" },
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
                Text(
                    text = CurrencyFormatter.formatRupiah(menu.sellingPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MarineTeal
                )
            }

            if (quantity == 0) {
                FilledTonalButton(
                    onClick = onAdd,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SeaTintSoft,
                        contentColor = MarineTeal
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Tambah", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onDecrease,
                        modifier = Modifier
                            .size(34.dp)
                            .background(CoralRed.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = CoralRed, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "$quantity",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = onIncrease,
                        modifier = Modifier
                            .size(34.dp)
                            .background(SeaTintSoft, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MarineTeal, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutSheetContent(
    cart: List<CartItem>,
    serviceType: String,
    paymentMethod: String,
    discountText: String,
    amountPaidText: String,
    subtotal: Double,
    grandTotal: Double,
    changeAmount: Double,
    isLoading: Boolean,
    errorMessage: String?,
    onServiceTypeChange: (String) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    onDiscountChange: (String) -> Unit,
    onAmountPaidChange: (String) -> Unit,
    onNoteChange: (Long, String) -> Unit,
    onConfirm: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                text = "Rincian & Pembayaran",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SeaTextDark
            )
        }

        item {
            StatusBanner(errorMessage = errorMessage)
        }

        items(cart, key = { it.menu.id }) { item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SeafoamLight)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.quantity}x ${item.menu.name}", fontWeight = FontWeight.Bold)
                        Text(
                            CurrencyFormatter.formatRupiah(item.subtotal),
                            fontWeight = FontWeight.Bold,
                            color = MarineTeal
                        )
                    }
                    OutlinedTextField(
                        value = item.note,
                        onValueChange = { onNoteChange(item.menu.id, it) },
                        placeholder = { Text("Catatan (pedas, tanpa sayur, dll)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Text("Jenis Layanan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Makan di Tempat", "Bungkus").forEach { type ->
                    FilterChip(
                        selected = serviceType == type,
                        onClick = { onServiceTypeChange(type) },
                        label = { Text(type) }
                    )
                }
            }
        }

        item {
            Text("Metode Pembayaran", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Tunai", "QRIS", "Transfer")) { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { onPaymentMethodChange(method) },
                        label = { Text(method) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = discountText,
                onValueChange = { onDiscountChange(it.filter { c -> c.isDigit() }) },
                label = { Text("Diskon (Rp) - Opsional") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (paymentMethod == "Tunai") {
            item {
                OutlinedTextField(
                    value = amountPaidText,
                    onValueChange = { onAmountPaidChange(it.filter { c -> c.isDigit() }) },
                    label = { Text("Uang Diterima dari Pelanggan (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SeaTintSoft)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", color = SeaTextDark.copy(alpha = 0.72f))
                        Text(CurrencyFormatter.formatRupiah(subtotal), fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Bayar", fontWeight = FontWeight.Bold, color = OceanBlueDark)
                        Text(
                            CurrencyFormatter.formatRupiah(grandTotal),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = OceanBlueDark
                        )
                    }
                    if (paymentMethod == "Tunai") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kembalian", fontWeight = FontWeight.Bold, color = SandyGold)
                            Text(
                                CurrencyFormatter.formatRupiah(changeAmount),
                                fontWeight = FontWeight.ExtraBold,
                                color = SandyGold
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Text("Simpan & Cetak Struk", fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }
}


