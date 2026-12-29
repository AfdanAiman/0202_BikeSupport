package com.example.bikesupport.ui.admin.order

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.remote.dto.OrderStatus
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
import com.example.bikesupport.ui.common.BikeInfoBanner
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
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.ui.theme.StatusSuccess
import com.example.bikesupport.ui.theme.StatusSuccessContainer
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Daftar status yang menandakan stok produk sudah terpotong di gudang.
 * Dipakai untuk menampilkan peringatan otomatis saat Admin mengubah status pesanan.
 */
private val STOCK_DEDUCTED_STATUSES = setOf(
    OrderStatus.PROCESSING,
    OrderStatus.COMPLETED
)

/**
 * Layar Kelola Pesanan & Verifikasi Pembayaran Admin (memenuhi REQ-ORD-01 s.d. REQ-ORD-05).
 *
 * Cara kerja & kepatuhan SRS:
 * - Mendukung pencarian nama, email, alamat, atau ID pesanan serta filter 4 status resmi SRS
 *   (`Menunggu Konfirmasi`, `Diproses`, `Selesai`, `Dibatalkan`) tanpa status `Dikirim`.
 * - Menjaga transisi status ketat melalui `OrderStatus.selectableStatuses(order.status)` dan
 *   hanya mengizinkan tombol hapus pada pesanan berstatus `Dibatalkan` (`order.canBeDeleted`).
 * - Dapat tampil baik sebagai tab utama (`onNavigateBack == null`) maupun layar mandiri.
 */
@Composable
fun AdminOrderScreen(
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: AdminOrderViewModel = viewModel(
        factory = AdminOrderViewModel.provideFactory(context)
    )

    val ordersState by viewModel.ordersState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()

    var managingOrder by remember { mutableStateOf<OrderDto?>(null) }
    var deletingOrder by remember { mutableStateOf<OrderDto?>(null) }

    // Merespons hasil aksi ubah status atau hapus pesanan dari server.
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

    // Modal Detail & Verifikasi Pembayaran sesuai frame Figma `05 / Verifikasi Pembayaran`.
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

    // Dialog konfirmasi hapus permanen khusus pesanan berstatus Dibatalkan (REQ-ORD-05).
    deletingOrder?.let { order ->
        ConfirmActionDialog(
            title = "Hapus pesanan #${order.id}?",
            message = "Pesanan milik ${order.customerName} yang berstatus Dibatalkan akan dihapus permanen.",
            warningText = "Data transaksi beserta foto bukti transfernya tidak dapat dikembalikan.",
            confirmText = "Hapus pesanan",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteOrder(order.id)
                deletingOrder = null
            },
            onDismiss = { deletingOrder = null }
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
                title = stringResource(R.string.title_admin_orders),
                onNavigateBack = onNavigateBack,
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
            // Kolom pencarian & filter 4 status resmi SRS sesuai Figma `05 / Kelola Pesanan`.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_order_hint),
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.loadOrders(searchQuery, statusFilter)
                    }
                )
            }

            AdminOrderStatusChips(
                selectedStatus = statusFilter,
                onSelectStatus = viewModel::onStatusFilterChange
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (val state = ordersState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Pesanan belum dapat dimuat",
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
                            icon = Icons.Outlined.ReceiptLong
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daftar pesanan",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BikeOnSurfaceLight
                                    )
                                    Text(
                                        text = "${state.data.size} ditampilkan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikeOnSurfaceVariantLight
                                    )
                                }
                            }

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

/**
 * Deretan chip filter status pesanan horizontal untuk Admin (`Semua` + 4 status resmi SRS).
 */
