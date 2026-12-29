package com.example.bikesupport.ui.admin.stock

import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.remote.dto.StockMovementDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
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
import com.example.bikesupport.ui.theme.BikeOutlineLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.ui.theme.StatusSuccess
import com.example.bikesupport.ui.theme.StatusSuccessContainer
import com.example.bikesupport.util.UiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Layar Kelola Stok & Mutasi Gudang Admin (memenuhi REQ-STK-01 s.d. REQ-STK-05).
 *
 * Cara kerja & alur MVVM:
 * - Mengelola 2 tab internal dalam satu layar menggunakan `selectedTab` (`0 = Status Stok`,
 *   `1 = Riwayat Mutasi`) agar Admin dapat memantau stok produk dan log mutasi tanpa berpindah rute.
 * - Mengamati data produk (`productsState`, `allProducts`), riwayat mutasi (`movementsState`),
 *   pencarian (`searchQuery`), filter tipe (`typeFilter`), dan hasil aksi mutasi (`actionState`).
 * - Mematuhi proteksi SRS: mutasi yang terhubung ke pesanan (`isOrderLinked`) tidak boleh dihapus
 *   manual maupun diubah tipe/jumlahnya.
 */
@Composable
fun AdminStockScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: StockViewModel = viewModel(
        factory = StockViewModel.provideFactory(context)
    )

    val productsState by viewModel.productsState.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val movementsState by viewModel.movementsState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val typeFilter by viewModel.typeFilter.collectAsState()

    // 0 = Status Stok Produk, 1 = Riwayat Mutasi
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // State lokal UI untuk membuka 3 dialog: Catat/Ubah Mutasi, Ubah Min. Stok, dan Konfirmasi Hapus.
    var showMovementDialog by rememberSaveable { mutableStateOf(false) }
    var editingMovement by remember { mutableStateOf<StockMovementDto?>(null) }
    var deletingMovement by remember { mutableStateOf<StockMovementDto?>(null) }
    var editingMinStockProduct by remember { mutableStateOf<ProductDto?>(null) }

    // Merespons hasil aksi server (Catat/Ubah/Hapus mutasi dan ubah min_stock).
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showMovementDialog = false
                editingMovement = null
                deletingMovement = null
                editingMinStockProduct = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                if (!showMovementDialog && editingMinStockProduct == null) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    deletingMovement = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Lambda bersama agar tombol "+ Catat Mutasi" di kedua tab membuka dialog dengan persiapan yang sama.
    val openCreateMovementDialog = {
        if (allProducts.isEmpty()) viewModel.refreshAll()
        editingMovement = null
        viewModel.resetActionState()
        showMovementDialog = true
    }

    // Modal Catat / Ubah Mutasi Stok sesuai frame Figma `03 / Mutasi Stok`.
    if (showMovementDialog) {
        StockMovementFormDialog(
            initialMovement = editingMovement,
            products = allProducts,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { productId, type, quantity, notes, extraAttributes ->
                val target = editingMovement
                if (target == null) {
                    viewModel.createStockMovement(
                        productId = productId,
                        type = type,
                        quantity = quantity,
                        notes = notes,
                        extraAttributes = extraAttributes
                    )
                } else {
                    viewModel.updateStockMovement(
                        id = target.id,
                        type = type,
                        quantity = quantity,
                        notes = notes,
                        extraAttributes = extraAttributes
                    )
                }
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    showMovementDialog = false
                    editingMovement = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Modal Ubah Batas Minimum Stok sesuai frame Figma `08 / Batas Minimum Stok` (REQ-STK-04).
    editingMinStockProduct?.let { product ->
        EditMinStockDialog(
            product = product,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { newMinStock ->
                viewModel.updateMinStock(product.id, newMinStock)
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    editingMinStockProduct = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Mutasi yang juga menjelaskan penyesuaian balik stok (REQ-STK-05).
    deletingMovement?.let { movement ->
        val effectText = if (movement.isIncoming) {
            "Stok \"${movement.productName}\" akan dikurangi kembali sebesar ${movement.quantity} unit."
        } else {
            "Stok \"${movement.productName}\" akan dikembalikan bertambah sebesar ${movement.quantity} unit."
        }
        ConfirmActionDialog(
            title = "Hapus riwayat mutasi?",
            message = "Mutasi ${movement.type} sebanyak ${movement.quantity} unit akan dihapus permanen.",
            warningText = effectText,
            confirmText = "Hapus mutasi",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteStockMovement(movement.id)
                deletingMovement = null
            },
            onDismiss = { deletingMovement = null }
        )
    }

    val lowStockCount = remember(allProducts) { allProducts.count { it.isLowStock } }

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_stock),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.refreshAll() }
                    )
                }
            )
        },
        bottomBar = {
            // Pada tab Riwayat Mutasi, tampilkan bilah tombol bawah "+ Catat Mutasi" sesuai Figma `04 / Riwayat Mutasi`.
            if (selectedTab == 1) {
                Surface(color = BikeSurfaceLight, tonalElevation = 0.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            BikePrimaryButton(
                                text = stringResource(R.string.add_stock_movement),
                                onClick = openCreateMovementDialog,
                                leadingIcon = Icons.Default.Add
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Segmented Tab Switcher & Kolom Pencarian bersama sesuai Figma `04 / Kelola Stok`.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StockSegmentedTabBar(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )

                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_stock_hint),
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.loadProducts(searchQuery)
                        viewModel.loadMovements(searchQuery, typeFilter)
                    }
                )
            }

            if (selectedTab == 0) {
                StockProductListSection(
                    productsState = productsState,
                    lowStockCount = lowStockCount,
                    searchQuery = searchQuery,
                    onRetry = { viewModel.loadProducts() },
                    onAddMovementClick = openCreateMovementDialog,
                    onEditMinStock = { product ->
                        editingMinStockProduct = product
                        viewModel.resetActionState()
                    }
                )
            } else {
                // Baris filter tipe mutasi (`Semua`, `MASUK`, `KELUAR`) dengan chip pil seragam.
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        BikeFilterChip(
                            label = "Semua",
                            selected = typeFilter == null,
                            onClick = { viewModel.onTypeFilterChange(null) }
                        )
                    }
                    item {
                        BikeFilterChip(
                            label = "MASUK",
                            selected = typeFilter == "MASUK",
                            onClick = { viewModel.onTypeFilterChange("MASUK") }
                        )
                    }
                    item {
                        BikeFilterChip(
                            label = "KELUAR",
                            selected = typeFilter == "KELUAR",
                            onClick = { viewModel.onTypeFilterChange("KELUAR") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                StockMovementListSection(
                    movementsState = movementsState,
                    searchQuery = searchQuery,
                    onRetry = { viewModel.loadMovements() },
                    onEditMovement = { movement ->
                        editingMovement = movement
                        viewModel.resetActionState()
                        showMovementDialog = true
                    },
                    onDeleteMovement = { movement ->
                        deletingMovement = movement
                    }
                )
            }
        }
    }
}

