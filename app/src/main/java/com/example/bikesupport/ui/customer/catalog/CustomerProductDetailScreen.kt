package com.example.bikesupport.ui.customer.catalog

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.local.CartManager
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSupportTopBar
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
import com.example.bikesupport.ui.theme.BikeOutlineLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.util.UiState

/**
 * Layar Detail Produk Customer (memenuhi REQ-CUST-02).
 *
 * Cara kerja & alur MVVM:
 * - Memuat detail 1 produk beserta daftar spesifikasi dinamis (`product_attributes`) dari server
 *   melalui `CustomerProductDetailViewModel.loadProduct(productId)`.
 * - Menjaga jumlah beli (`quantity`) agar tidak pernah melebihi stok terkini lewat `LaunchedEffect`.
 * - Saat stok produk `0`, banner peringatan merah muda muncul dan tombol "Tambah ke Keranjang"
 *   otomatis dikunci sesuai aturan SRS dan frame Figma `08 / Detail Produk — Stok Habis`.
 */
@Composable
fun CustomerProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: CustomerProductDetailViewModel = viewModel(
        factory = CustomerProductDetailViewModel.provideFactory(context)
    )

    val productState by viewModel.productState.collectAsState()
    // Key `productId` memastikan state jumlah di-reset ke 1 ketika membuka produk yang berbeda.
    var quantity by rememberSaveable(productId) { mutableIntStateOf(1) }

    // Mengambil data produk terbaru setiap kali `productId` berubah.
    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    val loadedProduct = (productState as? UiState.Success)?.data
    val isInStock = (loadedProduct?.stock ?: 0) > 0

    // Menyinkronkan batas atas `quantity` apabila stok di server berubah setelah tombol Refresh ditekan.
    LaunchedEffect(loadedProduct?.stock) {
        val stock = loadedProduct?.stock ?: return@LaunchedEffect
        if (stock > 0 && quantity > stock) {
            quantity = stock
        } else if (stock > 0 && quantity < 1) {
            quantity = 1
        }
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_product_detail),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadProduct(productId) }
                    )
                }
            )
        },
        bottomBar = {
            if (loadedProduct != null) {
                ProductDetailBottomBar(
                    isInStock = isInStock,
                    quantity = quantity,
                    maxStock = loadedProduct.stock,
                    onDecrease = { if (quantity > 1) quantity-- },
                    onIncrease = { if (quantity < loadedProduct.stock) quantity++ },
                    onAddToCart = {
                        // Validasi batas total item (keranjang + tambahan baru) juga dijaga oleh CartManager.
                        val result = CartManager.addItem(
                            productId = loadedProduct.id,
                            name = loadedProduct.name,
                            price = loadedProduct.price,
                            availableStock = loadedProduct.stock,
                            imageUrl = loadedProduct.imageUrl,
                            quantity = quantity
                        )
                        result.onSuccess { message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }.onFailure { error ->
                            Toast.makeText(
                                context,
                                error.message ?: "Gagal menambahkan ke keranjang.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = productState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Detail produk belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadProduct(productId) }
                    )
                }
                is UiState.Success -> {
                    ProductDetailContent(product = state.data)
                }
            }
        }
    }
}

/**
 * Konten utama yang dapat digulir pada layar Detail Produk sesuai desain Figma `02 / Detail Produk`.
 *
 * Struktur visual:
 * 1. Kartu foto produk berbingkai putih halus.
 * 2. Eyebrow kategori huruf kapital biru, nama produk tegas, serta baris harga & badge stok.
 * 3. Satu kartu gabungan berisi Deskripsi dan daftar Spesifikasi dinamis (`product_attributes`).
 * 4. Banner peringatan merah muda otomatis jika stok produk kosong (`stock <= 0`).
 */
