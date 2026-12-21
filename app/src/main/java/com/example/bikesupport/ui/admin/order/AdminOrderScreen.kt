package com.example.bikesupport.ui.admin.order

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.remote.dto.OrderStatus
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val STOCK_DEDUCTED_STATUSES = setOf(
    OrderStatus.PROCESSING,
    OrderStatus.SHIPPED,
    OrderStatus.COMPLETED
)

@Composable
fun AdminOrderScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val viewModel: AdminOrderViewModel = viewModel(
        factory = AdminOrderViewModel.provideFactory(context)
    )

    val ordersState by viewModel.ordersState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()

    var managingOrder by remember { mutableStateOf<OrderDto?>(null) }
    var deletingOrder by remember { mutableStateOf<OrderDto?>(null) }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                managingOrder = null
                deletingOrder = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                if (managingOrder == null) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    deletingOrder = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Dialog Detail, Verifikasi Bukti Transfer, & Ubah Status (REQ-ORD-03, REQ-ORD-04)
    managingOrder?.let { order ->
        OrderDetailManageDialog(
            order = order,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { newStatus, extraAttributes ->
                viewModel.updateOrder(
                    orderId = order.id,
                    status = newStatus,
                    extraAttributes = extraAttributes
                )
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    managingOrder = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Pesanan Dibatalkan (REQ-ORD-05)
    deletingOrder?.let { order ->
        ConfirmActionDialog(
            title = "Hapus Pesanan #${order.id}?",
            message = "Pesanan milik ${order.customerName} yang berstatus Dibatalkan akan dihapus permanen beserta foto bukti transfernya.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteOrder(order.id)
                deletingOrder = null
            },
            onDismiss = { deletingOrder = null }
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
                title = stringResource(R.string.title_admin_orders),
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadOrders() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pencarian Nama / Email / Alamat / ID Pesanan (REQ-ORD-02)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_order_hint)) },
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
                    onSearch = { viewModel.loadOrders(searchQuery, statusFilter) }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            // Filter Status Pesanan (REQ-ORD-02)
            LazyRow(
                contentPadding = PaddingValues(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = 4.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    StatusFilterButton(
                        label = "Semua",
                        selected = statusFilter == null,
                        onClick = { viewModel.onStatusFilterChange(null) }
                    )
                }
                items(OrderStatus.ALL) { status ->
                    StatusFilterButton(
                        label = status,
                        selected = statusFilter == status,
                        onClick = { viewModel.onStatusFilterChange(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (val state = ordersState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadOrders() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_order_title),
                            subtitle = if (searchQuery.isNotBlank() || statusFilter != null) {
                                "Tidak ditemukan pesanan sesuai pencarian atau filter yang dipilih."
                            } else {
                                stringResource(R.string.empty_order_subtitle)
                            },
                            icon = Icons.Default.ReceiptLong
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_medium),
                                end = dimensionResource(R.dimen.padding_medium),
                                top = dimensionResource(R.dimen.padding_small),
                                bottom = dimensionResource(R.dimen.padding_large)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = state.data, key = { it.id }) { order ->
                                OrderItemCard(
                                    order = order,
                                    onManageClick = {
                                        managingOrder = order
                                        viewModel.resetActionState()
                                    },
                                    onDeleteClick = {
                                        deletingOrder = order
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
private fun StatusFilterButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun OrderItemCard(
    order: OrderDto,
    onManageClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val formattedDate = remember(order.createdAt) {
        formatOrderDateTime(order.createdAt)
    }
    val extraTags = remember(order.extraAttributes) {
        order.extractExtraAttributesDisplay()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onManageClick() },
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pesanan #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusBadge(
                    text = order.status,
                    type = orderStatusBadgeType(order.status)
                )
            }

            if (formattedDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = order.customerName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (order.customerEmail.isNotBlank()) {
                Text(
                    text = order.customerEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (order.shippingAddress.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = order.shippingAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.totalItemQuantity} item (${order.items.size} produk)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatRupiah(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                StatusBadge(
                    text = if (order.hasPaymentProof) "Bukti Ada" else "Belum Bayar",
                    type = if (order.hasPaymentProof) BadgeType.INFO else BadgeType.WARNING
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

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (order.canBeDeleted) {
                    TextButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.btn_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                OutlinedButton(
                    onClick = onManageClick,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_manage_order),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderDetailManageDialog(
    order: OrderDto,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (status: String, extraAttributes: Map<String, String>?) -> Unit,
    onDismiss: () -> Unit
) {
    val proofUrl = remember(order.paymentProofUrl) {
        RetrofitClient.resolveImageUrl(order.paymentProofUrl)
    }

    var selectedStatus by rememberSaveable(order.id) {
        mutableStateOf(order.status)
    }
    var statusDropdownExpanded by remember { mutableStateOf(false) }
    var showFullProofDialog by remember { mutableStateOf(false) }

    var extraRows by remember(order.id) {
        val initialRows = order.extractExtraAttributesMap().entries.map { (k, v) ->
            KeyValuePair(key = k, value = v)
        }
        mutableStateOf(initialRows)
    }
    var localError by rememberSaveable(order.id) {
        mutableStateOf<String?>(null)
    }

    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)
    val displayedError = localError ?: serverError

    // Info dampak sinkronisasi stok saat status berubah
    val wasDeducted = order.status in STOCK_DEDUCTED_STATUSES
    val willBeDeducted = selectedStatus in STOCK_DEDUCTED_STATUSES
    val stockSyncNotice = when {
        !wasDeducted && willBeDeducted ->
            "Stok produk pada pesanan ini akan otomatis dipotong dari gudang dan dicatat di Riwayat Mutasi."
        wasDeducted && !willBeDeducted ->
            "Stok produk pada pesanan ini akan otomatis dikembalikan ke gudang sebagai mutasi MASUK."
        else -> null
    }

    if (showFullProofDialog && proofUrl != null) {
        AlertDialog(
            onDismissRequest = { showFullProofDialog = false },
            title = { Text("Bukti Transfer — Pesanan #${order.id}") },
            text = {
                AsyncImage(
                    model = proofUrl,
                    contentDescription = "Bukti transfer pesanan #${order.id}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                )
            },
            confirmButton = {
                TextButton(onClick = { showFullProofDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "${stringResource(R.string.order_detail_title)} #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = order.customerName + if (order.customerEmail.isNotBlank()) " (${order.customerEmail})" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                // Alamat Pengiriman
                Text(
                    text = "Alamat Pengiriman",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = order.shippingAddress.ifBlank { "-" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                // Daftar Item Pesanan
                Text(
                    text = stringResource(R.string.order_items_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${item.quantity} x ${formatRupiah(item.price)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatRupiah(item.subtotal),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total Pembayaran",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatRupiah(order.totalAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                HorizontalDivider()

                // Pratinjau Foto Bukti Transfer (REQ-ORD-03)
                Text(
                    text = stringResource(R.string.order_payment_proof_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = proofUrl != null) {
                            showFullProofDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (proofUrl != null) {
                        AsyncImage(
                            model = proofUrl,
                            contentDescription = "Bukti transfer",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.order_no_payment_proof),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (proofUrl != null) {
                    Text(
                        text = "Ketuk gambar bukti transfer untuk memperbesar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()

                // Dropdown Ubah Status Pesanan (REQ-ORD-04)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedStatus,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.order_status_label)) },
                        trailingIcon = {
                            if (!order.isFinalStatus) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        },
                        enabled = !isLoading && !order.isFinalStatus,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!order.isFinalStatus) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(enabled = !isLoading) {
                                    statusDropdownExpanded = true
                                }
                        )
                        DropdownMenu(
                            expanded = statusDropdownExpanded,
                            onDismissRequest = { statusDropdownExpanded = false }
                        ) {
                            OrderStatus.ALL.forEach { statusOption ->
                                DropdownMenuItem(
                                    text = { Text(statusOption) },
                                    onClick = {
                                        selectedStatus = statusOption
                                        statusDropdownExpanded = false
                                        localError = null
                                        onClearServerError()
                                    }
                                )
                            }
                        }
                    }
                }

                if (order.isFinalStatus) {
                    Text(
                        text = "Status pesanan sudah final (${order.status}) dan tidak dapat diubah lagi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (stockSyncNotice != null) {
                    Text(
                        text = stockSyncNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Atribut Tambahan (misal Kurir / No. Resi / Catatan Admin)
                DynamicKeyValueInput(
                    items = extraRows,
                    onItemsChange = { updated ->
                        extraRows = updated
                        localError = null
                        onClearServerError()
                    },
                    title = stringResource(R.string.order_extra_title),
                    keyLabel = stringResource(R.string.order_extra_key_label),
                    valueLabel = stringResource(R.string.order_extra_value_label),
                    addButtonText = stringResource(R.string.btn_add_order_attr),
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
                    val nonEmptyRows = extraRows.filter {
                        it.key.isNotBlank() || it.value.isNotBlank()
                    }
                    val hasIncompleteRow = nonEmptyRows.any {
                        it.key.isBlank() || it.value.isBlank()
                    }

                    if (hasIncompleteRow) {
                        localError = errAttrIncomplete
                    } else {
                        localError = null
                        val attrMap = linkedMapOf<String, String>()
                        nonEmptyRows.forEach { pair ->
                            attrMap[pair.key.trim()] = pair.value.trim()
                        }
                        onSave(
                            selectedStatus,
                            attrMap.takeIf { it.isNotEmpty() }
                        )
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

private fun orderStatusBadgeType(status: String): BadgeType {
    return when (status) {
        OrderStatus.WAITING_CONFIRMATION -> BadgeType.WARNING
        OrderStatus.PROCESSING -> BadgeType.INFO
        OrderStatus.SHIPPED -> BadgeType.INFO
        OrderStatus.COMPLETED -> BadgeType.SUCCESS
        OrderStatus.CANCELLED -> BadgeType.ERROR
        else -> BadgeType.NEUTRAL
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

private fun formatOrderDateTime(raw: String?): String {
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