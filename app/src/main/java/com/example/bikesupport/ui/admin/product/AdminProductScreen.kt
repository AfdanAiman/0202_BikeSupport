package com.example.bikesupport.ui.admin.product

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.ProductAttributeRequest
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSearchField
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
import com.example.bikesupport.ui.theme.BikeOutlineLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.util.FileStorageHelper
import com.example.bikesupport.util.UiState
import java.io.File
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Layar Kelola Produk Admin (memenuhi REQ-PROD-01 s.d. REQ-PROD-06).
 *
 * Cara kerja & fleksibilitas navigasi:
 * - Parameter `onNavigateBack` bertipe nullable: saat dibuka dari tab bawah `AdminMainScreen`
 *   bernilai `null` (menggunakan `WindowInsets(0,0,0,0)` agar tidak bertabrakan dengan BottomBar),
 *   sedangkan saat dibuka dari pintasan Dashboard bernilai lambda navigasi kembali.
 * - Mendukung unggah foto produk lewat Android Photo Picker yang disalin ke `context.filesDir`
 *   via `FileStorageHelper` sebelum dikirim multipart, serta spesifikasi dinamis `product_attributes`.
 */
@Composable
fun AdminProductScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: ProductViewModel = viewModel(
        factory = ProductViewModel.provideFactory(context)
    )

    val productsState by viewModel.productsState.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showFormDialog by rememberSaveable { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductDto?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductDto?>(null) }

    // Mengamati hasil aksi Tambah/Edit/Hapus dari server.
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showFormDialog = false
                editingProduct = null
                deletingProduct = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                if (!showFormDialog) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    deletingProduct = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Modal formulir Tambah / Ubah Produk sesuai frame Figma `01 / Form Produk`.
    if (showFormDialog) {
        ProductFormDialog(
            initialProduct = editingProduct,
            categories = categories,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { name, desc, categoryId, price, stock, minStock, attrs, imageFile ->
                val target = editingProduct
                if (target == null) {
                    viewModel.createProduct(
                        name = name,
                        description = desc,
                        categoryId = categoryId,
                        price = price,
                        stock = stock,
                        minStock = minStock,
                        attributes = attrs,
                        imageFile = imageFile
                    )
                } else {
                    viewModel.updateProduct(
                        id = target.id,
                        name = name,
                        description = desc,
                        categoryId = categoryId,
                        price = price,
                        stock = stock,
                        minStock = minStock,
                        attributes = attrs,
                        imageFile = imageFile
                    )
                }
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    showFormDialog = false
                    editingProduct = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog konfirmasi hapus produk lengkap dengan peringatan proteksi transaksi (REQ-PROD-06).
    deletingProduct?.let { product ->
        ConfirmActionDialog(
            title = "Hapus produk?",
            message = "Produk \"${product.name}\" akan dihapus secara permanen.",
            warningText = "Produk yang sudah tercatat pada riwayat pesanan tidak dapat dihapus.",
            confirmText = "Hapus produk",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteProduct(product.id)
                deletingProduct = null
            },
            onDismiss = { deletingProduct = null }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        contentWindowInsets = if (onNavigateBack == null) {
            WindowInsets(0, 0, 0, 0)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_products),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = {
                            viewModel.loadProducts()
                            viewModel.loadCategories()
                        }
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
            // Pencarian & baris tajuk + tombol inline "+ Tambah Produk" sesuai Figma `02 / Kelola Produk`.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_product_hint),
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.loadProducts(searchQuery)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar produk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceLight
                    )

                    Button(
                        onClick = {
                            if (categories.isEmpty()) viewModel.loadCategories()
                            editingProduct = null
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
                            text = stringResource(R.string.add_product),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            when (val state = productsState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Produk belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadProducts() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_product_title),
                            subtitle = if (searchQuery.isNotBlank()) {
                                "Tidak ditemukan produk dengan kata kunci \"$searchQuery\"."
                            } else {
                                stringResource(R.string.empty_product_subtitle)
                            },
                            icon = Icons.Outlined.Inventory2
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
                            items(items = state.data, key = { it.id }) { product ->
                                ProductItemCard(
                                    product = product,
                                    onEditClick = {
                                        if (categories.isEmpty()) viewModel.loadCategories()
                                        editingProduct = product
                                        viewModel.resetActionState()
                                        showFormDialog = true
                                    },
                                    onDeleteClick = {
                                        deletingProduct = product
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
 * Kartu 1 item produk pada layar Kelola Produk Admin sesuai frame Figma `02 / Kelola Produk`.
 *
 * Susunan elemen:
 * - Kiri: thumbnail foto produk berbingkai tipis dengan `ContentScale.Fit`.
 * - Tengah: eyebrow kategori huruf kapital biru, nama produk, harga Rupiah biru, serta pil
 *   status stok (`Stok X` hijau/merah + `Min. Y` netral).
 * - Kanan: tombol Edit (kotak biru lembut) dan tombol Hapus merah.
 * - Bawah (opsional): `LazyRow` pil spesifikasi produk (`product_attributes`).
 */
@Composable
private fun ProductItemCard(
    product: ProductDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BikeSurfaceVariantLight.copy(alpha = 0.55f))
                    .border(1.dp, BikeBorderLight, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (product.categoryName.isNotBlank()) {
                    Text(
                        text = product.categoryName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BikeBluePrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = formatProductRupiah(product.price),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeBluePrimary
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "Stok ${product.stock}",
                        type = if (product.isLowStock) BadgeType.ERROR else BadgeType.SUCCESS
                    )
                    StatusBadge(
                        text = "Min. ${product.minStock}",
                        type = BadgeType.NEUTRAL
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    color = BikeBlueSoft,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.edit_product),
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

        if (product.attributes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(product.attributes, key = { it.id }) { attr ->
                    StatusBadge(
                        text = "${attr.attributeKey}: ${attr.attributeValue}",
                        type = BadgeType.INFO
                    )
                }
            }
        }
    }
}

/**
 * Dialog formulir Tambah & Ubah Produk sesuai frame Figma `01 / Form Produk`.
 *
 * Alur kerja foto & spesifikasi:
 * - Ketika Admin memilih foto lewat `photoPickerLauncher`, berkas langsung disalin ke direktori
 *   internal `context.filesDir` (sekaligus terindeks di Berkas Tersimpan / REQ-FILE-01).
 * - Pratinjau otomatis menampilkan foto baru (`selectedImageFile`) atau foto lama dari server.
 * - Validasi numerik ketat memastikan `harga > 0`, `stok >= 0`, dan `min_stock >= 0`.
 */
@Composable
private fun ProductFormDialog(
    initialProduct: ProductDto?,
    categories: List<CategoryDto>,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (
        name: String,
        description: String,
        categoryId: Int,
        price: Double,
        stock: Int,
        minStock: Int,
        attributes: List<ProductAttributeRequest>,
        imageFile: File?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = initialProduct != null

    var name by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.name ?: "")
    }
    var description by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.description ?: "")
    }
    var selectedCategoryId by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.categoryId ?: categories.firstOrNull()?.id ?: 0)
    }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Menggunakan BigDecimal agar angka besar seperti 185000.0 tidak berubah ke notasi ilmiah "1.85E5".
    var priceText by rememberSaveable(initialProduct?.id) {
        val initialPrice = initialProduct?.price?.let {
            BigDecimal.valueOf(it).stripTrailingZeros().toPlainString()
        } ?: ""
        mutableStateOf(initialPrice)
    }
    var stockText by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.stock?.toString() ?: "0")
    }
    var minStockText by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.minStock?.toString() ?: "5")
    }
    var specRows by remember(initialProduct?.id) {
        val initialSpecs = initialProduct?.attributes
            ?.map { attr -> KeyValuePair(key = attr.attributeKey, value = attr.attributeValue) }
            ?: emptyList()
        mutableStateOf(initialSpecs)
    }
    var selectedImageFile by remember(initialProduct?.id) {
        mutableStateOf<File?>(null)
    }
    var localError by rememberSaveable(initialProduct?.id) {
        mutableStateOf<String?>(null)
    }

    // Jika daftar kategori selesai dimuat belakangan, pilih kategori pertama sebagai default mode Tambah.
    LaunchedEffect(categories) {
        if (selectedCategoryId == 0 && categories.isNotEmpty()) {
            selectedCategoryId = categories.first().id
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            FileStorageHelper.copyImageToFilesDir(context, uri, prefix = "produk")
                .onSuccess { copiedFile ->
                    selectedImageFile = copiedFile
                    localError = null
                    onClearServerError()
                }
                .onFailure { err ->
                    localError = err.message ?: "Gagal memproses foto produk."
                }
        }
    }

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.name
        ?: initialProduct?.categoryName.orEmpty()
    val previewModel: Any? = selectedImageFile ?: RetrofitClient.resolveImageUrl(initialProduct?.imageUrl)

    val errNameRequired = stringResource(R.string.product_name_required)
    val errCategoryRequired = stringResource(R.string.product_category_required)
    val errPriceInvalid = stringResource(R.string.product_price_invalid)
    val errStockInvalid = stringResource(R.string.product_stock_invalid)
    val errMinStockInvalid = stringResource(R.string.product_min_stock_invalid)
    val errSpecIncomplete = stringResource(R.string.attr_incomplete_error)
    val displayedError = localError ?: serverError

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .imePadding(),
            shape = RoundedCornerShape(22.dp),
            color = BikeBackgroundLight,
            border = BorderStroke(1.dp, BikeBorderLight),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header modal Tambah/Ubah Produk.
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
                                    stringResource(R.string.edit_product)
                                } else {
                                    stringResource(R.string.add_product)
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

                // Isi formulir yang dapat digulir.
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MASTER KATALOG",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BikeBluePrimary
                        )
                        StatusBadge(text = "Produk", type = BadgeType.INFO)
                    }

                    // Kartu pemilih foto produk bergaya horizontal ringkas sesuai Figma `01 / Form Produk`.
                    ProductPhotoPickerCard(
                        previewModel = previewModel,
                        contentDescription = name,
                        enabled = !isLoading,
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    // Kartu informasi utama produk (nama, kategori, deskripsi, harga, stok).
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        BikeLabeledTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.product_name_label)} *",
                            placeholder = "Contoh: Controller Brushless E-Bike 48V",
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Pemilih kategori berpola label-di-atas + DropdownMenu.
                        ProductCategoryDropdownField(
                            label = "${stringResource(R.string.product_category_label)} *",
                            selectedCategoryName = selectedCategoryName,
                            categories = categories,
                            expanded = dropdownExpanded,
                            enabled = !isLoading,
                            onExpandedChange = { dropdownExpanded = it },
                            onCategorySelected = { category ->
                                selectedCategoryId = category.id
                                dropdownExpanded = false
                                localError = null
                                onClearServerError()
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                onClearServerError()
                            },
                            label = stringResource(R.string.product_desc_label),
                            placeholder = "Tulis deskripsi singkat produk",
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = priceText,
                            onValueChange = { input ->
                                priceText = input.filter { it.isDigit() || it == '.' }
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.product_price_label)} *",
                            placeholder = "185000",
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BikeLabeledTextField(
                                value = stockText,
                                onValueChange = { input ->
                                    stockText = input.filter { it.isDigit() }
                                    localError = null
                                    onClearServerError()
                                },
                                label = "${stringResource(R.string.product_stock_label)} *",
                                placeholder = "0",
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            BikeLabeledTextField(
                                value = minStockText,
                                onValueChange = { input ->
                                    minStockText = input.filter { it.isDigit() }
                                    localError = null
                                    onClearServerError()
                                },
                                label = stringResource(R.string.product_min_stock_label),
                                placeholder = "5",
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Kartu spesifikasi produk dinamis (`product_attributes`).
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        DynamicKeyValueInput(
                            items = specRows,
                            onItemsChange = { updated ->
                                specRows = updated
                                localError = null
                                onClearServerError()
                            },
                            title = stringResource(R.string.product_specs_title),
                            keyLabel = stringResource(R.string.product_spec_key_label),
                            valueLabel = stringResource(R.string.product_spec_value_label),
                            addButtonText = stringResource(R.string.btn_add_spec),
                            enabled = !isLoading
                        )
                    }

                    Text(
                        text = "* Wajib diisi. Harga harus lebih dari 0; stok minimal 0.",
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

                // Footer tombol simpan penuh lebar sesuai Figma.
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
                                    val parsedPrice = priceText.toDoubleOrNull()
                                    val parsedStock = stockText.toIntOrNull()
                                    val parsedMinStock = minStockText.toIntOrNull()
                                    val validationError = validateProductForm(
                                        name = name,
                                        categoryId = selectedCategoryId,
                                        parsedPrice = parsedPrice,
                                        parsedStock = parsedStock,
                                        parsedMinStock = parsedMinStock,
                                        specRows = specRows,
                                        errNameRequired = errNameRequired,
                                        errCategoryRequired = errCategoryRequired,
                                        errPriceInvalid = errPriceInvalid,
                                        errStockInvalid = errStockInvalid,
                                        errMinStockInvalid = errMinStockInvalid,
                                        errSpecIncomplete = errSpecIncomplete
                                    )

                                    if (validationError != null) {
                                        localError = validationError
                                    } else {
                                        localError = null
                                        val attrRequests = specRows
                                            .filter { it.key.isNotBlank() && it.value.isNotBlank() }
                                            .map { pair ->
                                                ProductAttributeRequest(
                                                    attributeKey = pair.key.trim(),
                                                    attributeValue = pair.value.trim()
                                                )
                                            }
                                        onSave(
                                            name,
                                            description,
                                            selectedCategoryId,
                                            parsedPrice!!,
                                            parsedStock!!,
                                            parsedMinStock!!,
                                            attrRequests,
                                            selectedImageFile
                                        )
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
 * Kartu unggah/ganti foto produk bergaya baris horizontal sesuai frame Figma `01 / Form Produk`.
 * Menampilkan thumbnail pratinjau (file lokal atau URL server) beserta tombol pil biru lembut.
 */
@Composable
private fun ProductPhotoPickerCard(
    previewModel: Any?,
    contentDescription: String,
    enabled: Boolean,
    onPickPhoto: () -> Unit
) {
    BikeCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BikeSurfaceVariantLight)
                    .border(1.dp, BikeBorderLight, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Foto produk",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                Text(
                    text = "JPG atau PNG",
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight
                )
            }

            Button(
                onClick = onPickPhoto,
                enabled = enabled,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BikeBlueSoft,
                    contentColor = BikeBluePrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (previewModel == null) {
                        stringResource(R.string.btn_pick_photo)
                    } else {
                        stringResource(R.string.btn_change_photo)
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/**
 * Komponen pemilih Kategori berbentuk dropdown yang tampil selaras dengan `BikeLabeledTextField`.
 * Menggunakan overlay transparan `Modifier.matchParentSize().clickable` di atas OutlinedTextField
 * read-only karena OutlinedTextField default menyita event klik untuk fokus keyboard.
 */
@Composable
private fun ProductCategoryDropdownField(
    label: String,
    selectedCategoryName: String,
    categories: List<CategoryDto>,
    expanded: Boolean,
    enabled: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onCategorySelected: (CategoryDto) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = {},
                readOnly = true,
                placeholder = {
                    Text(
                        text = "Pilih kategori",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BikePlaceholderLight
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = BikeOnSurfaceVariantLight
                    )
                },
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BikeSurfaceLight,
                    unfocusedContainerColor = BikeSurfaceLight,
                    disabledContainerColor = BikeSurfaceVariantLight,
                    focusedBorderColor = BikeBluePrimary,
                    unfocusedBorderColor = BikeOutlineLight
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled && categories.isNotEmpty()) {
                        onExpandedChange(true)
                    }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = { onCategorySelected(category) }
                    )
                }
            }
        }
    }
}