@Composable
private fun ProductDetailContent(product: ProductDto) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    val (stockLabel, stockType) = when {
        product.stock <= 0 -> "Stok habis" to BadgeType.ERROR
        product.isLowStock -> "${product.stock} unit tersisa" to BadgeType.WARNING
        else -> "${product.stock} unit tersedia" to BadgeType.SUCCESS
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bingkai foto produk putih bersih sesuai Figma.
        BikeCard(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BikeSurfaceLight),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Blok identitas produk: kategori eyebrow, judul produk, harga, dan badge stok.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (product.categoryName.isNotBlank()) {
                Text(
                    text = product.categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeBluePrimary
                )
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatCatalogRupiah(product.price),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeBluePrimary
                )
                StatusBadge(text = stockLabel, type = stockType)
            }
        }

        // Kartu gabungan Deskripsi dan Spesifikasi dinamis sesuai frame Figma.
        BikeCard(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = stringResource(R.string.product_description_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = product.description?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.product_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = BikeOnSurfaceVariantLight
            )

            if (product.attributes.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = BikeBorderLight
                )

                Text(
                    text = stringResource(R.string.product_specs_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                Spacer(modifier = Modifier.height(8.dp))

                product.attributes.forEachIndexed { index, attr ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = attr.attributeKey,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BikeOnSurfaceVariantLight,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = attr.attributeValue,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = BikeOnSurfaceLight
                        )
                    }
                    if (index < product.attributes.lastIndex) {
                        HorizontalDivider(color = BikeBorderLight.copy(alpha = 0.65f))
                    }
                }
            }
        }

        // Banner peringatan khusus saat stok habis mengikuti Figma `08 / Detail Produk — Stok Habis`.
        if (product.stock <= 0) {
            BikeInfoBanner(
                text = "Produk tidak dapat ditambahkan saat stok habis.",
                type = BadgeType.ERROR
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

/**
 * Bilah aksi bawah (sticky bottom bar) untuk memilih jumlah beli dan menambahkan item ke keranjang.
 * Saat stok kosong (`!isInStock`), pemilih jumlah disembunyikan dan tombol utama terkunci penuh
 * persis seperti frame Figma `08 / Detail Produk — Stok Habis`.
 */
@Composable
private fun ProductDetailBottomBar(
    isInStock: Boolean,
    quantity: Int,
    maxStock: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onAddToCart: () -> Unit
) {
    Surface(
        color = BikeSurfaceLight,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isInStock) {
                    ProductQuantityStepper(
                        quantity = quantity,
                        canDecrease = quantity > 1,
                        canIncrease = quantity < maxStock,
                        onDecrease = onDecrease,
                        onIncrease = onIncrease
                    )
                }

                BikePrimaryButton(
                    text = if (isInStock) {
                        stringResource(R.string.btn_add_to_cart)
                    } else {
                        stringResource(R.string.btn_add_to_cart)
                    },
                    onClick = onAddToCart,
                    enabled = isInStock,
                    leadingIcon = Icons.Outlined.AddShoppingCart,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Komponen pengatur jumlah beli (`-` / angka / `+`) bergaya pill/rounded sesuai tema Figma.
 * Menggunakan state hoisting (`quantity`, `onDecrease`, `onIncrease`) agar tidak menyimpan state sendiri.
 */
@Composable
private fun ProductQuantityStepper(
    quantity: Int,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BikeSurfaceLight,
        border = BorderStroke(1.dp, BikeOutlineLight)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = onDecrease,
                enabled = canDecrease,
                shape = RoundedCornerShape(10.dp),
                color = if (canDecrease) BikeBlueSoft else BikeSurfaceVariantLight,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Kurangi jumlah",
                        tint = if (canDecrease) BikeBluePrimary else BikePlaceholderLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp)
            )

            Surface(
                onClick = onIncrease,
                enabled = canIncrease,
                shape = RoundedCornerShape(10.dp),
                color = if (canIncrease) BikeBlueSoft else BikeSurfaceVariantLight,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah jumlah",
                        tint = if (canIncrease) BikeBluePrimary else BikePlaceholderLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}