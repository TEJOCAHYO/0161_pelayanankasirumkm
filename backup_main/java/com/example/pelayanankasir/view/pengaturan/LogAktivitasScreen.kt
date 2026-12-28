package com.example.pelayanankasir.view.pengaturan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengaturanViewModel

@Composable
fun LogAktivitasScreen(
    onBack: () -> Unit,
    viewModel: PengaturanViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadActivityLogs()
    }

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Log Aktivitas Penting",
                subtitle = "Riwayat pembatalan & pembukaan kas",
                onBack = onBack
            )
        },
        containerColor = SeafoamLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage)

            if (uiState.activityLogs.isEmpty()) {
                EmptyDataView(
                    title = "Belum Ada Catatan Aktivitas",
                    subtitle = "Setiap pembatalan transaksi, pengeluaran, atau buka kembali kas akan tercatat di sini."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.activityLogs, key = { it.id }) { log ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SeaCardBg)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${log.actionType} • ${log.entityName} #${log.entityId}",
                                    fontWeight = FontWeight.Bold,
                                    color = OceanBlueDark
                                )
                                Text(log.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Oleh: ${log.userName ?: "-"} | ${log.createdAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaTextDark.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

