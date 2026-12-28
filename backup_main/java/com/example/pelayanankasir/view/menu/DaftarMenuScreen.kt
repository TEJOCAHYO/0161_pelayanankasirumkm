package com.example.pelayanankasir.view.menu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.CurrencyFormatter
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.MenuViewModel

@Composable
fun DaftarMenuScreen(
    isPemilik: Boolean,
    onBack: () -> Unit,
    onNavigateTambahMenu: () -> Unit,
    onNavigateEditMenu: (MenuDto) -> Unit,
    onNavigateKategoriMenu: () -> Unit,
    viewModel: MenuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var menuToDelete by remember { mutableStateOf<MenuDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Daftar Menu Warung",
                subtitle = "${uiState.menus.size} menu terdaftar",
                onBack = onBack,
                actions = {
                    if (isPemilik) {
                        IconButton(onClick = onNavigateKategoriMenu) {
                            Icon(Icons.Default.Category, contentDescription = "Kategori Menu")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isPemilik) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateTambahMenu,
                    containerColor = MarineTeal,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Menu Baru", fontWeight = FontWeight.Bold) }
                )
            }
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
            StatusBanner(
                errorMessage = uiState.errorMessage,
                successMessage = uiState.actionMessage
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchChange(it) },
                placeholder = { Text("Cari nama makanan atau minuman...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Chip Filter Kategori
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategoryId == null,
                        onClick = { viewModel.onFilterCategory(null) },
                        label = { Text("Semua") }
                    )
                }
                items(uiState.categories) { cat ->
                    FilterChip(
                        selected = uiState.selectedCategoryId == cat.id,
                        onClick = { viewModel.onFilterCategory(cat.id) },
                        label = { Text(cat.name) }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MarineTeal)
                }
            } else if (uiState.menus.isEmpty()) {
                EmptyDataView(
                    title = "Belum Ada Menu",
                    subtitle = "Tambahkan kategori dan menu warung agar kasir dapat mencatat penjualan."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(uiState.menus, key = { it.id }) { menu ->
                        MenuCardItem(
                            menu = menu,
                            isPemilik = isPemilik,
                            onEdit = { onNavigateEditMenu(menu) },
                            onDelete = { menuToDelete = menu }
                        )
                    }
                }
            }
        }
    }

    if (menuToDelete != null) {
        AlertDialog(
            onDismissRequest = { menuToDelete = null },
            title = { Text("Nonaktifkan Menu?") },
            text = { Text("Menu '${menuToDelete?.name}' akan dinonaktifkan dari daftar kasir.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        menuToDelete?.let { viewModel.deleteMenu(it.id) }
                        menuToDelete = null
                    }
                ) {
                    Text("Ya, Nonaktifkan", color = CoralRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { menuToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun MenuCardItem(
    menu: MenuDto,
    isPemilik: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SeaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FotoMenuThumbnail(
                imagePath = menu.imagePath,
                contentDescription = menu.name,
                size = 60.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = menu.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SeaTextDark
                    )
                }
                Text(
                    text = menu.categoryName.ifBlank { "Kategori Umum" },
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = CurrencyFormatter.formatRupiah(menu.sellingPrice),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MarineTeal
                    )
                    StatusChipBadge(
                        text = if (menu.isTersedia) "Tersedia" else "Habis",
                        isPositive = menu.isTersedia
                    )
                }
            }

            if (isPemilik) {
                Column {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = InfoBlue)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = CoralRed)
                    }
                }
            }
        }
    }
}

