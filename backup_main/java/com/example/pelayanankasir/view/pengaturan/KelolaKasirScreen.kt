package com.example.pelayanankasir.view.pengaturan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengaturanViewModel

@Composable
fun KelolaKasirScreen(
    onBack: () -> Unit,
    viewModel: PengaturanViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadKasirUsers()
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Kelola Akun Kasir",
                subtitle = "Daftar pengguna warung",
                onBack = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    name = ""
                    username = ""
                    password = ""
                    showAddDialog = true
                },
                containerColor = MarineTeal,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Tambah Kasir") }
            )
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

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.users, key = { it.id }) { user ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SeaCardBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(user.name, fontWeight = FontWeight.Bold)
                                    RoleBadge(role = user.role)
                                }
                                Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = SeaTextDark.copy(alpha = 0.72f))
                            }
                            if (!user.role.equals("Pemilik", ignoreCase = true)) {
                                Switch(
                                    checked = user.isActive,
                                    onCheckedChange = { viewModel.toggleUserStatus(user) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var localError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Buat Akun Kasir Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            localError = null
                        },
                        singleLine = true,
                        label = { Text("Nama Kasir *") }
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            localError = null
                        },
                        singleLine = true,
                        label = { Text("Username *") }
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                        },
                        singleLine = true,
                        label = { Text("Password (min. 8) *") },
                        visualTransformation = PasswordVisualTransformation()
                    )
                    if (localError != null) {
                        Text(
                            text = localError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = name.trim()
                        val cleanUsername = username.trim()
                        if (cleanName.isBlank() || cleanUsername.isBlank() || password.length < 8) {
                            localError = "Nama, username, dan password (min. 8 karakter) wajib diisi"
                        } else {
                            viewModel.clearMessage()
                            viewModel.createKasir(cleanName, cleanUsername, password)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MarineTeal)
                ) {
                    Text("Simpan Kasir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Batal") }
            }
        )
    }
}