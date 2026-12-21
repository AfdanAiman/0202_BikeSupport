package com.example.bikesupport.ui.customer.catalog

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.local.CartManager
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.util.Locale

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
    var quantity by rememberSaveable(productId) { mutableIntStateOf(1) }

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    val loadedProduct = (productState as? UiState.Success)?.data
    val isInStock = (loadedProduct?.stock ?: 0) > 0

    // Pastikan jumlah tidak pernah melebihi stok terbaru dari server
    LaunchedEffect(loadedProduct?.stock) {
        val stock = loadedProduct?.stock ?: return@LaunchedEffect
        if (stock > 0 && quantity > stock) {
            quantity = stock
        } else if (stock > 0 && quantity < 1) {
            quantity = 1
        }
    }

    Scaffold(
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_product_detail),
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadProduct(productId) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (loadedProduct != null) {
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(dimensionResource(R.dimen.padding_medium)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Pemilih Jumlah Beli
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedIconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                enabled = isInStock && quantity > 1,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Kurangi jumlah",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Text(
                                text = if (isInStock) quantity.toString() else "0",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            OutlinedIconButton(
                                onClick = {
                                    if (quantity < loadedProduct.stock) quantity++
                                },
                                enabled = isInStock && quantity < loadedProduct.stock,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah jumlah",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Tombol Tambah ke Keranjang (Terkunci otomatis jika stok 0)
                        Button(
                            onClick = {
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
                            },
                            enabled = isInStock,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isInStock) {
                                    stringResource(R.string.btn_add_to_cart)
                                } else {
                                    stringResource(R.string.btn_out_of_stock)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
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

@Composable
private fun ProductDetailContent(product: ProductDto) {
    val resolvedImageUrl = remember(product.imageUrl) {
        RetrofitClient.resolveImageUrl(product.imageUrl)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        // Foto Produk
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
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
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        // Badge Kategori & Stok
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (product.categoryName.isNotBlank()) {
                StatusBadge(text = product.categoryName, type = BadgeType.INFO)
            }
            val (stockLabel, stockType) = when {
                product.stock <= 0 -> "Stok Habis" to BadgeType.ERROR
                product.isLowStock -> "Stok Menipis: ${product.stock} unit" to BadgeType.WARNING
                else -> "Tersedia: ${product.stock} unit" to BadgeType.SUCCESS
            }
            StatusBadge(text = stockLabel, type = stockType)
        }

        // Nama & Harga Produk
        Text(
            text = product.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = formatDetailRupiah(product.price),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Deskripsi Produk
        Text(
            text = stringResource(R.string.product_description_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = product.description?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.product_no_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Spesifikasi Dinamis (product_attributes)
        if (product.attributes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.product_specs_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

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
                    product.attributes.forEachIndexed { index, attr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = attr.attributeKey,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = attr.attributeValue,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (index < product.attributes.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatDetailRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}