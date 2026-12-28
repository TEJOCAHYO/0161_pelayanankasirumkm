package com.example.pelayanankasir.view.menu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.MenuCategoryDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.MenuViewModel

@Composable
fun KategoriMenuScreen(
    onBack: () -> Unit,
    viewModel: MenuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<MenuCategoryDto?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Kategori Menu",
                subtitle = "Kelompok makanan & minuman",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null
                    nameInput = ""
                    descInput = ""
                    showDialog = true
                },
                containerColor = MarineTeal,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
            }
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)

            if (uiState.categories.isEmpty()) {
                EmptyDataView(
                    title = "Belum Ada Kategori Menu",
                    subtitle = "Contoh: Makanan Berat, Lauk Pauk, Minuman Dingin, Gorengan."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.categories, key = { it.id }) { cat ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SeaCardBg)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, fontWeight = FontWeight.Bold, color = SeaTextDark)
                                    if (!cat.description.isNullOrBlank()) {
                                        Text(cat.description, style = MaterialTheme.typography.bodySmall, color = SeaTextDark.copy(alpha = 0.72f))
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingCategory = cat
                                        nameInput = cat.name
                                        descInput = cat.description ?: ""
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = InfoBlue)
                                    }
                                    IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = CoralRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingCategory == null) "Kategori Baru" else "Ubah Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nama Kategori *") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text("Deskripsi (Opsional)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCategory(editingCategory?.id, nameInput, descInput)
                        showDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MarineTeal)
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}

