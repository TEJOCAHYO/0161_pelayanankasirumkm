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

    Scaffold(
        topBar = {
            KasirTopBar(
                title = "Catat Pengeluaran",
                subtitle = "Input belanja operasional & bukti nota",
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatusBanner(errorMessage = uiState.errorMessage, successMessage = uiState.actionMessage)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCategorySheet = true }
            ) {
                OutlinedTextField(
                    value = categoryLabel,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Kategori Pengeluaran *") },
                    leadingIcon = {
                        Icon(Icons.Default.Category, contentDescription = null, tint = MarineTeal)
                    },
                    trailingIcon = {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = SeaTextDark.copy(alpha = 0.72f))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = SeaTextDark,
                        disabledBorderColor = SeaTintSoft,
                        disabledLabelColor = SeaTextDark.copy(alpha = 0.72f),
                        disabledContainerColor = SeaCardBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = expenseDate,
                onValueChange = { expenseDate = it },
                label = { Text("Tanggal Pengeluaran (YYYY-MM-DD) *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() } },
                label = { Text("Nominal Pengeluaran (Rp) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Sumber Dana", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("KAS_TUNAI" to "Kas Tunai", "NON_KAS" to "Non-Kas").forEach { (value, label) ->
                    FilterChip(
                        selected = fundingSource == value,
                        onClick = { fundingSource = value },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Keterangan / Nama Barang Belanja *") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = supplier,
                onValueChange = { supplier = it },
                label = { Text("Nama Pemasok / Toko (Opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (localReceiptPath == null) "Lampirkan Foto Nota (Opsional)"
                    else "Ganti Foto Nota Terlampir"
                )
            }

            if (localReceiptPath != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FotoMenuThumbnail(
                        imagePath = localReceiptPath,
                        contentDescription = "Pratinjau Nota",
                        size = 72.dp
                    )
                    Text(
                        text = "Foto nota berhasil disimpan ke penyimpanan lokal aplikasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.saveExpense(
                        id = null,
                        categoryId = selectedCategoryId,
                        expenseDate = expenseDate,
                        amountText = amount,
                        fundingSource = fundingSource,
                        description = description,
                        supplier = supplier,
                        receiptFilePath = localReceiptPath
                    )
                },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Simpan Pengeluaran", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }

    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            containerColor = SeaCardBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pilih Kategori Pengeluaran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = SeaTextDark
                    )
                    TextButton(onClick = { showAddCategoryInput = !showAddCategoryInput }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah Baru", fontWeight = FontWeight.Bold)
                    }
                }

                if (uiState.isLoading) {
                    LinearProgressIndicator(
                        color = MarineTeal,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (showAddCategoryInput) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = { Text("Nama kategori kustom...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val trimmed = newCategoryName.trim()
                                if (trimmed.isNotEmpty()) {
                                    pendingCategoryName = trimmed
                                    viewModel.saveCategory(null, trimmed, null)
                                    newCategoryName = ""
                                    showAddCategoryInput = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 340.dp)
                ) {
                    items(combinedCategories) { (catName, catId) ->
                        val isSelected = catId != null && catId == selectedCategoryId
                        Card(
                            onClick = {
                                if (catId != null) {
                                    selectedCategoryId = catId
                                    showCategorySheet = false
                                } else {
                                    pendingCategoryName = catName
                                    viewModel.saveCategory(null, catName, null)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SeaTintSoft else SeafoamLight
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) MarineTeal else SeaTintSoft
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = catName,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OceanBlueDark else SeaTextDark
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MarineTeal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