/**
 * Pemilih 2 tab tersegmentasi bergaya pill sesuai frame Figma `04 / Kelola Stok`.
 * Menggantikan Material `TabRow` agar tampil menyatu dengan desain kartu dan latar terang.
 */
@Composable
private fun StockSegmentedTabBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BikeSurfaceLight,
        border = BorderStroke(1.dp, BikeBorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf(
                stringResource(R.string.tab_stock_status),
                stringResource(R.string.tab_stock_history)
            )
            tabs.forEachIndexed { index, label ->
                val isSelected = selectedTab == index
                Surface(
                    onClick = { onSelectTab(index) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) BikeBlueSoft else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) BikeBluePrimary else BikeOnSurfaceVariantLight
                        )
                    }
                }
            }
        }
    }
}

/**
 * Banner status kesehatan stok di atas daftar produk pada tab Status Stok.
 * Menampilkan banner hijau saat semua produk di atas batas minimum, atau merah saat ada produk menipis.
 */
@Composable
private fun StockStatusSummaryBanner(lowStockCount: Int) {
    val isSafe = lowStockCount == 0
    val containerColor = if (isSafe) StatusSuccessContainer else StatusErrorContainer
    val contentColor = if (isSafe) StatusSuccess else StatusError
    val icon = if (isSafe) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber

    BikeCard(
        cornerRadius = 14.dp,
        containerColor = containerColor,
        borderColor = contentColor.copy(alpha = 0.22f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSafe) "Stok dalam batas aman" else "Perlu perhatian restock",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = "$lowStockCount produk berada pada atau di bawah minimum.",
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.88f)
                )
            }
        }
    }
}

