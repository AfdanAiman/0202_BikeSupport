package com.example.bikesupport.ui.customer.cart

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.local.CartItem
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.KeyValuePair
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.util.Locale

/**
 * Representasi 2 langkah alur belanja pada tab Keranjang sesuai desain Figma:
 * - `REVIEW`: Langkah `01 / KERANJANG` untuk meninjau daftar item, mengubah jumlah, dan melihat ringkasan.
 * - `CHECKOUT`: Langkah `02 / CHECKOUT` untuk mengisi alamat, catatan dinamis, melihat rekening bank,
 *   dan mengirim pesanan ke server (`POST /api/orders`).
 */
private enum class CartStep {
    REVIEW,
    CHECKOUT
}

/**
 * Layar Keranjang Belanja & Checkout Customer (memenuhi REQ-CUST-03).
 *
 * Cara kerja & alur MVVM:
 * - Mengamati `cartItems` (dari `CartManager` lokal berbasis `StateFlow`) dan `checkoutState`
 *   (hasil pemanggilan `POST /api/orders`) dari `CustomerCartViewModel`.
 * - Mengatur transisi 4 kondisi visual tanpa menambah rute navigasi baru:
 *   1. `successOrder != null` -> Menampilkan layar konfirmasi `Pesanan Dibuat`.
 *   2. `cartItems.isEmpty()` -> Menampilkan `EmptyStateView` keranjang kosong.
 *   3. `CartStep.REVIEW` -> Menampilkan tinjauan keranjang (`01 / KERANJANG`).
 *   4. `CartStep.CHECKOUT` -> Menampilkan formulir pengiriman & transfer bank (`02 / CHECKOUT`).
 */
