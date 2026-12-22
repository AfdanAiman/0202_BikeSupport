package com.example.bikesupport.ui.customer.cart

import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bikesupport.R
import com.example.bikesupport.data.local.CartItem
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.KeyValuePair
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState
import java.text.NumberFormat
import java.util.Locale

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

    var shippingAddress by rememberSaveable { mutableStateOf("") }
    var extraRows by remember { mutableStateOf<List<KeyValuePair>>(emptyList()) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val isLoading = checkoutState is UiState.Loading
    val serverError = (checkoutState as? UiState.Error)?.message
    val displayedError = localError ?: serverError

    val totalQuantity = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val totalAmount = remember(cartItems) { cartItems.sumOf { it.subtotal } }

    val errAddressRequired = stringResource(R.string.cart_shipping_address_required)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)

    // Dialog konfirmasi kosongkan keranjang
    if (showClearDialog) {
        ConfirmActionDialog(
            title = "Kosongkan Keranjang?",
            message = "Semua barang yang ada di keranjang belanja akan dihapus.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.clearCart()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    // Dialog sukses checkout
    val successOrder = (checkoutState as? UiState.Success)?.data
    if (successOrder != null) {
        AlertDialog(
            onDismissRequest = {
                shippingAddress = ""
                extraRows = emptyList()
                localError = null
                viewModel.resetCheckoutState()
                onCheckoutSuccess()
            },
            title = {
                Text(
                    text = "Pesanan #${successOrder.id} Berhasil Dibuat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Total Pembayaran: ${formatCartRupiah(successOrder.totalAmount)}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Silakan lakukan transfer bank dan unggah foto bukti transfer pada tab Pesanan agar Admin dapat memproses pesanan Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shippingAddress = ""
                        extraRows = emptyList()
                        localError = null
                        viewModel.resetCheckoutState()
                        onCheckoutSuccess()
                    }
                ) {
                    Text("Lihat Pesanan")
                }
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_customer_cart),
                actions = {
                    if (cartItems.isNotEmpty() && !isLoading) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.cart_clear_all)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp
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
                            Column {
                                Text(
                                    text = "Total ($totalQuantity item)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCartRupiah(totalAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Button(
                                onClick = {
                                    val trimmedAddress = shippingAddress.trim()
                                    val nonEmptyRows = extraRows.filter {
                                        it.key.isNotBlank() || it.value.isNotBlank()
                                    }
                                    val hasIncompleteRow = nonEmptyRows.any {
                                        it.key.isBlank() || it.value.isBlank()
                                    }

                                    when {
                                        trimmedAddress.isBlank() -> localError = errAddressRequired
                                        hasIncompleteRow -> localError = errAttrIncomplete
                                        else -> {
                                            localError = null
                                            val attrMap = linkedMapOf<String, String>()
                                            nonEmptyRows.forEach { pair ->
                                                attrMap[pair.key.trim()] = pair.value.trim()
                                            }
                                            viewModel.checkout(
                                                shippingAddress = trimmedAddress,
                                                extraAttributes = attrMap.takeIf { it.isNotEmpty() }
                                            )
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                                modifier = Modifier.height(dimensionResource(R.dimen.button_height))
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.btn_checkout),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(dimensionResource(R.dimen.padding_large)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EmptyStateView(
                    title = stringResource(R.string.empty_cart_title),
                    subtitle = stringResource(R.string.empty_cart_subtitle),
                    icon = Icons.Default.ShoppingCart,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                OutlinedButton(
                    onClick = onExploreCatalog,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium))
                ) {
                    Text(text = stringResource(R.string.btn_explore_catalog))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = dimensionResource(R.dimen.padding_medium),
                    end = dimensionResource(R.dimen.padding_medium),
                    top = dimensionResource(R.dimen.padding_small),
                    bottom = dimensionResource(R.dimen.padding_large)
                ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Daftar Item di Keranjang
                items(items = cartItems, key = { it.productId }) { item ->
                    CartItemCard(
                        item = item,
                        enabled = !isLoading,
                        onIncrement = {
                            viewModel.incrementQuantity(item).onFailure { error ->
                                Toast.makeText(
                                    context,
                                    error.message ?: "Jumlah melebihi stok.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onDecrement = {
                            viewModel.decrementQuantity(item)
                        },
                        onRemove = {
                            viewModel.removeItem(item.productId)
                        }
                    )
                }

                // Kartu Informasi Metode Pembayaran (Transfer Bank)
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.cart_payment_method_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusBadge(
                                text = stringResource(R.string.cart_payment_bank_label),
                                type = BadgeType.INFO
                            )
                            Text(
                                text = stringResource(R.string.cart_payment_bank_info),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Kartu Form Alamat & Atribut Tambahan Pengiriman (REQ-CUST-03)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                        ) {
                            Text(
                                text = stringResource(R.string.cart_shipping_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = shippingAddress,
                                onValueChange = {
                                    shippingAddress = it
                                    localError = null
                                    if (checkoutState is UiState.Error) {
                                        viewModel.resetCheckoutState()
                                    }
                                },
                                label = { Text(stringResource(R.string.cart_shipping_address_label)) },
                                placeholder = { Text(stringResource(R.string.cart_shipping_address_hint)) },
                                minLines = 3,
                                maxLines = 4,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider()

                            DynamicKeyValueInput(
                                items = extraRows,
                                onItemsChange = { updated ->
                                    extraRows = updated
                                    localError = null
                                    if (checkoutState is UiState.Error) {
                                        viewModel.resetCheckoutState()
                                    }
                                },
                                title = stringResource(R.string.cart_extra_title),
                                keyLabel = stringResource(R.string.cart_extra_key_label),
                                valueLabel = stringResource(R.string.cart_extra_value_label),
                                addButtonText = stringResource(R.string.btn_add_cart_attr),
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
                    }
                }
            }
        }
    }
}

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

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedImageUrl != null) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemove,
                        enabled = enabled,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "${formatCartRupiah(item.price)} / unit (Stok: ${item.availableStock})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatCartRupiah(item.subtotal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedIconButton(
                            onClick = onDecrement,
                            enabled = enabled,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Kurangi",
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        OutlinedIconButton(
                            onClick = onIncrement,
                            enabled = enabled && item.quantity < item.availableStock,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Tambah",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatCartRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}