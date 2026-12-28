package com.example.pelayanankasir.view.pengaturan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengaturanViewModel

@Composable
fun KelolaKasirScreen(
    onBack: () -> Unit,
    viewModel: PengaturanViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<UserDto?>(null) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    val shown = uiState.users.filter {
        it.name.contains(query.trim(), true) || it.username.contains(query.trim(), true)
    }

    fun openForm(user: UserDto?) {
        viewModel.clearMessage()
        editing = user
        name = user?.name ?: ""
        username = user?.username ?: ""
        password = ""
        error = ""
        showDialog = true
    }

    LaunchedEffect(Unit) { viewModel.loadKasirUsers() }

    Scaffold(
        topBar = { KasirTopBar(title = "Kelola Akun Kasir", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openForm(null) },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Tambah Kasir") }
            )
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
                placeholder = { Text("Cari nama atau username...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(shown, key = { it.id }) { user ->
                    Card(colors = CardDefaults.cardColors(containerColor = SeaCardBg)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, color = SeaTextDark)
                                Text("@${user.username}", style = MaterialTheme.typography.bodySmall)
                                RoleBadge(role = user.role)
                            }
                            if (!user.isPemilik) {
                                IconButton(onClick = { openForm(user) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = InfoBlue)
                                }
                                Switch(checked = user.isActive, onCheckedChange = { viewModel.toggleUserStatus(user) })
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
            title = { Text(if (editing == null) "Kasir Baru" else "Ubah Kasir") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama *") })
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        enabled = editing == null,
                        label = { Text("Username *") }
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (editing == null) "Password (min. 8) *" else "Password baru (opsional)") },
                        visualTransformation = PasswordVisualTransformation()
                    )
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val user = editing
                    val passwordOk = password.length >= 8 || (user != null && password.isEmpty())
                    if (name.isBlank() || username.isBlank() || !passwordOk) {
                        error = "Lengkapi data, password minimal 8 karakter"
                    } else {
                        if (user == null) viewModel.createKasir(name, username, password)
                        else viewModel.updateKasir(user.id, name, password)
                        showDialog = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}