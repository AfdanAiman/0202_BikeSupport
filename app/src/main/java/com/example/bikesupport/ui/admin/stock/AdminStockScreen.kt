package com.example.bikesupport.ui.admin.stock

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.remote.dto.StockMovementDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.KeyValuePair
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun AdminStockScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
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

    var showMovementDialog by rememberSaveable { mutableStateOf(false) }
    var editingMovement by remember { mutableStateOf<StockMovementDto?>(null) }
    var deletingMovement by remember { mutableStateOf<StockMovementDto?>(null) }
    var editingMinStockProduct by remember { mutableStateOf<ProductDto?>(null) }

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

    // Dialog Catat / Ubah Mutasi Stok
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

    // Dialog Ubah Batas Minimum Stok (REQ-STK-04)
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

    // Dialog Konfirmasi Hapus Mutasi (REQ-STK-05)
    deletingMovement?.let { movement ->
        val effectText = if (movement.isIncoming) {
            "Stok \"${movement.productName}\" akan dikurangi kembali sebesar ${movement.quantity}."
        } else {
            "Stok \"${movement.productName}\" akan dikembalikan bertambah sebesar ${movement.quantity}."
        }
        ConfirmActionDialog(
            title = "Hapus Riwayat Mutasi?",
            message = "Mutasi ${movement.type} sebanyak ${movement.quantity} unit akan dihapus. $effectText",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteStockMovement(movement.id)
                deletingMovement = null
            },
            onDismiss = { deletingMovement = null }
        )
    }

    Scaffold(
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_stock),
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.refreshAll() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (allProducts.isEmpty()) {
                        viewModel.refreshAll()
                    }
                    editingMovement = null
                    viewModel.resetActionState()
                    showMovementDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_stock_movement)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Internal: Status Stok vs Riwayat Mutasi
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.tab_stock_status)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.tab_stock_history)) }
                )
            }

            // Kolom Pencarian (REQ-STK-02)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_stock_hint)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.loadProducts(searchQuery)
                        viewModel.loadMovements(searchQuery, typeFilter)
                    }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            if (selectedTab == 0) {
                StockProductListSection(
                    productsState = productsState,
                    searchQuery = searchQuery,
                    onRetry = { viewModel.loadProducts() },
                    onEditMinStock = { product ->
                        editingMinStockProduct = product
                        viewModel.resetActionState()
                    }
                )
            } else {
                // Baris Filter Tipe Mutasi (Semua / MASUK / KELUAR)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_medium),
                            vertical = 4.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MovementFilterButton(
                        label = "Semua",
                        selected = typeFilter == null,
                        onClick = { viewModel.onTypeFilterChange(null) },
                        modifier = Modifier.weight(1f)
                    )
                    MovementFilterButton(
                        label = "MASUK",
                        selected = typeFilter == "MASUK",
                        onClick = { viewModel.onTypeFilterChange("MASUK") },
                        modifier = Modifier.weight(1f)
                    )
                    MovementFilterButton(
                        label = "KELUAR",
                        selected = typeFilter == "KELUAR",
                        onClick = { viewModel.onTypeFilterChange("KELUAR") },
                        modifier = Modifier.weight(1f)
                    )
                }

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

