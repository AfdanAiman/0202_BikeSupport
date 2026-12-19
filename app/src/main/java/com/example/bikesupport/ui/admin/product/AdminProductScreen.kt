package com.example.bikesupport.ui.admin.product

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.ProductAttributeRequest
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.KeyValuePair
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.FileStorageHelper
import com.example.bikesupport.util.UiState
import java.io.File
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ScaffoldDefaults

@Composable
fun AdminProductScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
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

    deletingProduct?.let { product ->
        ConfirmActionDialog(
            title = "Hapus Produk?",
            message = "Produk \"${product.name}\" akan dihapus permanen. Produk yang sudah tercatat pada riwayat pesanan tidak dapat dihapus.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteProduct(product.id)
                deletingProduct = null
            },
            onDismiss = { deletingProduct = null }
        )
    }

    Scaffold(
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
                    IconButton(
                        onClick = {
                            viewModel.loadProducts()
                            viewModel.loadCategories()
                        }
                    ) {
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
                    if (categories.isEmpty()) {
                        viewModel.loadCategories()
                    }
                    editingProduct = null
                    viewModel.resetActionState()
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_product)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_product_hint)) },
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
                    onSearch = { viewModel.loadProducts(searchQuery) }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            when (val state = productsState) {
                is UiState.Loading, is UiState.Idle -> {
                    LoadingView()
                }
                is UiState.Error -> {
                    ErrorView(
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
                            items(items = state.data, key = { it.id }) { product ->
                                ProductItemCard(
                                    product = product,
                                    onEditClick = {
                                        if (categories.isEmpty()) {
                                            viewModel.loadCategories()
                                        }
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

@Composable
private fun ProductItemCard(
    product: ProductDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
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
                Box(
                    modifier = Modifier
                        .size(72.dp)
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
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (product.categoryName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = product.categoryName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(product.price),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = "Stok: ${product.stock}",
                            type = if (product.isLowStock) BadgeType.ERROR else BadgeType.SUCCESS
                        )
                        StatusBadge(
                            text = "Min: ${product.minStock}",
                            type = BadgeType.NEUTRAL
                        )
                    }
                }

                Column {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.edit_product),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (product.attributes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
}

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
        val initialSpecs: List<KeyValuePair> = initialProduct?.attributes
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProduct == null) {
                    stringResource(R.string.add_product)
                } else {
                    stringResource(R.string.edit_product)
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Belum ada foto",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (previewModel == null) {
                            stringResource(R.string.btn_pick_photo)
                        } else {
                            stringResource(R.string.btn_change_photo)
                        }
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.product_name_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.product_category_label)) },
                        placeholder = { Text("Pilih kategori") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(enabled = !isLoading && categories.isNotEmpty()) {
                                dropdownExpanded = true
                            }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategoryId = category.id
                                    dropdownExpanded = false
                                    localError = null
                                    onClearServerError()
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = input.filter { it.isDigit() || it == '.' }
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.product_price_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { input ->
                            stockText = input.filter { it.isDigit() }
                            localError = null
                            onClearServerError()
                        },
                        label = { Text(stringResource(R.string.product_stock_label)) },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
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
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.product_desc_label)) },
                    maxLines = 3,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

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
                    val parsedPrice = priceText.toDoubleOrNull()
                    val parsedStock = stockText.toIntOrNull()
                    val parsedMinStock = minStockText.toIntOrNull()
                    val nonEmptySpecs = specRows.filter {
                        it.key.isNotBlank() || it.value.isNotBlank()
                    }
                    val hasIncompleteSpec = nonEmptySpecs.any {
                        it.key.isBlank() || it.value.isBlank()
                    }

                    when {
                        name.trim().isBlank() -> localError = errNameRequired
                        selectedCategoryId <= 0 -> localError = errCategoryRequired
                        parsedPrice == null || parsedPrice <= 0.0 -> localError = errPriceInvalid
                        parsedStock == null || parsedStock < 0 -> localError = errStockInvalid
                        parsedMinStock == null || parsedMinStock < 0 -> localError = errMinStockInvalid
                        hasIncompleteSpec -> localError = errSpecIncomplete
                        else -> {
                            localError = null
                            val attrRequests = nonEmptySpecs.map { pair ->
                                ProductAttributeRequest(
                                    attributeKey = pair.key.trim(),
                                    attributeValue = pair.value.trim()
                                )
                            }
                            onSave(
                                name,
                                description,
                                selectedCategoryId,
                                parsedPrice,
                                parsedStock,
                                parsedMinStock,
                                attrRequests,
                                selectedImageFile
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

private fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}