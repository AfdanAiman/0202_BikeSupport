package com.example.bikesupport.ui.admin.category

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSearchField
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.KeyValuePair
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.util.UiState

/**
 * Layar Kelola Kategori Produk Admin (memenuhi REQ-CAT-01 s.d. REQ-CAT-04).
 *
 * Cara kerja & alur MVVM:
 * - Mengamati `categoriesState` (daftar kategori), `actionState` (hasil Tambah/Ubah/Hapus),
 *   dan `searchQuery` (dengan debounce 400ms di `CategoryViewModel`).
 * - Menangani operasi CRUDS lengkap termasuk atribut dinamis `extra_attributes` berbentuk
 *   objek JSON Key-Value, serta menampilkan penolakan dari server apabila kategori masih dipakai
 *   oleh produk aktif.
 */
@Composable
fun AdminCategoryScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModel.provideFactory(context)
    )

    val categoriesState by viewModel.categoriesState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // State lokal UI untuk mengendalikan dialog Form (Tambah/Edit) dan dialog Konfirmasi Hapus.
    var showFormDialog by rememberSaveable { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDto?>(null) }

    // Merespons hasil aksi mutasi server; error saat form terbuka ditampilkan di dalam dialog,
    // sedangkan error saat hapus kategori ditampilkan melalui Toast.
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showFormDialog = false
                editingCategory = null
                deletingCategory = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                if (!showFormDialog) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    deletingCategory = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Modal formulir Tambah / Ubah Kategori sesuai frame Figma `02 / Form Kategori`.
    if (showFormDialog) {
        CategoryFormDialog(
            initialCategory = editingCategory,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { name, description, extraAttributes ->
                val target = editingCategory
                if (target == null) {
                    viewModel.createCategory(name, description, extraAttributes)
                } else {
                    viewModel.updateCategory(target.id, name, description, extraAttributes)
                }
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    showFormDialog = false
                    editingCategory = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog konfirmasi hapus sesuai frame Figma `07 / Konfirmasi Hapus`.
    deletingCategory?.let { category ->
        ConfirmActionDialog(
            title = "Hapus kategori?",
            message = "Kategori \"${category.name}\" akan dihapus secara permanen.",
            warningText = "Kategori yang masih digunakan produk aktif tidak dapat dihapus.",
            confirmText = "Hapus kategori",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteCategory(category.id)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    val totalCount = (categoriesState as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_categories),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadCategories() }
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Area pencarian dan baris aksi inline (+ Tambah Kategori) sesuai Figma `03 / Kelola Kategori`.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_category_hint),
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.loadCategories(searchQuery)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$totalCount kategori",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceLight
                    )

                    Button(
                        onClick = {
                            editingCategory = null
                            viewModel.resetActionState()
                            showFormDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BikeBluePrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.add_category),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            when (val state = categoriesState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Kategori belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadCategories() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_category_title),
                            subtitle = if (searchQuery.isNotBlank()) {
                                "Tidak ditemukan kategori dengan kata kunci \"$searchQuery\"."
                            } else {
                                stringResource(R.string.empty_category_subtitle)
                            },
                            icon = Icons.Outlined.Category
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 2.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = state.data, key = { it.id }) { category ->
                                CategoryItemCard(
                                    category = category,
                                    onEditClick = {
                                        editingCategory = category
                                        viewModel.resetActionState()
                                        showFormDialog = true
                                    },
                                    onDeleteClick = {
                                        deletingCategory = category
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kartu 1 kategori pada daftar Kelola Kategori sesuai frame Figma `03 / Kelola Kategori`.
 *
 * Susunan elemen:
 * - Baris atas: nama kategori + deskripsi di kiri, tombol Edit (kotak biru lembut) dan tombol
 *   Hapus merah di kanan.
 * - Baris bawah (opsional): `LazyRow` pil atribut dinamis (`extra_attributes`) warna biru pastel.
 */
@Composable
private fun CategoryItemCard(
    category: CategoryDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // Ekstraksi atribut di-memoize dengan `remember` agar tidak dihitung ulang pada setiap recomposition.
    val attributes = remember(category.extraAttributes) {
        category.extractExtraAttributes()
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                if (!category.description.isNullOrBlank()) {
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    color = BikeBlueSoft,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.edit_category),
                            tint = BikeBluePrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Surface(
                    onClick = onDeleteClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = StatusError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (attributes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(attributes) { attr ->
                    StatusBadge(text = attr, type = BadgeType.INFO)
                }
            }
        }
    }
}

/**
 * Dialog formulir Tambah & Ubah Kategori bergaya Figma `02 / Form Kategori`.
 *
 * Konsep penting untuk dipelajari:
 * - State form menggunakan `rememberSaveable(initialCategory?.id)` sehingga otomatis ter-reset
 *   saat berpindah dari mode Tambah (`null`) ke mode Edit kategori tertentu (`id != null`).
 * - Komponen `DynamicKeyValueInput` dipakai ulang untuk mengisi `extra_attributes` tanpa menulis
 *   JSON mentah.
 */
@Composable
private fun CategoryFormDialog(
    initialCategory: CategoryDto?,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (name: String, description: String, extraAttributes: Map<String, String>?) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditMode = initialCategory != null

    var name by rememberSaveable(initialCategory?.id) {
        mutableStateOf(initialCategory?.name ?: "")
    }
    var description by rememberSaveable(initialCategory?.id) {
        mutableStateOf(initialCategory?.description ?: "")
    }
    var attributeRows by remember(initialCategory?.id) {
        val initialRows = initialCategory
            ?.extractExtraAttributesMap()
            ?.entries
            ?.map { entry -> KeyValuePair(key = entry.key, value = entry.value) }
            ?: emptyList()
        mutableStateOf(initialRows)
    }
    var localError by rememberSaveable(initialCategory?.id) {
        mutableStateOf<String?>(null)
    }

    val errNameRequired = stringResource(R.string.category_name_required)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)
    val displayedError = localError ?: serverError

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding(),
            shape = RoundedCornerShape(22.dp),
            color = BikeBackgroundLight,
            border = BorderStroke(1.dp, BikeBorderLight),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header modal formulir.
                Surface(color = BikeSurfaceLight) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEditMode) {
                                    stringResource(R.string.edit_category)
                                } else {
                                    stringResource(R.string.add_category)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BikeOnSurfaceLight
                            )
                            TopBarCircleIconButton(
                                icon = Icons.Default.Close,
                                contentDescription = stringResource(R.string.btn_cancel),
                                onClick = onDismiss,
                                containerColor = BikeSurfaceVariantLight,
                                contentColor = BikeOnSurfaceVariantLight
                            )
                        }
                        HorizontalDivider(color = BikeBorderLight)
                    }
                }

                // Isi formulir yang dapat digulir saat keyboard aktif atau atribut banyak.
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BikeSectionHeader(
                        eyebrow = "MASTER KATALOG",
                        title = "Detail kategori",
                        subtitle = if (isEditMode) {
                            "Perbarui kelompok suku cadang dan atributnya."
                        } else {
                            "Tambahkan kelompok suku cadang baru beserta atribut opsional."
                        }
                    )

                    // Kartu input nama & deskripsi.
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        BikeLabeledTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.category_name_label)} *",
                            placeholder = "Contoh: Kelistrikan E-Bike",
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                onClearServerError()
                            },
                            label = stringResource(R.string.category_desc_label),
                            placeholder = "Jelaskan jenis komponen dalam kategori ini",
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Next
                            )
                        )
                    }

                    // Kartu input atribut dinamis (`extra_attributes`).
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "Tambahkan pasangan nama dan nilai jika diperlukan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DynamicKeyValueInput(
                            items = attributeRows,
                            onItemsChange = { updated ->
                                attributeRows = updated
                                localError = null
                                onClearServerError()
                            },
                            title = "Atribut dinamis",
                            enabled = !isLoading
                        )
                    }

                    Text(
                        text = "* Nama kategori wajib diisi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )

                    if (!displayedError.isNullOrBlank()) {
                        BikeInfoBanner(
                            text = displayedError,
                            type = BadgeType.ERROR
                        )
                    }
                }

                // Footer tombol aksi simpan penuh lebar sesuai desain Figma.
                Surface(color = BikeSurfaceLight) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BikeBorderLight)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            BikePrimaryButton(
                                text = if (isEditMode) "Simpan perubahan" else stringResource(R.string.btn_save),
                                isLoading = isLoading,
                                onClick = {
                                    val validationError = validateCategoryForm(
                                        name = name,
                                        attributeRows = attributeRows,
                                        errNameRequired = errNameRequired,
                                        errAttrIncomplete = errAttrIncomplete
                                    )
                                    if (validationError != null) {
                                        localError = validationError
                                    } else {
                                        localError = null
                                        val attrMap = attributeRows
                                            .filter { it.key.isNotBlank() && it.value.isNotBlank() }
                                            .associate { it.key.trim() to it.value.trim() }
                                            .takeIf { it.isNotEmpty() }
                                        onSave(name, description, attrMap)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fungsi validasi murni untuk formulir Kategori sebelum dikirim ke `CategoryViewModel`.
 * Menjamin nama kategori wajib terisi dan tidak ada pasangan atribut dinamis yang diisi separuh.
 */
private fun validateCategoryForm(
    name: String,
    attributeRows: List<KeyValuePair>,
    errNameRequired: String,
    errAttrIncomplete: String
): String? {
    val nonEmptyRows = attributeRows.filter { it.key.isNotBlank() || it.value.isNotBlank() }
    val hasIncompleteRow = nonEmptyRows.any { it.key.isBlank() || it.value.isBlank() }

    return when {
        name.trim().isBlank() -> errNameRequired
        hasIncompleteRow -> errAttrIncomplete
        else -> null
    }
}