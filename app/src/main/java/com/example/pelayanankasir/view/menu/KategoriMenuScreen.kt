package com.example.pelayanankasir.view.menu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    var editing by remember { mutableStateOf<MenuCategoryDto?>(null) }
    var deleting by remember { mutableStateOf<MenuCategoryDto?>(null) }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    val shown = uiState.categories.filter { it.name.contains(query.trim(), ignoreCase = true) }

    fun openForm(category: MenuCategoryDto?) {
        viewModel.clearMessage()
        editing = category
        name = category?.name ?: ""
        desc = category?.description ?: ""
        showDialog = true
    }

    LaunchedEffect(Unit) { viewModel.loadCategories() }

    Scaffold(
        topBar = { KasirTopBar(title = "Kategori Menu", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { openForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
            }
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari kategori...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (shown.isEmpty()) {
                EmptyDataView(title = "Kategori Tidak Ada", subtitle = "Tambah kategori atau ubah pencarian.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shown, key = { it.id }) { cat ->
                        Card(colors = CardDefaults.cardColors(containerColor = SeaCardBg)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, color = SeaTextDark)
                                    Text(cat.description.orEmpty(), style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { openForm(cat) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = InfoBlue)
                                }
                                IconButton(onClick = { viewModel.clearMessage(); deleting = cat }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = CoralRed)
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
            title = { Text(if (editing == null) "Kategori Baru" else "Ubah Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori *") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveCategory(editing?.id, name, desc)
                    showDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }

    deleting?.let { cat ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Hapus Kategori?") },
            text = { Text("Kategori '${cat.name}' akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategory(cat.id)
                    deleting = null
                }) { Text("Hapus", color = CoralRed) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Batal") } }
        )
    }
}