package com.example.pelayanankasir.view.pengaturan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengaturanViewModel

@Composable
fun PengaturanScreen(
    onBack: () -> Unit,
    onNavigateKelolaKasir: () -> Unit,
    onNavigateLogAktivitas: () -> Unit,
    onNavigateBantuan: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: PengaturanViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Pengaturan",
                subtitle = "Kelola akun & aplikasi",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)

            // Info Pengguna / Profil
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MarineTeal
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentUser?.name ?: "Pengguna Kasir",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            currentUser?.role?.let { role ->
                                RoleBadge(role = role)
                            }
                        }
                        Text(
                            text = "@${currentUser?.username ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaTextDark.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Daftar Menu Pengaturan
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    val isPemilik = currentUser?.isPemilik == true
                    if (isPemilik) {
                        PengaturanItem(
                            icon = Icons.Default.People,
                            title = "Kelola Akun Kasir",
                            subtitle = "Tambah & nonaktifkan akun staf kasir",
                            onClick = onNavigateKelolaKasir
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PengaturanItem(
                            icon = Icons.Default.History,
                            title = "Log Aktivitas Penting",
                            subtitle = "Riwayat pembatalan & operasional",
                            onClick = onNavigateLogAktivitas
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }

                    PengaturanItem(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Bantuan & Panduan",
                        subtitle = "Petunjuk penggunaan aplikasi warung",
                        onClick = onNavigateBantuan
                    )
                }
            }

            // Tombol Logout
            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Aplikasi", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PengaturanItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MarineTeal
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SeaTextDark
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SeaTextDark.copy(alpha = 0.72f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = SeaTextDark.copy(alpha = 0.5f)
            )
        }
    }
}

