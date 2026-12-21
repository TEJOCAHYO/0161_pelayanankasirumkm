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

    