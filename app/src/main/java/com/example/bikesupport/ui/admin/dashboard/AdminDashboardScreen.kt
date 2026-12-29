package com.example.bikesupport.ui.admin.dashboard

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.ui.theme.StatusSuccess
import com.example.bikesupport.ui.theme.StatusSuccessContainer
import com.example.bikesupport.ui.theme.StatusWarning
import com.example.bikesupport.ui.theme.StatusWarningContainer
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.util.Locale

/**
 * Layar Dashboard Operasional Admin (memenuhi REQ-DASH-01).
 *
 * Cara kerja & alur Lifecycle + MVVM:
 * - Menggunakan `DisposableEffect(lifecycleOwner)` untuk memantau event `ON_RESUME`. Setiap kali
 *   Admin kembali dari halaman Produk, Stok, atau Pesanan, `viewModel.loadDashboard()` dipanggil
 *   otomatis agar angka omzet, jumlah pesanan, dan daftar stok menipis selalu sinkron.
 * - Mengamati `dashboardState` bertipe `UiState<AdminDashboardSummary>` dan merender 3 kondisi
 *   secara eksplisit: `Loading`, `Error` (dengan tombol Coba Lagi), dan `Success`.
 */
@Composable
fun AdminDashboardScreen(
    adminName: String,
    onNavigateToCategories: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToUsers: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel: AdminDashboardViewModel = viewModel(
        factory = AdminDashboardViewModel.provideFactory(context)
    )

    val dashboardState by viewModel.dashboardState.collectAsState()

    // Observer lifecycle dilepas otomatis di `onDispose` agar tidak terjadi kebocoran memori.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDashboard()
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
                title = stringResource(R.string.nav_dashboard),
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadDashboard() }
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = dashboardState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Dashboard belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadDashboard() }
                    )
                }
                is UiState.Success -> {
                    AdminDashboardContent(
                        adminName = adminName,
                        summary = state.data,
                        onNavigateToCategories = onNavigateToCategories,
                        onNavigateToProducts = onNavigateToProducts,
                        onNavigateToStock = onNavigateToStock,
                        onNavigateToOrders = onNavigateToOrders,
                        onNavigateToUsers = onNavigateToUsers
                    )
                }
            }
        }
    }
}

/**
 * Konten utama layar Dashboard Admin yang dapat digulir sesuai frame Figma `01 / Dashboard`.
 *
 * Struktur seksi:
 * 1. Header eyebrow `ADMIN` + sapaan nama Admin + judul `Operasional toko`.
 * 2. Kartu hero Dark Navy menampilkan Total Pendapatan dari pesanan berstatus `Selesai`.
 * 3. Grid metrik 2x2 (Produk, Pesanan aktif, Stok menipis, Pesanan selesai).
 * 4. Kartu peringatan stok menipis (hijau saat aman, daftar item merah/kuning saat perlu restock).
 * 5. Grid 2 kolom pintasan cepat menuju 5 modul CRUDS Admin.
 */