/**
 * Konten Tab 0 (Status Stok Produk) berisi banner kesehatan stok, tajuk `"Stok saat ini"`
 * beserta tombol `+ Catat Mutasi`, dan daftar kartu stok produk.
 */
@Composable
private fun StockProductListSection(
    productsState: UiState<List<ProductDto>>,
    lowStockCount: Int,
    searchQuery: String,
    onRetry: () -> Unit,
    onAddMovementClick: () -> Unit,
    onEditMinStock: (ProductDto) -> Unit
) {
    when (productsState) {
        is UiState.Loading, is UiState.Idle -> LoadingView()
        is UiState.Error -> {
            ErrorView(
                title = "Status stok belum dapat dimuat",
                message = productsState.message,
                onRetry = onRetry
            )
        }
        is UiState.Success -> {
            if (productsState.data.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.empty_stock_product_title),
                    subtitle = if (searchQuery.isNotBlank()) {
                        "Tidak ditemukan produk dengan kata kunci \"$searchQuery\"."
                    } else {
                        stringResource(R.string.empty_stock_product_subtitle)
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
                    item {
                        StockStatusSummaryBanner(lowStockCount = lowStockCount)
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stok saat ini",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BikeOnSurfaceLight
                            )

                            Button(
                                onClick = onAddMovementClick,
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
                                    text = stringResource(R.string.add_stock_movement),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    items(items = productsState.data, key = { it.id }) { product ->
                        StockProductCard(
                            product = product,
                            onEditMinStock = { onEditMinStock(product) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu status stok 1 produk sesuai frame Figma `04 / Kelola Stok`.
 * Menampilkan thumbnail berbingkai halus, eyebrow kategori, nama produk, pil stok tersedia/menipis,
 * pil batas minimum, dan tombol `Tune` berkotak biru lembut untuk mengubah batas minimum stok.
 */
@Composable
private fun StockProductCard(
    product: ProductDto,
    onEditMinStock: () -> Unit
) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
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
                        modifier = Modifier.size(26.dp)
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
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = if (product.isLowStock) {
                            "Menipis: ${product.stock}"
                        } else {
                            "${product.stock} tersedia"
                        },
                        type = if (product.isLowStock) BadgeType.ERROR else BadgeType.SUCCESS
                    )
                    StatusBadge(
                        text = "Min. ${product.minStock}",
                        type = BadgeType.NEUTRAL
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Tombol atur batas minimum stok (REQ-STK-04).
            Surface(
                onClick = onEditMinStock,
                shape = RoundedCornerShape(12.dp),
                color = BikeBlueSoft,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.edit_min_stock_title),
                        tint = BikeBluePrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/**
 * Konten Tab 1 (Riwayat Mutasi) sesuai frame Figma `04 / Riwayat Mutasi`.
 * Menampilkan eyebrow `RIWAYAT STOK`, daftar kartu mutasi, dan banner catatan penyesuaian stok
 * saat mutasi dihapus.
 */
@Composable
private fun StockMovementListSection(
    movementsState: UiState<List<StockMovementDto>>,
    searchQuery: String,
    onRetry: () -> Unit,
    onEditMovement: (StockMovementDto) -> Unit,
    onDeleteMovement: (StockMovementDto) -> Unit
) {
    when (movementsState) {
        is UiState.Loading, is UiState.Idle -> LoadingView()
        is UiState.Error -> {
            ErrorView(
                title = "Riwayat mutasi belum dapat dimuat",
                message = movementsState.message,
                onRetry = onRetry
            )
        }
        is UiState.Success -> {
            if (movementsState.data.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.empty_stock_history_title),
                    subtitle = if (searchQuery.isNotBlank()) {
                        "Tidak ditemukan mutasi dengan kata kunci \"$searchQuery\"."
                    } else {
                        stringResource(R.string.empty_stock_history_subtitle)
                    },
                    icon = Icons.Outlined.SwapVert
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(
                            text = "RIWAYAT STOK",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BikeBluePrimary
                        )
                    }

                    items(items = movementsState.data, key = { it.id }) { movement ->
                        StockMovementCard(
                            movement = movement,
                            onEditClick = { onEditMovement(movement) },
                            onDeleteClick = { onDeleteMovement(movement) }
                        )
                    }

                    item {
                        BikeInfoBanner(
                            text = "Menghapus mutasi akan menyesuaikan kembali stok produk.",
                            type = BadgeType.INFO
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu 1 catatan mutasi gudang sesuai frame Figma `04 / Riwayat Mutasi`.
 *
 * Susunan elemen:
 * - Baris atas: badge `Stok masuk` / `Stok keluar` + badge `Pesanan` (jika otomatis) di kiri,
 *   serta nominal delta `+X unit` (hijau) / `-X unit` (merah) di kanan.
 * - Tengah: nama produk, tanggal transaksi, keterangan, dan atribut tambahan (`extra_attributes`).
 * - Bawah: tombol `Ubah catatan` dan tombol `Hapus` (tombol Hapus otomatis disembunyikan untuk
 *   mutasi hasil sinkronisasi pesanan demi konsistensi data).
 */
@Composable
private fun StockMovementCard(
    movement: StockMovementDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val extraTags = remember(movement.extraAttributes) {
        movement.extractExtraAttributesDisplay()
    }
    val formattedDate = remember(movement.createdAt) {
        formatStockDateTime(movement.createdAt)
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (movement.isIncoming) "Stok masuk" else "Stok keluar",
                    type = if (movement.isIncoming) BadgeType.SUCCESS else BadgeType.ERROR
                )
                if (movement.isOrderLinked) {
                    StatusBadge(text = "Pesanan", type = BadgeType.INFO)
                }
            }

            Text(
                text = if (movement.isIncoming) "+${movement.quantity} unit" else "-${movement.quantity} unit",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (movement.isIncoming) StatusSuccess else StatusError
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = movement.productName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BikeOnSurfaceLight
        )

        if (formattedDate.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        }

        if (!movement.notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = movement.notes,
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        }

        if (extraTags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(extraTags) { tag ->
                    StatusBadge(text = tag, type = BadgeType.NEUTRAL)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onEditClick,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BikeBorderLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BikeSurfaceLight,
                    contentColor = BikeBluePrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ubah catatan",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            // Mutasi terkait pesanan hanya boleh diedit catatannya, tidak boleh dihapus manual.
            if (!movement.isOrderLinked) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StatusErrorContainer.copy(alpha = 0.45f),
                        contentColor = StatusError
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_delete),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

/**
 * Dialog formulir Catat & Ubah Mutasi Stok sesuai frame Figma `03 / Mutasi Stok` (REQ-STK-03).
 *
 * Aturan bisnis yang dijaga:
 * - Saat mode Edit (`isEdit == true`), pilihan produk dikunci.
 * - Saat mutasi berasal dari pesanan (`isOrderLinked == true`), tipe & jumlah dikunci agar tidak
 *   merusak integritas stok pesanan, sedangkan keterangan & atribut tambahan tetap bisa diperbarui.
 * - Saat mencatat mutasi `KELUAR` baru, jumlah tidak boleh melebihi stok produk yang tersedia.
 */
@Composable
private fun StockMovementFormDialog(
    initialMovement: StockMovementDto?,
    products: List<ProductDto>,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (
        productId: Int,
        type: String,
        quantity: Int,
        notes: String?,
        extraAttributes: Map<String, String>?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = initialMovement != null
    val isOrderLinked = initialMovement?.isOrderLinked == true
    // Menyimpan `order_id` asli agar tetap ikut terkirim saat atribut tambahan diperbarui.
    val preservedOrderId = remember(initialMovement?.id) {
        initialMovement?.extractExtraAttributesMap()?.get("order_id")
    }

    var selectedProductId by rememberSaveable(initialMovement?.id) {
        mutableStateOf(initialMovement?.productId ?: products.firstOrNull()?.id ?: 0)
    }
    var dropdownExpanded by remember { mutableStateOf(false) }

    var selectedType by rememberSaveable(initialMovement?.id) {
        mutableStateOf(initialMovement?.type?.uppercase() ?: "MASUK")
    }
    var qtyText by rememberSaveable(initialMovement?.id) {
        mutableStateOf(initialMovement?.quantity?.toString() ?: "")
    }
    var notes by rememberSaveable(initialMovement?.id) {
        mutableStateOf(initialMovement?.notes ?: "")
    }
    var extraRows by remember(initialMovement?.id) {
        val initialRows = initialMovement
            ?.extractExtraAttributesMap()
            ?.entries
            ?.filterNot { isOrderLinked && it.key == "order_id" }
            ?.map { entry -> KeyValuePair(key = entry.key, value = entry.value) }
            ?: emptyList()
        mutableStateOf(initialRows)
    }
    var localError by rememberSaveable(initialMovement?.id) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(products) {
        if (!isEdit && selectedProductId == 0 && products.isNotEmpty()) {
            selectedProductId = products.first().id
        }
    }

    val selectedProduct = products.firstOrNull { it.id == selectedProductId }
    val selectedProductName = selectedProduct?.name ?: initialMovement?.productName.orEmpty()
    val availableStockText = selectedProduct?.let { "${it.stock} unit" } ?: "-"

    val errProductRequired = stringResource(R.string.stock_product_required)
    val errQtyInvalid = stringResource(R.string.stock_qty_invalid)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)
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
                // Header modal Catat/Ubah Mutasi.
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
                                text = if (isEdit) {
                                    stringResource(R.string.edit_stock_movement)
                                } else {
                                    stringResource(R.string.add_stock_movement)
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
                    BikeSectionHeader(
                        eyebrow = "INVENTORI",
                        title = "Mutasi stok",
                        subtitle = "Catat perubahan jumlah barang di gudang."
                    )

                    if (isOrderLinked) {
                        BikeInfoBanner(
                            text = "Mutasi ini berasal dari pesanan. Hanya keterangan dan atribut tambahan yang dapat diubah.",
                            type = BadgeType.INFO
                        )
                    }

                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        // Pemilih Produk (dikunci pada mode Edit).
                        StockProductDropdownField(
                            label = "${stringResource(R.string.stock_product_label)} *",
                            selectedProductName = selectedProductName,
                            products = products,
                            expanded = dropdownExpanded,
                            enabled = !isLoading && !isEdit,
                            onExpandedChange = { dropdownExpanded = it },
                            onProductSelected = { product ->
                                selectedProductId = product.id
                                dropdownExpanded = false
                                localError = null
                                onClearServerError()
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Toggle 2 arah mutasi: Masuk vs Keluar sesuai Figma `03 / Mutasi Stok`.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val typeEnabled = !isLoading && !isOrderLinked
                            StockTypeToggleButton(
                                label = "Masuk",
                                icon = Icons.Default.ArrowDownward,
                                selected = selectedType == "MASUK",
                                isOutgoing = false,
                                enabled = typeEnabled,
                                onClick = {
                                    selectedType = "MASUK"
                                    localError = null
                                    onClearServerError()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            StockTypeToggleButton(
                                label = "Keluar",
                                icon = Icons.Default.ArrowUpward,
                                selected = selectedType == "KELUAR",
                                isOutgoing = true,
                                enabled = typeEnabled,
                                onClick = {
                                    selectedType = "KELUAR"
                                    localError = null
                                    onClearServerError()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Baris berdampingan: Jumlah mutasi + informasi Stok tersedia.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BikeLabeledTextField(
                                value = qtyText,
                                onValueChange = { input ->
                                    qtyText = input.filter { it.isDigit() }
                                    localError = null
                                    onClearServerError()
                                },
                                label = "${stringResource(R.string.stock_qty_label)} *",
                                placeholder = "1",
                                enabled = !isLoading && !isOrderLinked,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            BikeLabeledTextField(
                                value = availableStockText,
                                onValueChange = {},
                                label = "Stok tersedia",
                                placeholder = "-",
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        BikeInfoBanner(
                            text = if (selectedProduct != null) {
                                "Jumlah harus lebih dari 0. Untuk stok keluar, maksimal ${selectedProduct.stock} unit."
                            } else {
                                "Jumlah mutasi harus lebih dari 0."
                            },
                            type = BadgeType.INFO
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = notes,
                            onValueChange = {
                                notes = it
                                onClearServerError()
                            },
                            label = stringResource(R.string.stock_notes_label),
                            placeholder = "Contoh: Restock supplier atau barang rusak",
                            singleLine = false,
                            minLines = 2,
                            maxLines = 3,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Next
                            )
                        )
                    }

                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        DynamicKeyValueInput(
                            items = extraRows,
                            onItemsChange = { updated ->
                                extraRows = updated
                                localError = null
                                onClearServerError()
                            },
                            title = stringResource(R.string.stock_extra_title),
                            keyLabel = stringResource(R.string.stock_extra_key_label),
                            valueLabel = stringResource(R.string.stock_extra_value_label),
                            addButtonText = stringResource(R.string.btn_add_stock_attr),
                            enabled = !isLoading
                        )
                    }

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
                                text = "Simpan mutasi",
                                isLoading = isLoading,
                                onClick = {
                                    val parsedQty = qtyText.toIntOrNull()
                                    val validationError = validateStockMovementForm(
                                        isEdit = isEdit,
                                        selectedProductId = selectedProductId,
                                        selectedType = selectedType,
                                        parsedQty = parsedQty,
                                        availableStock = selectedProduct?.stock,
                                        extraRows = extraRows,
                                        errProductRequired = errProductRequired,
                                        errQtyInvalid = errQtyInvalid,
                                        errAttrIncomplete = errAttrIncomplete
                                    )
                                    if (validationError != null) {
                                        localError = validationError
                                    } else {
                                        localError = null
                                        val attrMap = linkedMapOf<String, String>()
                                        if (isOrderLinked && !preservedOrderId.isNullOrBlank()) {
                                            attrMap["order_id"] = preservedOrderId
                                        }
                                        extraRows
                                            .filter { it.key.isNotBlank() && it.value.isNotBlank() }
                                            .forEach { pair ->
                                                attrMap[pair.key.trim()] = pair.value.trim()
                                            }
                                        onSave(
                                            selectedProductId,
                                            selectedType,
                                            parsedQty!!,
                                            notes.trim().takeIf { it.isNotEmpty() },
                                            attrMap.takeIf { it.isNotEmpty() }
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
 * Pemilih Produk berbentuk dropdown pada formulir Mutasi Stok yang selaras dengan `BikeLabeledTextField`.
 */
@Composable
private fun StockProductDropdownField(
    label: String,
    selectedProductName: String,
    products: List<ProductDto>,
    expanded: Boolean,
    enabled: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onProductSelected: (ProductDto) -> Unit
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
                value = selectedProductName,
                onValueChange = {},
                readOnly = true,
                placeholder = {
                    Text(
                        text = "Pilih produk",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BikePlaceholderLight
                    )
                },
                trailingIcon = {
                    if (enabled) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = BikeOnSurfaceVariantLight
                        )
                    }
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
            if (enabled) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(enabled = products.isNotEmpty()) {
                            onExpandedChange(true)
                        }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { onExpandedChange(false) }
                ) {
                    products.forEach { product ->
                        DropdownMenuItem(
                            text = { Text("${product.name} (Stok: ${product.stock})") },
                            onClick = { onProductSelected(product) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tombol pilihan arah mutasi (`↓ Masuk` atau `↑ Keluar`) bergaya lembut sesuai Figma `03 / Mutasi Stok`.
 */
@Composable
private fun StockTypeToggleButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isOutgoing: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBg = if (isOutgoing) StatusErrorContainer else BikeBlueSoft
    val activeFg = if (isOutgoing) StatusError else BikeBluePrimary
    val borderColor = if (selected) activeFg.copy(alpha = 0.4f) else BikeBorderLight

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeBg else BikeSurfaceLight,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeFg else BikeOnSurfaceVariantLight,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeFg else BikeOnSurfaceVariantLight
            )
        }
    }
}

/**
 * Dialog pengaturan batas minimum stok produk sesuai frame Figma `08 / Batas Minimum Stok` (REQ-STK-04).
 * Dilengkapi kartu ringkasan produk, banner penjelasan aturan peringatan, dan pratinjau badge `Stok menipis`.
 */
@Composable
private fun EditMinStockDialog(
    product: ProductDto,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    var minStockText by rememberSaveable(product.id) {
        mutableStateOf(product.minStock.toString())
    }
    var localError by rememberSaveable(product.id) {
        mutableStateOf<String?>(null)
    }

    val errMinStockInvalid = stringResource(R.string.product_min_stock_invalid)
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
                // Header modal Batas Minimum Stok.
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
                                text = stringResource(R.string.edit_min_stock_title),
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

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BikeSectionHeader(
                        eyebrow = "INVENTORI",
                        title = "Atur batas minimum",
                        subtitle = "Tandai produk ketika stok mencapai batas peringatan."
                    )

                    // Kartu info produk target yang sedang diubah batas minimumnya.
                    BikeCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BikeSurfaceVariantLight.copy(alpha = 0.55f))
                                    .border(1.dp, BikeBorderLight, RoundedCornerShape(10.dp)),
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
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BikeOnSurfaceLight,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (product.categoryName.isNotBlank()) {
                                    Text(
                                        text = product.categoryName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikeOnSurfaceVariantLight
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        text = "Stok saat ini: ${product.stock}",
                                        type = BadgeType.SUCCESS
                                    )
                                    StatusBadge(
                                        text = "Batas saat ini: ${product.minStock}",
                                        type = BadgeType.INFO
                                    )
                                }
                            }
                        }
                    }

                    BikeLabeledTextField(
                        value = minStockText,
                        onValueChange = { input ->
                            minStockText = input.filter { it.isDigit() }
                            localError = null
                            onClearServerError()
                        },
                        label = "${stringResource(R.string.product_min_stock_label)} *",
                        placeholder = "5",
                        helperText = "Masukkan jumlah dalam satuan unit.",
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )
                    )

                    BikeInfoBanner(
                        text = "Peringatan stok menipis muncul saat stok tersedia kurang dari atau sama dengan batas ini.",
                        type = BadgeType.INFO
                    )

                    // Kartu contoh indikator peringatan sesuai frame Figma `08 / Batas Minimum Stok`.
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "Indikator peringatan",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = BikeOnSurfaceLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusBadge(text = "Stok menipis", type = BadgeType.ERROR)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Contoh tampilan ketika stok mencapai batas minimum.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                    }

                    if (!displayedError.isNullOrBlank()) {
                        BikeInfoBanner(
                            text = displayedError,
                            type = BadgeType.ERROR
                        )
                    }
                }

                // Footer tombol simpan batas minimum.
                Surface(color = BikeSurfaceLight) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BikeBorderLight)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            BikePrimaryButton(
                                text = "Simpan batas minimum",
                                isLoading = isLoading,
                                onClick = {
                                    val parsed = minStockText.toIntOrNull()
                                    if (parsed == null || parsed < 0) {
                                        localError = errMinStockInvalid
                                    } else {
                                        localError = null
                                        onSave(parsed)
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
 * Fungsi validasi murni untuk formulir Catat/Ubah Mutasi Stok sebelum dikirim ke server.
 * Menjamin jumlah > 0, stok mencukupi untuk mutasi `KELUAR`, dan atribut dinamis terisi utuh.
 */
private fun validateStockMovementForm(
    isEdit: Boolean,
    selectedProductId: Int,
    selectedType: String,
    parsedQty: Int?,
    availableStock: Int?,
    extraRows: List<KeyValuePair>,
    errProductRequired: String,
    errQtyInvalid: String,
    errAttrIncomplete: String
): String? {
    val nonEmptyRows = extraRows.filter { it.key.isNotBlank() || it.value.isNotBlank() }
    val hasIncompleteRow = nonEmptyRows.any { it.key.isBlank() || it.value.isBlank() }

    return when {
        selectedProductId <= 0 -> errProductRequired
        parsedQty == null || parsedQty <= 0 -> errQtyInvalid
        !isEdit && selectedType == "KELUAR" && availableStock != null && parsedQty > availableStock ->
            "Stok tidak mencukupi (tersedia: $availableStock)."
        hasIncompleteRow -> errAttrIncomplete
        else -> null
    }
}

/**
 * Memformat timestamp ISO-8601 UTC dari backend menjadi tanggal dan jam lokal Indonesia.
 */
private fun formatStockDateTime(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd HH:mm:ss"
    )
    val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    for (pattern in patterns) {
        try {
            val inputFormat = SimpleDateFormat(pattern, Locale.US)
            if (pattern.endsWith("'Z'")) {
                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = inputFormat.parse(raw)
            if (parsed != null) return outputFormat.format(parsed)
        } catch (_: Exception) {
            // Lanjut mencoba pola format timestamp berikutnya.
        }
    }
    return raw.take(16).replace("T", " ")
}