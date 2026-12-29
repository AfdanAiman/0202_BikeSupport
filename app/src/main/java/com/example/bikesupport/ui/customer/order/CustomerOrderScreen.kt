package com.example.bikesupport.ui.customer.order

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
import com.example.bikesupport.ui.common.BikeSearchField
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Layar Riwayat Pesanan Customer (memenuhi REQ-CUST-04).
 *
 * Cara kerja & alur Lifecycle + MVVM:
 * - Memasang `LifecycleEventObserver` lewat `DisposableEffect` agar setiap kali pengguna kembali
 *   dari `CustomerOrderDetailScreen` (`ON_RESUME`), daftar pesanan otomatis dimuat ulang sehingga
 *   status pembayaran atau pembatalan langsung terbarui.
 * - Mendukung pencarian berdasarkan nama produk maupun status pesanan, serta filter 4 status resmi
 *   SRS (`Menunggu Konfirmasi`, `Diproses`, `Selesai`, `Dibatalkan`).
 */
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

    // `DisposableEffect` dipakai untuk side-effect yang butuh pembersihan (`onDispose`)
    // agar observer lifecycle dilepas saat layar keluar komposisi dan tidak menyebabkan memory leak.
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
        containerColor = BikeBackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_customer_orders),
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadOrders() }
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
            // Header bagian + kolom pencarian produk/status sesuai frame Figma `05 / Riwayat Pesanan`.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BikeSectionHeader(
                    eyebrow = "TRANSAKSI",
                    title = "Riwayat pesanan",
                    subtitle = "Lihat status dan pembayaran pesanan Anda."
                )

                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_customer_order_hint),
                    onSearch = { focusManager.clearFocus() }
                )
            }

            // Filter 4 status SRS secara horizontal dengan komponen pill seragam.
            CustomerOrderStatusChips(
                selectedStatus = statusFilter,
                onSelectStatus = viewModel::onStatusFilterChange
            )

            Spacer(modifier = Modifier.height(6.dp))

            when (val state = ordersState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Riwayat pesanan belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadOrders() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.customer_order_empty_title),
                            subtitle = buildEmptyOrderSubtitle(
                                searchQuery = searchQuery,
                                statusFilter = statusFilter,
                                defaultSubtitle = stringResource(R.string.customer_order_empty_subtitle)
                            ),
                            icon = Icons.Outlined.ReceiptLong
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

/**
 * Deretan chip filter status pesanan Customer (`Semua` + 4 status resmi dari `OrderStatus.ALL`).
 */
@Composable
private fun CustomerOrderStatusChips(
    selectedStatus: String?,
    onSelectStatus: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            BikeFilterChip(
                label = "Semua",
                selected = selectedStatus == null,
                onClick = { onSelectStatus(null) }
            )
        }
        items(OrderStatus.ALL) { status ->
            BikeFilterChip(
                label = status,
                selected = selectedStatus == status,
                onClick = { onSelectStatus(status) }
            )
        }
    }
}

/**
 * Kartu ringkasan 1 pesanan pada layar Riwayat Pesanan sesuai frame Figma `05 / Riwayat Pesanan`.
 *
 * Susunan elemen:
 * 1. Baris atas: nomor pesanan (`Pesanan #ID`) + badge status pesanan pastel.
 * 2. Tanggal transaksi yang sudah diformat ke zona waktu perangkat.
 * 3. Ringkasan item pertama + jumlah total barang dalam kotak ikon lembut.
 * 4. Baris bawah: nominal total biru di kiri, serta badge status bukti bayar + chevron di kanan.
 */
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

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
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
                color = BikeOnSurfaceLight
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
                color = BikeOnSurfaceVariantLight
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BikeBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = itemSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BikeOnSurfaceLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${order.totalItemQuantity} item",
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = BikeBorderLight
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatCustomerOrderRupiah(order.totalAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeBluePrimary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(
                    text = if (order.hasPaymentProof) "Bukti Terunggah" else "Belum Bayar",
                    type = if (order.hasPaymentProof) BadgeType.INFO else BadgeType.WARNING
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = BikeOnSurfaceVariantLight,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Menyusun pesan subjudul empty state yang kontekstual berdasarkan apakah pengguna sedang
 * mengaktifkan pencarian, filter status, keduanya, atau memang belum pernah bertransaksi.
 */
private fun buildEmptyOrderSubtitle(
    searchQuery: String,
    statusFilter: String?,
    defaultSubtitle: String
): String {
    return when {
        searchQuery.isNotBlank() && statusFilter != null ->
            "Tidak ada pesanan \"$statusFilter\" yang cocok dengan \"$searchQuery\"."
        searchQuery.isNotBlank() ->
            "Tidak ada pesanan yang cocok dengan \"$searchQuery\"."
        statusFilter != null ->
            "Tidak ada pesanan dengan status \"$statusFilter\"."
        else -> defaultSubtitle
    }
}

/**
 * Memetakan 4 string status pesanan resmi SRS ke warna semantik `BadgeType`.
 * Dibuat `internal` agar dipakai ulang oleh `CustomerOrderDetailScreen.kt` di package yang sama.
 */
internal fun customerOrderBadgeType(status: String): BadgeType {
    return when (status) {
        OrderStatus.WAITING_CONFIRMATION -> BadgeType.WARNING
        OrderStatus.PROCESSING -> BadgeType.INFO
        OrderStatus.COMPLETED -> BadgeType.SUCCESS
        OrderStatus.CANCELLED -> BadgeType.ERROR
        else -> BadgeType.NEUTRAL
    }
}

/**
 * Memformat angka Double menjadi mata uang Rupiah lokal Indonesia tanpa desimal.
 * Dipakai bersama oleh `CustomerOrderScreen` dan `CustomerOrderDetailScreen`.
 */
internal fun formatCustomerOrderRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

/**
 * Mengubah timestamp ISO-8601 UTC dari backend PostgreSQL/Sequelize menjadi format lokal
 * `"dd MMM yyyy, HH:mm"` agar mudah dibaca pengguna.
 */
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