@Composable
private fun AdminDashboardContent(
    adminName: String,
    summary: AdminDashboardSummary,
    onNavigateToCategories: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToUsers: () -> Unit
) {
    val greetingName = adminName.ifBlank { "Admin" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BikeSectionHeader(
            eyebrow = "ADMIN · $greetingName",
            title = "Operasional toko",
            subtitle = "Pantau penjualan, pesanan, dan stok di satu tempat."
        )

        // Kartu hero omzet Dark Navy dengan lingkaran konsentris halus sesuai Figma.
        DashboardRevenueHeroCard(
            totalRevenue = summary.totalRevenue,
            completedOrdersCount = summary.completedOrdersCount
        )

        // Seksi Ringkasan 4 metrik utama dalam grid 2x2 agar seluruh label SRS terbaca utuh.
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.dashboard_summary_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMetricCard(
                    label = "Produk",
                    value = summary.totalProductsCount.toString(),
                    subtitle = "Katalog sparepart",
                    icon = Icons.Outlined.Inventory2,
                    iconBg = BikeBlueSoft,
                    iconTint = BikeBluePrimary,
                    onClick = onNavigateToProducts,
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    label = "Pesanan aktif",
                    value = summary.activeOrdersCount.toString(),
                    subtitle = "${summary.waitingConfirmationCount} perlu konfirmasi",
                    icon = Icons.Outlined.ReceiptLong,
                    iconBg = StatusWarningContainer,
                    iconTint = StatusWarning,
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hasLowStock = summary.lowStockProducts.isNotEmpty()
                DashboardMetricCard(
                    label = "Stok menipis",
                    value = summary.lowStockProducts.size.toString(),
                    subtitle = if (hasLowStock) "Perlu restock" else "Semua aman",
                    icon = Icons.Outlined.WarningAmber,
                    iconBg = if (hasLowStock) StatusErrorContainer else StatusSuccessContainer,
                    iconTint = if (hasLowStock) StatusError else StatusSuccess,
                    highlightError = hasLowStock,
                    onClick = onNavigateToStock,
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricCard(
                    label = "Pesanan selesai",
                    value = summary.completedOrdersCount.toString(),
                    subtitle = "Transaksi sukses",
                    icon = Icons.Outlined.TaskAlt,
                    iconBg = StatusSuccessContainer,
                    iconTint = StatusSuccess,
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Kartu peringatan produk yang stoknya <= min_stock.
        LowStockAlertCard(
            lowStockProducts = summary.lowStockProducts,
            onOpenStock = onNavigateToStock
        )

        // Seksi Akses Cepat 2 kolom sesuai tata letak Figma `01 / Dashboard`.
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.dashboard_quick_actions_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardShortcutTile(
                    title = stringResource(R.string.title_admin_products),
                    icon = Icons.Outlined.Inventory2,
                    onClick = onNavigateToProducts,
                    modifier = Modifier.weight(1f)
                )
                DashboardShortcutTile(
                    title = stringResource(R.string.title_admin_categories),
                    icon = Icons.Outlined.Category,
                    onClick = onNavigateToCategories,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardShortcutTile(
                    title = stringResource(R.string.title_admin_stock),
                    icon = Icons.Outlined.SwapVert,
                    onClick = onNavigateToStock,
                    modifier = Modifier.weight(1f)
                )
                DashboardShortcutTile(
                    title = stringResource(R.string.title_admin_orders),
                    icon = Icons.Outlined.ReceiptLong,
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardShortcutTile(
                    title = stringResource(R.string.title_admin_users),
                    icon = Icons.Outlined.People,
                    onClick = onNavigateToUsers,
                    modifier = Modifier.weight(1f)
                )
                // Spacer berbobot 1f menjaga ukuran kartu Kelola Pengguna tetap setengah lebar seperti grid atasnya.
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Kartu hero Total Pendapatan berwarna Dark Navy sesuai frame Figma `01 / Dashboard`.
 * Hanya menghitung akumulasi transaksi yang sudah berstatus final `Selesai` sesuai SRS.
 */
@Composable
private fun DashboardRevenueHeroCard(
    totalRevenue: Double,
    completedOrdersCount: Int
) {
    NavyConcentricHero(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        ringCenterXFraction = 0.88f,
        ringCenterYFraction = 0.55f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalanceWallet,
                    contentDescription = null,
                    tint = Color(0xFF93C5FD),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.dashboard_revenue_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFC5D4E8)
                )
            }

            Text(
                text = formatDashboardRupiah(totalRevenue),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "${stringResource(R.string.dashboard_revenue_subtitle)} ($completedOrdersCount transaksi)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC5D4E8)
            )
        }
    }
}

/**
 * Kartu 1 metrik ringkasan pada Dashboard yang dapat diketuk untuk langsung menuju modul terkait.
 * Menerima warna ikon & flag `highlightError` agar angka stok menipis menonjol merah saat > 0.
 */
@Composable
private fun DashboardMetricCard(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightError: Boolean = false
) {
    BikeCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlightError) StatusError else BikeOnSurfaceLight
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = BikeOnSurfaceVariantLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Kartu peringatan stok menipis sesuai desain Figma `01 / Dashboard`.
 * - Jika `lowStockProducts` kosong: menampilkan banner hijau lembut ("Tidak ada stok menipis").
 * - Jika ada produk menipis/habis: menampilkan maksimal 4 produk prioritas teratas beserta badge
 *   merah (`Habis`) atau kuning (`Sisa X`) serta tautan menuju layar Kelola Stok.
 */
@Composable
private fun LowStockAlertCard(
    lowStockProducts: List<ProductDto>,
    onOpenStock: () -> Unit
) {
    if (lowStockProducts.isEmpty()) {
        BikeCard(
            cornerRadius = 16.dp,
            containerColor = StatusSuccessContainer,
            borderColor = StatusSuccess.copy(alpha = 0.22f),
            contentPadding = PaddingValues(14.dp),
            onClick = onOpenStock
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = StatusSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tidak ada stok menipis",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusSuccess
                    )
                    Text(
                        text = stringResource(R.string.dashboard_low_stock_safe),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusSuccess.copy(alpha = 0.85f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = StatusSuccess,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    } else {
        BikeCard(
            cornerRadius = 16.dp,
            borderColor = StatusError.copy(alpha = 0.28f),
            contentPadding = PaddingValues(16.dp),
            onClick = onOpenStock
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StatusErrorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = StatusError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.dashboard_low_stock_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceLight
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = BikeOnSurfaceVariantLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val previewItems = lowStockProducts.take(4)
            previewItems.forEachIndexed { index, product ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BikeOnSurfaceLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Min. stok: ${product.minStock}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(
                        text = if (product.stock <= 0) "Habis" else "Sisa ${product.stock}",
                        type = if (product.stock <= 0) BadgeType.ERROR else BadgeType.WARNING
                    )
                }
                if (index < previewItems.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = BikeBorderLight
                    )
                }
            }

            if (lowStockProducts.size > 4) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "+${lowStockProducts.size - 4} produk lainnya. Ketuk untuk kelola stok.",
                    style = MaterialTheme.typography.labelMedium,
                    color = BikeBluePrimary
                )
            }
        }
    }
}

/**
 * Kartu pintasan cepat bergaya ubin (tile) 2 kolom pada bagian Akses Cepat Dashboard.
 * Menampilkan kotak ikon biru lembut, judul modul, dan panah chevron di sisi kanan.
 */
@Composable
private fun DashboardShortcutTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BikeCard(
        modifier = modifier,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BikeBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = BikeOnSurfaceLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = BikeOnSurfaceVariantLight,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Mengubah angka pendapatan Double menjadi format mata uang Rupiah lokal Indonesia tanpa desimal.
 */
private fun formatDashboardRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}