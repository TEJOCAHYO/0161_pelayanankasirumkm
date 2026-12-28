package com.example.pelayanankasir.view.menu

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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoCamera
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
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.ui.theme.*
import com.example.pelayanankasir.util.FotoMenuHelper
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormMenuScreen(
    existingMenu: MenuDto? = null,
    onBack: () -> Unit,
    viewModel: MenuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var name by remember { mutableStateOf(existingMenu?.name ?: "") }
    var description by remember { mutableStateOf(existingMenu?.description ?: "") }
    var sellingPrice by remember {
        mutableStateOf(existingMenu?.sellingPrice?.toLong()?.toString() ?: "")
    }
    var costPrice by remember {
        mutableStateOf(existingMenu?.costPrice?.toLong()?.toString() ?: "")
    }
    var selectedCategoryId by remember { mutableLongStateOf(existingMenu?.categoryId ?: 0L) }
    var availability by remember {
        mutableStateOf(
            if (existingMenu != null && !existingMenu.isTersedia) "habis" else "tersedia"
        )
    }
    var localImagePath by remember { mutableStateOf(existingMenu?.imagePath) }

    var showCategorySheet by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var showAddCategoryInput by remember { mutableStateOf(false) }
    var pendingCategoryName by remember { mutableStateOf<String?>(null) }
    var isSavingMenu by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            localImagePath = FotoMenuHelper.simpanGambarKeLokal(context, uri, "menu")
        }
    }

    val presetCategories = remember {
        listOf("Makanan", "Minuman", "Snack", "Gorengan", "Lauk Pauk", "Lainnya")
    }

    LaunchedEffect(Unit) {
        viewModel.clearMessage()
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
                viewModel.clearMessage()
            }
        } else if (selectedCategoryId == 0L && uiState.categories.isNotEmpty()) {
            selectedCategoryId = uiState.categories.first().id
        }
    }

    LaunchedEffect(uiState.isSaveSuccess) {
        if (uiState.isSaveSuccess) {
            if (isSavingMenu) {
                isSavingMenu = false
                viewModel.clearMessage()
                onBack()
            } else {
                viewModel.clearMessage()
            }
        }
    }

    val selectedCategoryName = uiState.categories.find { it.id == selectedCategoryId }?.name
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
                title = if (existingMenu == null) "Tambah Menu Baru" else "Ubah Data Menu",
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

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SeaCardBg),
                border = BorderStroke(1.dp, SeaTintSoft)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FotoMenuThumbnail(
                        imagePath = localImagePath,
                        contentDescription = "Foto Menu",
                        size = 76.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Foto Makanan / Minuman",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = SeaTextDark
                        )
                        Text(
                            text = if (localImagePath.isNullOrBlank())
                                "Tambahkan foto agar menu mudah dikenali kasir."
                            else
                                "Foto menu siap ditampilkan di kasir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaTextDark.copy(alpha = 0.72f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { imagePicker.launch("image/*") },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = SeaTintSoft,
                                    contentColor = MarineTeal
                                )
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (localImagePath.isNullOrBlank()) "Pilih Foto" else "Ganti Foto",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!localImagePath.isNullOrBlank()) {
                                IconButton(onClick = { localImagePath = null }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Foto", tint = CoralRed)
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.clearMessage()
                        showCategorySheet = true
                    }
            ) {
                OutlinedTextField(
                    value = selectedCategoryName,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Kategori Menu *") },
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
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Makanan / Minuman *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sellingPrice,
                onValueChange = { sellingPrice = it.filter { c -> c.isDigit() } },
                label = { Text("Harga Jual (Rp) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = costPrice,
                onValueChange = { costPrice = it.filter { c -> c.isDigit() } },
                label = { Text("Harga Modal (Opsional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi Singkat (Opsional)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Ketersediaan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = availability == "tersedia",
                    onClick = { availability = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = availability == "habis",
                    onClick = { availability = "habis" },
                    label = { Text("Habis") }
                )
            }

            Button(
                onClick = {
                    isSavingMenu = true
                    viewModel.saveMenu(
                        id = existingMenu?.id,
                        categoryId = selectedCategoryId,
                        name = name,
                        description = description,
                        sellingPriceText = sellingPrice,
                        costPriceText = costPrice,
                        availability = availability,
                        imagePath = localImagePath
                    )
                },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MarineTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Simpan Menu", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }

    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = {
                pendingCategoryName = null
                showCategorySheet = false
            },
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
                        text = "Pilih Kategori Menu",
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

                StatusBanner(errorMessage = uiState.errorMessage, successMessage = null)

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
                                    isSavingMenu = false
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
                                    isSavingMenu = false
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