@Composable
private fun AdminOrderStatusChips(
    selectedStatus: String?,
    onSelectStatus: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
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
 * Kartu 1 pesanan pada layar Kelola Pesanan Admin sesuai frame Figma `05 / Kelola Pesanan`.
 *
 * Susunan elemen:
 * 1. Nomor pesanan & tanggal + badge status pastel.
 * 2. Baris identitas pelanggan (ikon lingkaran lembut, nama, dan email).
 * 3. Kotak `ALAMAT TUJUAN` berlatar lembut agar alamat mudah dipindai Admin.
 * 4. Baris total item/nominal Rupiah (kiri) + badge `Bukti Ada`/`Belum Bayar` (kanan).
 * 5. Baris aksi bawah: tombol `Hapus` (khusus `Dibatalkan`) dan tombol `Detail & Ubah Status`.
 */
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

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onManageClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pesanan #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                if (formattedDate.isNotBlank()) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(
                text = order.status,
                type = orderStatusBadgeType(order.status)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Identitas pelanggan pemesan.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(BikeBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BikeOnSurfaceLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (order.customerEmail.isNotBlank()) {
                    Text(
                        text = order.customerEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Kotak Alamat Tujuan sesuai frame Figma `05 / Kelola Pesanan`.
        if (order.shippingAddress.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BikeSurfaceVariantLight.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = "ALAMAT TUJUAN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceVariantLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = order.shippingAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceLight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${order.totalItemQuantity} item (${order.items.size} produk)",
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight
                )
                Text(
                    text = formatAdminOrderRupiah(order.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeBluePrimary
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

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            color = BikeBorderLight
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (order.canBeDeleted) {
                TextButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = StatusError,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_delete),
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusError
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            OutlinedButton(
                onClick = onManageClick,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BikeBluePrimary.copy(alpha = 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BikeBlueSoft.copy(alpha = 0.65f),
                    contentColor = BikeBluePrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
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

/**
 * Dialog Detail Pesanan & Verifikasi Pembayaran sesuai frame Figma `05 / Verifikasi Pembayaran`.
 *
 * Cara kerja & aturan SRS (`REQ-ORD-03`, `REQ-ORD-04`):
 * - Menampilkan rincian item, alamat, pratinjau foto bukti transfer (ketuk untuk zoom penuh),
 *   dan nominal total agar Admin dapat mencocokkan pembayaran sebelum memproses pesanan.
 * - Pilihan status diambil secara dinamis dari `OrderStatus.selectableStatuses(order.status)`
 *   sehingga status tidak bisa melompat (mis. `Menunggu Konfirmasi` tidak bisa langsung ke `Selesai`).
 * - Menampilkan banner peringatan sinkronisasi stok otomatis saat Admin memilih transisi yang
 *   memotong stok (`-> Diproses`) atau mengembalikan stok (`Diproses -> Dibatalkan`).
 */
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
    val formattedDate = remember(order.createdAt) {
        formatOrderDateTime(order.createdAt)
    }
    val selectableStatuses = remember(order.status) {
        OrderStatus.selectableStatuses(order.status)
    }

    var selectedStatus by rememberSaveable(order.id) {
        mutableStateOf(order.status)
    }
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

    // Deteksi apakah perpindahan status yang dipilih akan memicu pemotongan atau pengembalian stok otomatis.
    val wasDeducted = order.status in STOCK_DEDUCTED_STATUSES
    val willBeDeducted = selectedStatus in STOCK_DEDUCTED_STATUSES
    val stockSyncNotice = when {
        !wasDeducted && willBeDeducted ->
            "Status Diproses mengurangi stok produk dari gudang dan mencatat mutasi KELUAR otomatis."
        wasDeducted && !willBeDeducted ->
            "Membatalkan pesanan ini akan mengembalikan stok produk ke gudang sebagai mutasi MASUK."
        else -> null
    }

    if (showFullProofDialog && proofUrl != null) {
        AdminPaymentProofZoomDialog(
            orderId = order.id,
            proofUrl = proofUrl,
            onDismiss = { showFullProofDialog = false }
        )
    }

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
                // Header modal Detail Pesanan.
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
                                text = stringResource(R.string.order_detail_title),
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

                // Isi detail pesanan & form ubah status yang dapat digulir.
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header ringkas nomor pesanan, status saat ini, tanggal, dan nama pemesan.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pesanan #${order.id}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikeOnSurfaceLight
                            )
                            val metaLine = buildString {
                                if (formattedDate.isNotBlank()) append(formattedDate)
                                if (order.customerName.isNotBlank()) {
                                    if (isNotEmpty()) append(" · ")
                                    append(order.customerName)
                                }
                            }
                            if (metaLine.isNotBlank()) {
                                Text(
                                    text = metaLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BikeOnSurfaceVariantLight
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(
                            text = order.status,
                            type = orderStatusBadgeType(order.status)
                        )
                    }

                    // Kartu 1: Daftar item pesanan & alamat pengiriman.
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        order.items.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BikeBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Inventory2,
                                        contentDescription = null,
                                        tint = BikeBluePrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.productName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BikeOnSurfaceLight
                                    )
                                    Text(
                                        text = "${item.quantity} x ${formatAdminOrderRupiah(item.price)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikeOnSurfaceVariantLight
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatAdminOrderRupiah(item.subtotal),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BikeBluePrimary
                                )
                            }
                            if (index < order.items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = BikeBorderLight.copy(alpha = 0.7f)
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = BikeBorderLight
                        )

                        Text(
                            text = "Alamat pengiriman",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = BikeOnSurfaceLight
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = order.shippingAddress.ifBlank { "-" },
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                    }

                    // Kartu 2: Bukti Transfer Bank + Nominal untuk verifikasi (REQ-ORD-03).
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bukti transfer bank",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikeOnSurfaceLight
                            )
                            StatusBadge(
                                text = if (order.hasPaymentProof) "Bukti Terunggah" else "Belum Bayar",
                                type = if (order.hasPaymentProof) BadgeType.INFO else BadgeType.WARNING
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BikeSurfaceVariantLight)
                                .border(1.dp, BikeBorderLight, RoundedCornerShape(14.dp))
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
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.58f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ZoomIn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Perbesar",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = null,
                                        tint = BikeOnSurfaceVariantLight,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.order_no_payment_proof),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikeOnSurfaceVariantLight
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nominal pesanan",
                                style = MaterialTheme.typography.bodySmall,
                                color = BikeOnSurfaceVariantLight
                            )
                            Text(
                                text = formatAdminOrderRupiah(order.totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BikeBluePrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cocokkan bukti unggahan dengan nominal pesanan sebelum mengubah status.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                    }

                    // Kartu 3: Ubah Status Pesanan (transisi ketat SRS) & Atribut Pengiriman.
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "Ubah status pesanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BikeOnSurfaceLight
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (order.isFinalStatus) {
                            BikeInfoBanner(
                                text = "Status pesanan sudah final (${order.status}) dan tidak dapat diubah lagi.",
                                type = BadgeType.NEUTRAL
                            )
                        } else {
                            // Pilihan status berbentuk tombol pil selektif sesuai Figma `05 / Verifikasi Pembayaran`.
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(selectableStatuses) { statusOption ->
                                    val isSelected = selectedStatus == statusOption
                                    val isCancelOption = statusOption == OrderStatus.CANCELLED
                                    val isCompleteOption = statusOption == OrderStatus.COMPLETED

                                    val activeBg = when {
                                        isCancelOption -> StatusErrorContainer
                                        isCompleteOption -> StatusSuccessContainer
                                        else -> BikeBlueSoft
                                    }
                                    val activeFg = when {
                                        isCancelOption -> StatusError
                                        isCompleteOption -> StatusSuccess
                                        else -> BikeBluePrimary
                                    }

                                    Surface(
                                        onClick = {
                                            selectedStatus = statusOption
                                            localError = null
                                            onClearServerError()
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) activeBg else BikeSurfaceLight,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) activeFg else BikeBorderLight
                                        )
                                    ) {
                                        Text(
                                            text = statusOption,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) activeFg else BikeOnSurfaceVariantLight,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            if (stockSyncNotice != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                BikeInfoBanner(
                                    text = stockSyncNotice,
                                    type = if (willBeDeducted) BadgeType.INFO else BadgeType.WARNING
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = BikeBorderLight
                        )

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
                    }

                    if (!displayedError.isNullOrBlank()) {
                        BikeInfoBanner(
                            text = displayedError,
                            type = BadgeType.ERROR
                        )
                    }
                }

                // Footer tombol simpan status penuh lebar sesuai Figma.
                Surface(color = BikeSurfaceLight) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BikeBorderLight)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            BikePrimaryButton(
                                text = "Simpan status",
                                isLoading = isLoading,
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
 * Dialog zoom penuh untuk memeriksa detail bukti transfer di sisi Admin.
 */
@Composable
private fun AdminPaymentProofZoomDialog(
    orderId: Int,
    proofUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = BikeSurfaceLight,
            border = BorderStroke(1.dp, BikeBorderLight),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VERIFIKASI PEMBAYARAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikeBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bukti Transfer #$orderId",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BikeOnSurfaceLight
                        )
                    }
                    TopBarCircleIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Tutup",
                        onClick = onDismiss,
                        containerColor = BikeSurfaceVariantLight,
                        contentColor = BikeOnSurfaceVariantLight
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BikeSurfaceVariantLight)
                        .border(1.dp, BikeBorderLight, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = proofUrl,
                        contentDescription = "Bukti transfer pesanan #$orderId",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

/**
 * Memetakan 4 status pesanan SRS ke warna semantik `BadgeType`.
 */
private fun orderStatusBadgeType(status: String): BadgeType {
    return when (status) {
        OrderStatus.WAITING_CONFIRMATION -> BadgeType.WARNING
        OrderStatus.PROCESSING -> BadgeType.INFO
        OrderStatus.COMPLETED -> BadgeType.SUCCESS
        OrderStatus.CANCELLED -> BadgeType.ERROR
        else -> BadgeType.NEUTRAL
    }
}

/**
 * Memformat nilai nominal Double menjadi format Rupiah lokal Indonesia tanpa desimal.
 */
private fun formatAdminOrderRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

/**
 * Mengubah timestamp ISO-8601 UTC dari backend menjadi format lokal `"dd MMM yyyy, HH:mm"`.
 */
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
        }
    }
    return raw.take(16).replace("T", " ")
}