@Composable
fun CustomerCartScreen(
    onExploreCatalog: () -> Unit,
    onCheckoutSuccess: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: CustomerCartViewModel = viewModel(
        factory = CustomerCartViewModel.provideFactory(context)
    )

    val cartItems by viewModel.cartItems.collectAsState()
    val checkoutState by viewModel.checkoutState.collectAsState()

    // State langkah 2 tahap disimpan dengan `rememberSaveable` agar aman saat rotasi layar.
    var currentStep by rememberSaveable { mutableStateOf(CartStep.REVIEW) }
    var shippingAddress by rememberSaveable { mutableStateOf("") }
    var extraRows by remember { mutableStateOf<List<KeyValuePair>>(emptyList()) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val isLoading = checkoutState is UiState.Loading
    val serverError = (checkoutState as? UiState.Error)?.message
    val displayedError = localError ?: serverError
    val successOrder = (checkoutState as? UiState.Success)?.data

    // `remember(cartItems)` memastikan kalkulasi total hanya dihitung ulang ketika daftar item berubah.
    val totalQuantity = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val totalAmount = remember(cartItems) { cartItems.sumOf { it.subtotal } }

    val errAddressRequired = stringResource(R.string.cart_shipping_address_required)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)

    // Jika keranjang tiba-tiba kosong saat pengguna berada di langkah Checkout, kembalikan ke REVIEW.
    LaunchedEffect(cartItems.isEmpty()) {
        if (cartItems.isEmpty() && successOrder == null) {
            currentStep = CartStep.REVIEW
        }
    }

    // Menangani tombol Back sistem di langkah Checkout agar kembali ke langkah Tinjau Keranjang.
    BackHandler(enabled = currentStep == CartStep.CHECKOUT && successOrder == null && !isLoading) {
        currentStep = CartStep.REVIEW
        localError = null
    }

    // Jika pesanan baru saja berhasil dibuat, tampilkan layar konfirmasi penuh sesuai Figma `01 / Pesanan Dibuat`.
    if (successOrder != null) {
        OrderCreatedSuccessScreen(
            order = successOrder,
            onViewOrders = {
                shippingAddress = ""
                extraRows = emptyList()
                localError = null
                currentStep = CartStep.REVIEW
                viewModel.resetCheckoutState()
                onCheckoutSuccess()
            }
        )
        return
    }

    // Dialog konfirmasi kosongkan seluruh isi keranjang.
    if (showClearDialog) {
        ConfirmActionDialog(
            title = "Kosongkan keranjang?",
            message = "Semua barang yang ada di keranjang belanja akan dihapus.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.clearCart()
                currentStep = CartStep.REVIEW
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (currentStep == CartStep.CHECKOUT && cartItems.isNotEmpty()) {
                BikeSupportTopBar(
                    title = "Checkout",
                    onNavigateBack = {
                        if (!isLoading) {
                            currentStep = CartStep.REVIEW
                            localError = null
                        }
                    }
                )
            } else {
                BikeSupportTopBar(
                    title = stringResource(R.string.title_customer_cart),
                    actions = {
                        if (cartItems.isNotEmpty() && !isLoading) {
                            TopBarCircleIconButton(
                                icon = Icons.Outlined.DeleteSweep,
                                contentDescription = stringResource(R.string.cart_clear_all),
                                onClick = { showClearDialog = true }
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                CartStickyActionBar(
                    currentStep = currentStep,
                    isLoading = isLoading,
                    onProceedToCheckout = {
                        localError = null
                        currentStep = CartStep.CHECKOUT
                    },
                    onSubmitOrder = {
                        // Validasi alamat wajib & pasangan Key-Value dinamis sebelum memanggil API.
                        val validationError = validateCheckoutForm(
                            shippingAddress = shippingAddress,
                            extraRows = extraRows,
                            errAddressRequired = errAddressRequired,
                            errAttrIncomplete = errAttrIncomplete
                        )
                        if (validationError != null) {
                            localError = validationError
                        } else {
                            localError = null
                            val attrMap = buildExtraAttributesMap(extraRows)
                            viewModel.checkout(
                                shippingAddress = shippingAddress.trim(),
                                extraAttributes = attrMap
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            // Tampilan keranjang kosong sesuai frame Figma `02 / Keranjang Kosong`.
            EmptyStateView(
                title = stringResource(R.string.empty_cart_title),
                subtitle = stringResource(R.string.empty_cart_subtitle),
                icon = Icons.Outlined.ShoppingCart,
                actionText = stringResource(R.string.btn_explore_catalog),
                onAction = onExploreCatalog,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else if (currentStep == CartStep.REVIEW) {
            CartReviewStepContent(
                cartItems = cartItems,
                totalQuantity = totalQuantity,
                totalAmount = totalAmount,
                enabled = !isLoading,
                onIncrement = { item ->
                    viewModel.incrementQuantity(item).onFailure { error ->
                        Toast.makeText(
                            context,
                            error.message ?: "Jumlah melebihi stok.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onDecrement = { item -> viewModel.decrementQuantity(item) },
                onRemove = { productId -> viewModel.removeItem(productId) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            CartCheckoutStepContent(
                shippingAddress = shippingAddress,
                onShippingAddressChange = { value ->
                    shippingAddress = value
                    localError = null
                    if (checkoutState is UiState.Error) viewModel.resetCheckoutState()
                },
                extraRows = extraRows,
                onExtraRowsChange = { updated ->
                    extraRows = updated
                    localError = null
                    if (checkoutState is UiState.Error) viewModel.resetCheckoutState()
                },
                displayedError = displayedError,
                totalQuantity = totalQuantity,
                totalAmount = totalAmount,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

/**
 * Konten Langkah 1 (`01 / KERANJANG`) sesuai frame Figma `03 / Keranjang`.
 * Menampilkan header langkah, daftar kartu item keranjang, banner informasi batas stok,
 * serta kartu ringkasan subtotal dan total belanja.
 */
@Composable
private fun CartReviewStepContent(
    cartItems: List<CartItem>,
    totalQuantity: Int,
    totalAmount: Double,
    enabled: Boolean,
    onIncrement: (CartItem) -> Unit,
    onDecrement: (CartItem) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        item {
            BikeSectionHeader(
                eyebrow = "01 / KERANJANG",
                title = "Tinjau keranjang",
                subtitle = "Atur jumlah barang sebelum checkout."
            )
        }

        // `key = { it.productId }` membantu Compose menganimasikan & melacak item saat jumlah diubah/dihapus.
        items(items = cartItems, key = { it.productId }) { item ->
            CartItemCard(
                item = item,
                enabled = enabled,
                onIncrement = { onIncrement(item) },
                onDecrement = { onDecrement(item) },
                onRemove = { onRemove(item.productId) }
            )
        }

        item {
            BikeInfoBanner(
                text = "Jumlah setiap produk disesuaikan dengan stok yang tersedia.",
                type = BadgeType.INFO,
                icon = Icons.Outlined.ShoppingCart
            )
        }

        // Kartu Ringkasan Belanja sebelum masuk ke langkah Checkout.
        item {
            BikeCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "Ringkasan belanja",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subtotal ($totalQuantity item)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BikeOnSurfaceVariantLight
                    )
                    Text(
                        text = formatCartRupiah(totalAmount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BikeOnSurfaceLight
                    )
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
                        text = "Total belanja",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BikeOnSurfaceLight
                    )
                    Text(
                        text = formatCartRupiah(totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BikeBluePrimary
                    )
                }
            }
        }
    }
}

/**
 * Konten Langkah 2 (`02 / CHECKOUT`) sesuai frame Figma `04 / Checkout`.
 * Mengelompokkan formulir alamat & catatan dinamis dalam satu kartu, instruksi transfer bank
 * di kartu kedua, serta ringkasan total pembayaran di kartu ketiga.
 */
@Composable
private fun CartCheckoutStepContent(
    shippingAddress: String,
    onShippingAddressChange: (String) -> Unit,
    extraRows: List<KeyValuePair>,
    onExtraRowsChange: (List<KeyValuePair>) -> Unit,
    displayedError: String?,
    totalQuantity: Int,
    totalAmount: Double,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BikeSectionHeader(
            eyebrow = "02 / CHECKOUT",
            title = "Pengiriman & bayar",
            subtitle = "Cek alamat dan metode pembayaran Anda."
        )

        // Kartu 1: Informasi pengiriman wajib + catatan atribut dinamis opsional (REQ-CUST-03).
        BikeCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.cart_shipping_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            BikeLabeledTextField(
                value = shippingAddress,
                onValueChange = onShippingAddressChange,
                label = stringResource(R.string.cart_shipping_address_label),
                placeholder = stringResource(R.string.cart_shipping_address_hint),
                singleLine = false,
                minLines = 3,
                maxLines = 4,
                enabled = enabled,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = BikeBorderLight
            )

            DynamicKeyValueInput(
                items = extraRows,
                onItemsChange = onExtraRowsChange,
                title = stringResource(R.string.cart_extra_title),
                keyLabel = stringResource(R.string.cart_extra_key_label),
                valueLabel = stringResource(R.string.cart_extra_value_label),
                addButtonText = stringResource(R.string.btn_add_cart_attr),
                enabled = enabled
            )

            if (!displayedError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                BikeInfoBanner(
                    text = displayedError,
                    type = BadgeType.ERROR
                )
            }
        }

        // Kartu 2: Instruksi metode pembayaran Transfer Bank Manual sesuai SRS & Figma.
        BikeCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalance,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Transfer Bank Manual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "BCA · 1234-5678-90",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = BikeBluePrimary
            )
            Text(
                text = "a.n. BikeSupport Official",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = BikeOnSurfaceLight
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Transfer setelah pesanan dibuat, lalu unggah bukti di Detail Pesanan.",
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        }

        // Kartu 3: Strip ringkasan total nominal pembayaran sebelum tombol Buat Pesanan ditekan.
        BikeCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total ($totalQuantity item)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BikeOnSurfaceVariantLight
                )
                Text(
                    text = formatCartRupiah(totalAmount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeBluePrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Layar konfirmasi penuh pasca-checkout berhasil sesuai frame Figma `01 / Pesanan Dibuat`.
 * Menggantikan AlertDialog sederhana agar instruksi transfer bank dan nomor pesanan terlihat jelas.
 */
@Composable
private fun OrderCreatedSuccessScreen(
    order: OrderDto,
    onViewOrders: () -> Unit
) {
    Scaffold(
        containerColor = BikeBackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BikeSupportTopBar(title = "Pesanan Dibuat")
        },
        bottomBar = {
            Surface(color = BikeSurfaceLight, tonalElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        BikePrimaryButton(
                            text = "Lihat Pesanan",
                            onClick = onViewOrders,
                            leadingIcon = Icons.Outlined.ReceiptLong
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Kartu hero Dark Navy bercentang sesuai Figma `01 / Pesanan Dibuat`.
            NavyConcentricHero(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                ringCenterXFraction = 0.85f,
                ringCenterYFraction = 0.28f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(BikeBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = BikeBluePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "PESANAN #${order.id}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93C5FD)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Pesanan berhasil dibuat",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = order.status,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC5D4E8)
                    )
                }
            }

            // Kartu langkah lanjutan transfer bank dan unggah bukti pembayaran.
            BikeCard(contentPadding = PaddingValues(18.dp)) {
                Text(
                    text = "Selanjutnya: transfer bank",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total pembayaran",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BikeOnSurfaceVariantLight
                    )
                    Text(
                        text = formatCartRupiah(order.totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BikeBluePrimary
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = BikeBorderLight
                )

                Text(
                    text = "Transfer ke BCA 1234-5678-90 a.n. BikeSupport Official, lalu unggah foto bukti transfer melalui Detail Pesanan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BikeOnSurfaceVariantLight
                )
            }
        }
    }
}

/**
 * Bilah aksi bawah (sticky bar) yang menyesuaikan teks dan aksi antara langkah `REVIEW`
 * ("Lanjut ke Checkout") dan langkah `CHECKOUT` ("Buat Pesanan").
 */
@Composable
private fun CartStickyActionBar(
    currentStep: CartStep,
    isLoading: Boolean,
    onProceedToCheckout: () -> Unit,
    onSubmitOrder: () -> Unit
) {
    Surface(
        color = BikeSurfaceLight,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (currentStep == CartStep.REVIEW) {
                    BikePrimaryButton(
                        text = "Lanjut ke Checkout",
                        onClick = onProceedToCheckout,
                        leadingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight
                    )
                } else {
                    BikePrimaryButton(
                        text = stringResource(R.string.btn_checkout),
                        onClick = onSubmitOrder,
                        isLoading = isLoading,
                        leadingIcon = Icons.Outlined.ShoppingBag
                    )
                }
            }
        }
    }
}

/**
 * Kartu satu produk di dalam keranjang belanja sesuai frame Figma `03 / Keranjang`.
 *
 * Susunan elemen:
 * - Baris atas: thumbnail foto produk + nama produk + info harga per unit dan stok tersedia.
 * - Baris bawah: subtotal harga biru di kiri, serta tombol `-`, angka jumlah, `+`, dan hapus di kanan.
 */
@Composable
private fun CartItemCard(
    item: CartItem,
    enabled: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    val resolvedImageUrl = remember(item.imageUrl) {
        RetrofitClient.resolveImageUrl(item.imageUrl)
    }

    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BikeSurfaceVariantLight.copy(alpha = 0.55f))
                    .border(1.dp, BikeBorderLight, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatCartRupiah(item.price)} / unit · ${item.availableStock} tersedia",
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = BikeBorderLight.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatCartRupiah(item.subtotal),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeBluePrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Tombol kurangi jumlah item (jika jumlah 1 lalu dikurangi, CartManager menghapus item).
                Surface(
                    onClick = onDecrement,
                    enabled = enabled,
                    shape = CircleShape,
                    color = BikeBlueSoft,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi",
                            tint = BikeBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(20.dp)
                )

                // Tombol tambah jumlah yang terkunci otomatis jika sudah mencapai stok maksimum.
                val canIncrement = enabled && item.quantity < item.availableStock
                Surface(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    shape = CircleShape,
                    color = if (canIncrement) BikeBlueSoft else BikeSurfaceVariantLight,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = if (canIncrement) BikeBluePrimary else BikePlaceholderLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                // Tombol hapus satu produk dalam lingkaran merah muda lembut sesuai Figma.
                Surface(
                    onClick = onRemove,
                    enabled = enabled,
                    shape = CircleShape,
                    color = StatusErrorContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = StatusError,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Fungsi validasi murni untuk formulir Checkout.
 * Memastikan alamat pengiriman tidak kosong dan tidak ada baris atribut dinamis yang terisi separuh.
 */
private fun validateCheckoutForm(
    shippingAddress: String,
    extraRows: List<KeyValuePair>,
    errAddressRequired: String,
    errAttrIncomplete: String
): String? {
    val nonEmptyRows = extraRows.filter { it.key.isNotBlank() || it.value.isNotBlank() }
    val hasIncompleteRow = nonEmptyRows.any { it.key.isBlank() || it.value.isBlank() }

    return when {
        shippingAddress.trim().isBlank() -> errAddressRequired
        hasIncompleteRow -> errAttrIncomplete
        else -> null
    }
}

/**
 * Mengubah daftar baris `KeyValuePair` non-kosong menjadi `Map<String, String>?` untuk dikirim
 * sebagai payload JSON `extra_attributes` pada endpoint `POST /api/orders`.
 * Menggunakan `linkedMapOf` agar urutan input pengguna tetap terjaga.
 */
private fun buildExtraAttributesMap(extraRows: List<KeyValuePair>): Map<String, String>? {
    val attrMap = linkedMapOf<String, String>()
    extraRows
        .filter { it.key.isNotBlank() && it.value.isNotBlank() }
        .forEach { pair -> attrMap[pair.key.trim()] = pair.value.trim() }
    return attrMap.takeIf { it.isNotEmpty() }
}

/**
 * Memformat nilai nominal Double menjadi string mata uang Rupiah lokal Indonesia tanpa desimal.
 */
private fun formatCartRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}