/**
 * Fungsi validasi murni untuk formulir Tambah/Ubah Produk sebelum dikirim ke `ProductViewModel`.
 * Memeriksa seluruh aturan SRS: nama & kategori wajib, harga > 0, stok & min_stock >= 0,
 * serta kelengkapan pasangan spesifikasi produk.
 */
private fun validateProductForm(
    name: String,
    categoryId: Int,
    parsedPrice: Double?,
    parsedStock: Int?,
    parsedMinStock: Int?,
    specRows: List<KeyValuePair>,
    errNameRequired: String,
    errCategoryRequired: String,
    errPriceInvalid: String,
    errStockInvalid: String,
    errMinStockInvalid: String,
    errSpecIncomplete: String
): String? {
    val nonEmptySpecs = specRows.filter { it.key.isNotBlank() || it.value.isNotBlank() }
    val hasIncompleteSpec = nonEmptySpecs.any { it.key.isBlank() || it.value.isBlank() }

    return when {
        name.trim().isBlank() -> errNameRequired
        categoryId <= 0 -> errCategoryRequired
        parsedPrice == null || parsedPrice <= 0.0 -> errPriceInvalid
        parsedStock == null || parsedStock < 0 -> errStockInvalid
        parsedMinStock == null || parsedMinStock < 0 -> errMinStockInvalid
        hasIncompleteSpec -> errSpecIncomplete
        else -> null
    }
}

/**
 * Mengubah nilai harga Double menjadi format Rupiah Indonesia tanpa angka di belakang koma.
 */
private fun formatProductRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}