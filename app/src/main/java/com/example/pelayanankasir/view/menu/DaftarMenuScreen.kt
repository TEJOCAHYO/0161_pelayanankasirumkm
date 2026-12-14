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
               