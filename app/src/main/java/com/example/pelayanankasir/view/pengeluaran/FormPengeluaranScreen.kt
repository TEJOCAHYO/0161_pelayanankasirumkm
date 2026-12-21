package com.example.pelayanankasir.view.pengeluaran

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.FormatTanggal
import com.example.pelayanankasir.util.FotoMenuHelper
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.PengeluaranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPengeluaranScreen(
    onBack: () -> Unit,
    viewModel: PengeluaranViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedCategoryId by remember { mutableLongStateOf(0L) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var showAddCategoryInput by remember { mutableStateOf(false) }
    var pendingCategoryName by remember { mutableStateOf<String?>(null) }

    val presetCategories = remember {
        listOf("Bahan Baku", "Gas & Listrik", "Kemasan", "Kebersihan", "Operasional", "Lainnya")
    }

    var expenseDate by remember { mutableStateOf(FormatTanggal.todayIso()) }
    var amount by remember { mutableStateOf("") }
    var fundingSource by remember { mutableStateOf("KAS_TUNAI") }
    var description by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var localReceiptPath by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            localReceiptPath = FotoMenuHelper.simpanGambarKeLokal(context, uri, "nota_keluar")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    LaunchedEffect(uiState.categories) {
        val pending = pendingCategoryName
        if (pending != null) {
            val matched = uiState.categories.find { it.name.equals(pending, ignoreCase = true) }
            if (matched != null) {
                selectedCategoryId = matched.id
                pendingCategoryName = null
                showCategorySheet = false
            }
        } else if (selectedCategoryId == 0L && uiState.categories.isNotEmpty()) {
            selectedCategoryId = uiState.categories.first().id
        }
    }

    LaunchedEffect(uiState.isSaveSuccess) {
        if (uiState.isSaveSuccess) {
            viewModel.clearMessage()
            onBack()
        }
    }

    val categoryLabel = uiState.categories.find { it.id == selectedCategoryId }?.name
        ?: "Pilih Kategori"

    val combinedCategories = remember(uiState.categories) {
        val fromDb = uiState.categories.map { it.name to it.id }
        val extraPresets = presetCategories
            .filter { preset -> uiState.categories.none { it.name.equals(preset, ignoreCase = true) } }
            .map { it to null }
        fromDb + extraPresets
    }

  