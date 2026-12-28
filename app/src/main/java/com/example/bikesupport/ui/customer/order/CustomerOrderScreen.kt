package com.example.bikesupport.ui.customer.order

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.remote.dto.OrderStatus
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun CustomerOrderScreen(
    onOrderClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel: CustomerOrderViewModel = viewModel(
        factory = CustomerOrderViewModel.provideFactory(context)
    )

    val ordersState by viewModel.ordersState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadOrders()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_customer_orders),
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_customer_order_hint)) },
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
                    onSearch = { focusManager.clearFocus() }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            LazyRow(
                contentPadding = PaddingValues(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = 4.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OrderStatusFilterChip(
                        label = "Semua",
                        selected = statusFilter == null,
                        onClick = { viewModel.onStatusFilterChange(null) }
                    )
                }
                items(OrderStatus.ALL) { status ->
                    OrderStatusFilterChip(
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
                            title = stringResource(R.string.customer_order_empty_title),
                            subtitle = when {
                                searchQuery.isNotBlank() && statusFilter != null ->
                                    "Tidak ada pesanan \"$statusFilter\" yang cocok dengan \"$searchQuery\"."
                                searchQuery.isNotBlank() ->
                                    "Tidak ada pesanan yang cocok dengan \"$searchQuery\"."
                                statusFilter != null ->
                                    "Tidak ada pesanan dengan status \"$statusFilter\"."
                                else -> stringResource(R.string.customer_order_empty_subtitle)
                            },
                            icon = Icons.Default.ReceiptLong
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_medium),
                                end = dimensionResource(R.dimen.padding_medium),
                                top = 4.dp,
                                bottom = dimensionResource(R.dimen.padding_large)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = state.data, key = { it.id }) { order ->
                                CustomerOrderCard(
                                    order = order,
                                    onClick = { onOrderClick(order.id) }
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
private fun OrderStatusFilterChip(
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
private fun CustomerOrderCard(
    order: OrderDto,
    onClick: () -> Unit
) {
    val formattedDate = remember(order.createdAt) {
        formatCustomerOrderDateTime(order.createdAt)
    }
    val itemSummary = remember(order.items) {
        val first = order.items.firstOrNull()?.productName ?: "Sparepart"
        if (order.items.size > 1) "$first +${order.items.size - 1} produk lainnya" else first
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                    type = customerOrderBadgeType(order.status)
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
                text = itemSummary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${order.totalItemQuantity} item",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Belanja",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCustomerOrderRupiah(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = if (order.hasPaymentProof) "Bukti Terunggah" else "Belum Bayar",
                        type = if (order.hasPaymentProof) BadgeType.INFO else BadgeType.WARNING
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

internal fun customerOrderBadgeType(status: String): BadgeType {
    return when (status) {
        OrderStatus.WAITING_CONFIRMATION -> BadgeType.WARNING
        OrderStatus.PROCESSING -> BadgeType.INFO
        OrderStatus.COMPLETED -> BadgeType.SUCCESS
        OrderStatus.CANCELLED -> BadgeType.ERROR
        else -> BadgeType.NEUTRAL
    }
}

internal fun formatCustomerOrderRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

internal fun formatCustomerOrderDateTime(raw: String?): String {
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
        }
    }
    return raw.take(16).replace("T", " ")
}