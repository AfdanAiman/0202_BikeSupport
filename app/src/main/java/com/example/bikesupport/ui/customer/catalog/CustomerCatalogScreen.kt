package com.example.bikesupport.ui.customer.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
import com.example.bikesupport.ui.common.BikeSearchField
import com.example.bikesupport.ui.common.CatalogSkeletonGrid
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.util.Locale

/**
 * Layar Katalog Produk Customer (memenuhi REQ-CUST-01).
 *
 * Cara kerja & alur MVVM:
 * - Mengamati 4 StateFlow dari `CustomerCatalogViewModel`: daftar produk (`productsState`),
 *   daftar kategori (`categories`), kata kunci pencarian (`searchQuery`), dan kategori terpilih
 *   (`selectedCategoryId`).
 * - Pencarian sudah diberi debounce 400ms di ViewModel agar aplikasi tidak mengirim request API
 *   di setiap ketukan huruf.
 * - Menggunakan `CatalogSkeletonGrid` saat memuat dan `ErrorView` dengan tombol Coba Lagi
 *   ketika koneksi bermasalah.
 */
@Composable
fun CustomerCatalogScreen(
    onProductClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val viewModel: CustomerCatalogViewModel = viewModel(
        factory = CustomerCatalogViewModel.provideFactory(context)
    )

    val productsState by viewModel.productsState.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()

    // Memetakan kategori ke pasangan (id, nama) agar fungsi chip filter tetap sederhana dan terlepas dari DTO.
    val categoryOptions = remember(categories) {
        categories.map { it.id to it.name }
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CatalogBrandTopBar(onRefresh = { viewModel.refreshAll() })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bagian atas: banner hero, kolom pencarian, dan chip filter kategori sesuai Figma.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CatalogHeroBanner()

                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_catalog_hint),
                    onSearch = { viewModel.loadProducts(searchQuery, selectedCategoryId) }
                )
            }

            // Filter kategori horizontal (REQ-CUST-01).
            if (categoryOptions.isNotEmpty()) {
                CatalogCategoryChips(
                    categories = categoryOptions,
                    selectedCategoryId = selectedCategoryId,
                    onSelectCategory = viewModel::onCategoryFilterChange
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Menangani 4 kondisi layar secara eksplisit: Loading (skeleton), Error, Empty, dan Grid Produk.
            when (val state = productsState) {
                is UiState.Loading, is UiState.Idle -> {
                    CatalogSkeletonGrid(label = "Memuat produk...")
                }
                is UiState.Error -> {
                    ErrorView(
                        title = "Katalog belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.refreshAll() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_catalog_title),
                            subtitle = if (searchQuery.isNotBlank() || selectedCategoryId != null) {
                                "Tidak ada sparepart yang cocok dengan pencarian atau kategori tersebut."
                            } else {
                                stringResource(R.string.empty_catalog_subtitle)
                            },
                            icon = Icons.Outlined.Storefront
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 24.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // `GridItemSpan(2)` membuat header daftar produk membentang penuh 2 kolom grid.
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daftar produk",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BikeOnSurfaceLight
                                    )
                                    Text(
                                        text = "${state.data.size} produk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikeOnSurfaceVariantLight
                                    )
                                }
                            }

                            // `key = { it.id }` menjaga performa recomposition saat hasil pencarian/filter berubah.
                            items(items = state.data, key = { it.id }) { product ->
                                CatalogProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.id) }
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
 * TopAppBar khusus halaman Katalog Customer sesuai frame Figma `01 / Katalog`.
 * Menampilkan ikon sepeda dalam lingkaran biru, nama brand "BikeSupport", dan tombol muat ulang bulat.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogBrandTopBar(
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BikeBluePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBike,
                            contentDescription = stringResource(R.string.app_name),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceLight
                    )
                }
            },
            actions = {
                TopBarCircleIconButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    onClick = onRefresh
                )
                Spacer(modifier = Modifier.width(12.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = BikeSurfaceLight,
                titleContentColor = BikeOnSurfaceLight
            )
        )
        HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)
    }
}

/**
 * Banner hero Dark Navy di bagian atas Katalog Customer sesuai Figma `01 / Katalog`.
 * Memakai ulang komponen `NavyConcentricHero` agar selaras dengan Splash, Login, dan Dashboard Admin.
 */
@Composable
private fun CatalogHeroBanner() {
    NavyConcentricHero(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        ringCenterXFraction = 0.88f,
        ringCenterYFraction = 0.50f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "SUKU CADANG SEPEDA & E-BIKE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF93C5FD),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Katalog sparepart",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Temukan komponen yang Anda butuhkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC5D4E8)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsBike,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Deretan chip filter kategori horizontal di bawah kolom pencarian.
 * Opsi "Semua" selalu diletakkan di awal dengan nilai `selectedCategoryId == null`.
 */
@Composable
private fun CatalogCategoryChips(
    categories: List<Pair<Int, String>>,
    selectedCategoryId: Int?,
    onSelectCategory: (Int?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            BikeFilterChip(
                label = "Semua",
                selected = selectedCategoryId == null,
                onClick = { onSelectCategory(null) }
            )
        }
        items(items = categories, key = { it.first }) { (id, name) ->
            BikeFilterChip(
                label = name,
                selected = selectedCategoryId == id,
                onClick = { onSelectCategory(id) }
            )
        }
    }
}

/**
 * Kartu produk pada grid 2 kolom Katalog sesuai desain Figma `01 / Katalog`.
 *
 * Susunan elemen:
 * 1. Bingkai foto produk bersih dengan `ContentScale.Fit` agar gambar suku cadang tidak terpotong.
 * 2. Baris kategori (kiri) dan pil badge stok pastel (kanan) — warna hijau/kuning/merah otomatis
 *    menyesuaikan jumlah stok produk.
 * 3. Nama produk maksimal 2 baris (`minLines = 2` agar tinggi kartu kiri & kanan tetap sejajar).
 * 4. Harga Rupiah berwarna biru primer.
 */
@Composable
private fun CatalogProductCard(
    product: ProductDto,
    onClick: () -> Unit
) {
    // `remember(product.imageUrl)` mencegah pembentukan ulang URL gambar setiap kali recomposition terjadi.
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    val (badgeText, badgeType) = when {
        product.stock <= 0 -> "Habis" to BadgeType.ERROR
        product.isLowStock -> "Sisa ${product.stock}" to BadgeType.WARNING
        else -> "Stok ${product.stock}" to BadgeType.SUCCESS
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(10.dp),
        onClick = onClick
    ) {
        // Area foto produk dengan latar lembut dan sudut membulat.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BikeSurfaceVariantLight.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            if (resolvedImageUrl != null) {
                AsyncImage(
                    model = resolvedImageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = BikeOnSurfaceVariantLight,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Baris kategori di kiri dan pil status stok di kanan sesuai referensi kartu Figma.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = product.categoryName.ifBlank { "Sparepart" },
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            StatusBadge(text = badgeText, type = badgeType)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = product.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BikeOnSurfaceLight,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = formatCatalogRupiah(product.price),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BikeBluePrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Mengubah angka harga bertipe Double menjadi format mata uang Rupiah tanpa angka desimal
 * (contoh: `185000.0` -> `"Rp185.000"`).
 * Bertipe `internal` agar dapat dipakai ulang oleh `CustomerProductDetailScreen.kt` di package yang sama.
 */
internal fun formatCatalogRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}