@Composable
private fun MovementFilterButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = modifier
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = modifier
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun StockProductListSection(
    productsState: UiState<List<ProductDto>>,
    searchQuery: String,
    onRetry: () -> Unit,
    onEditMinStock: (ProductDto) -> Unit
) {
    when (productsState) {
        is UiState.Loading, is UiState.Idle -> LoadingView()
        is UiState.Error -> ErrorView(message = productsState.message, onRetry = onRetry)
        is UiState.Success -> {
            if (productsState.data.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.empty_stock_product_title),
                    subtitle = if (searchQuery.isNotBlank()) {
                        "Tidak ditemukan produk dengan kata kunci \"$searchQuery\"."
                    } else {
                        stringResource(R.string.empty_stock_product_subtitle)
                    },
                    icon = Icons.Default.Inventory2
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = dimensionResource(R.dimen.padding_medium),
                        end = dimensionResource(R.dimen.padding_medium),
                        top = dimensionResource(R.dimen.padding_small),
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                    modifier = Modifier.fillMaxSize()
                ) {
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

@Composable
private fun StockProductCard(
    product: ProductDto,
    onEditMinStock: () -> Unit
) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (product.categoryName.isNotBlank()) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = if (product.isLowStock) {
                            "Menipis: ${product.stock}"
                        } else {
                            "Stok: ${product.stock}"
                        },
                        type = if (product.isLowStock) BadgeType.ERROR else BadgeType.SUCCESS
                    )
                    StatusBadge(
                        text = "Min: ${product.minStock}",
                        type = BadgeType.NEUTRAL
                    )
                }
            }

            IconButton(onClick = onEditMinStock) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = stringResource(R.string.edit_min_stock_title),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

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
        is UiState.Error -> ErrorView(message = movementsState.message, onRetry = onRetry)
        is UiState.Success -> {
            if (movementsState.data.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.empty_stock_history_title),
                    subtitle = if (searchQuery.isNotBlank()) {
                        "Tidak ditemukan mutasi dengan kata kunci \"$searchQuery\"."
                    } else {
                        stringResource(R.string.empty_stock_history_subtitle)
                    },
                    icon = Icons.Default.SwapVert
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = dimensionResource(R.dimen.padding_medium),
                        end = dimensionResource(R.dimen.padding_medium),
                        top = dimensionResource(R.dimen.padding_small),
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = movementsState.data, key = { it.id }) { movement ->
                        StockMovementCard(
                            movement = movement,
                            onEditClick = { onEditMovement(movement) },
                            onDeleteClick = { onDeleteMovement(movement) }
                        )
                    }
                }
            }
        }
    }
}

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
        formatIsoDateTime(movement.createdAt)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = if (movement.isIncoming) {
                                "+${movement.quantity} MASUK"
                            } else {
                                "-${movement.quantity} KELUAR"
                            },
                            type = if (movement.isIncoming) BadgeType.SUCCESS else BadgeType.ERROR
                        )
                        if (movement.isOrderLinked) {
                            StatusBadge(text = "Pesanan", type = BadgeType.INFO)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = movement.productName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!movement.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = movement.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (formattedDate.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_stock_movement),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Mutasi hasil sinkronisasi pesanan tidak boleh dihapus manual
                if (!movement.isOrderLinked) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (extraTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(extraTags) { tag ->
                        StatusBadge(text = tag, type = BadgeType.NEUTRAL)
                    }
                }
            }
        }
    }
}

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
    val selectedProductDisplay = when {
        selectedProduct != null -> "${selectedProduct.name} (Stok: ${selectedProduct.stock})"
        initialMovement != null -> initialMovement.productName
        else -> ""
    }

    val errProductRequired = stringResource(R.string.stock_product_required)
    val errQtyInvalid = stringResource(R.string.stock_qty_invalid)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)
    val displayedError = localError ?: serverError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) {
                    stringResource(R.string.edit_stock_movement)
                } else {
                    stringResource(R.string.add_stock_movement)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                // Dropdown Pilih Produk (dikunci saat mode Edit)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedProductDisplay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.stock_product_label)) },
                        placeholder = { Text("Pilih produk") },
                        trailingIcon = {
                            if (!isEdit) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        },
                        enabled = !isLoading && !isEdit,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isEdit) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(enabled = !isLoading && products.isNotEmpty()) {
                                    dropdownExpanded = true
                                }
                        )
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            products.forEach { product ->
                                DropdownMenuItem(
                                    text = { Text("${product.name} (Stok: ${product.stock})") },
                                    onClick = {
                                        selectedProductId = product.id
                                        dropdownExpanded = false
                                        localError = null
                                        onClearServerError()
                                    }
                                )
                            }
                        }
                    }
                }

                if (isOrderLinked) {
                    Text(
                        text = "Mutasi ini berasal dari pesanan. Hanya keterangan dan atribut tambahan yang dapat diubah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Pilihan Tipe Mutasi: MASUK / KELUAR
                Text(
                    text = stringResource(R.string.stock_type_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val typeEnabled = !isLoading && !isOrderLinked
                    if (selectedType == "MASUK") {
                        Button(
                            onClick = {},
                            enabled = typeEnabled,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MASUK")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                selectedType = "MASUK"
                                localError = null
                                onClearServerError()
                            },
                            enabled = typeEnabled,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MASUK")
                        }
                    }

                    if (selectedType == "KELUAR") {
                        Button(
                            onClick = {},
                            enabled = typeEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("KELUAR")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                selectedType = "KELUAR"
                                localError = null
                                onClearServerError()
                            },
                            enabled = typeEnabled,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("KELUAR")
                        }
                    }
                }

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { input ->
                        qtyText = input.filter { it.isDigit() }
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.stock_qty_label)) },
                    singleLine = true,
                    enabled = !isLoading && !isOrderLinked,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        notes = it
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.stock_notes_label)) },
                    maxLines = 3,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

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

                if (!displayedError.isNullOrBlank()) {
                    Text(
                        text = displayedError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedQty = qtyText.toIntOrNull()
                    val nonEmptyRows = extraRows.filter {
                        it.key.isNotBlank() || it.value.isNotBlank()
                    }
                    val hasIncompleteRow = nonEmptyRows.any {
                        it.key.isBlank() || it.value.isBlank()
                    }

                    when {
                        selectedProductId <= 0 -> localError = errProductRequired
                        parsedQty == null || parsedQty <= 0 -> localError = errQtyInvalid
                        !isEdit && selectedType == "KELUAR" && selectedProduct != null && parsedQty > selectedProduct.stock -> {
                            localError = "Stok tidak mencukupi (tersedia: ${selectedProduct.stock})."
                        }
                        hasIncompleteRow -> localError = errAttrIncomplete
                        else -> {
                            localError = null
                            val attrMap = linkedMapOf<String, String>()
                            if (isOrderLinked && !preservedOrderId.isNullOrBlank()) {
                                attrMap["order_id"] = preservedOrderId
                            }
                            nonEmptyRows.forEach { pair ->
                                attrMap[pair.key.trim()] = pair.value.trim()
                            }
                            onSave(
                                selectedProductId,
                                selectedType,
                                parsedQty,
                                notes.trim().takeIf { it.isNotEmpty() },
                                attrMap.takeIf { it.isNotEmpty() }
                            )
                        }
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = stringResource(R.string.btn_save))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
private fun EditMinStockDialog(
    product: ProductDto,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var minStockText by rememberSaveable(product.id) {
        mutableStateOf(product.minStock.toString())
    }
    var localError by rememberSaveable(product.id) {
        mutableStateOf<String?>(null)
    }

    val errMinStockInvalid = stringResource(R.string.product_min_stock_invalid)
    val displayedError = localError ?: serverError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.edit_min_stock_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                Text(
                    text = "${product.name} (Stok saat ini: ${product.stock})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = minStockText,
                    onValueChange = { input ->
                        minStockText = input.filter { it.isDigit() }
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.product_min_stock_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!displayedError.isNullOrBlank()) {
                    Text(
                        text = displayedError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = minStockText.toIntOrNull()
                    if (parsed == null || parsed < 0) {
                        localError = errMinStockInvalid
                    } else {
                        localError = null
                        onSave(parsed)
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = stringResource(R.string.btn_save))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        }
    )
}

private fun formatIsoDateTime(raw: String?): String {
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
            // Lanjut ke pola berikutnya
        }
    }
    return raw.take(16).replace("T", " ")
}