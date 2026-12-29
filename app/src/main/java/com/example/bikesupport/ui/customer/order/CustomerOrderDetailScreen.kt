package com.example.bikesupport.ui.customer.order

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ZoomIn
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
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSoftButton
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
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
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.util.FileStorageHelper
import com.example.bikesupport.util.UiState

/**
 * Layar Detail Pesanan Customer (memenuhi REQ-CUST-05 & REQ-CUST-06).
 *
 * Cara kerja & alur MVVM:
 * - Mengamati tiga StateFlow terpisah dari `CustomerOrderDetailViewModel`:
 *   1. `orderState`: data lengkap pesanan dari `GET /api/orders/:id`.
 *   2. `uploadState`: status unggah foto bukti transfer ke `POST /api/orders/:id/payment-proof`.
 *   3. `cancelState`: status pembatalan pesanan oleh pelanggan ke `PUT /api/orders/:id/cancel`.
 * - Menggunakan Android Photo Picker (`ActivityResultContracts.PickVisualMedia`) yang menyalin
 *   foto terpilih ke `context.filesDir` via `FileStorageHelper` (sekaligus memenuhi REQ-FILE-01)
 *   sebelum dikirim sebagai multipart ke server.
 */
@Composable
fun CustomerOrderDetailScreen(
    orderId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: CustomerOrderDetailViewModel = viewModel(
        factory = CustomerOrderDetailViewModel.provideFactory(context)
    )

    val orderState by viewModel.orderState.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()
    val cancelState by viewModel.cancelState.collectAsState()

    val isUploading = uploadState is UiState.Loading
    val isCancelling = cancelState is UiState.Loading
    var showCancelDialog by rememberSaveable { mutableStateOf(false) }

    // Launcher sistem Photo Picker tanpa perlu meminta izin baca galeri manual di Android modern.
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            FileStorageHelper.copyImageToFilesDir(
                context = context,
                uri = uri,
                prefix = "bukti_bayar"
            ).onSuccess { savedFile ->
                viewModel.uploadPaymentProof(orderId = orderId, imageFile = savedFile)
            }.onFailure { error ->
                Toast.makeText(
                    context,
                    error.message ?: "Gagal menyimpan salinan foto bukti transfer.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Memuat detail pesanan setiap kali `orderId` berubah.
    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    // Menampilkan umpan balik hasil unggah bukti bayar lalu mereset state agar Toast tidak berulang.
    LaunchedEffect(uploadState) {
        when (val state = uploadState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                viewModel.resetUploadState()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetUploadState()
            }
            else -> Unit
        }
    }

    // Menampilkan umpan balik hasil pembatalan pesanan (REQ-CUST-06).
    LaunchedEffect(cancelState) {
        when (val state = cancelState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showCancelDialog = false
                viewModel.resetCancelState()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                showCancelDialog = false
                viewModel.resetCancelState()
            }
            else -> Unit
        }
    }

    // Dialog konfirmasi sebelum membatalkan pesanan yang masih berstatus Menunggu Konfirmasi.
    if (showCancelDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.customer_order_cancel_confirm_title),
            message = stringResource(R.string.customer_order_cancel_confirm_message),
            warningText = "Pesanan yang sudah dibatalkan tidak dapat dikembalikan ke status aktif.",
            confirmText = stringResource(R.string.customer_order_cancel_btn),
            isDestructive = true,
            onConfirm = {
                showCancelDialog = false
                viewModel.cancelOrder(orderId)
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_customer_order_detail),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadOrder(orderId) }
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
            when (val state = orderState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Detail pesanan belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadOrder(orderId) }
                    )
                }
                is UiState.Success -> {
                    CustomerOrderDetailContent(
                        order = state.data,
                        isUploading = isUploading,
                        isCancelling = isCancelling,
                        onPickAndUploadProof = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRequestCancelOrder = { showCancelDialog = true }
                    )
                }
            }
        }
    }
}

/**
 * Konten utama yang dapat digulir pada layar Detail Pesanan sesuai frame Figma `06 / Detail Pesanan`.
 *
 * Susunan kartu:
 * 1. Banner hero Dark Navy berisi tanggal transaksi, nomor pesanan, dan badge status.
 * 2. Kartu Ringkasan pesanan (daftar item beserta subtotal dan total belanja).
 * 3. Kartu Informasi pengiriman (alamat wajib + atribut dinamis `extra_attributes`).
 * 4. Kartu Transfer bank (rekening resmi, pratinjau bukti bayar yang dapat di-zoom, dan tombol unggah).
 * 5. Tombol Batalkan Pesanan lunak destruktif (khusus status `Menunggu Konfirmasi`).
 */
@Composable
private fun CustomerOrderDetailContent(
    order: OrderDto,
    isUploading: Boolean,
    isCancelling: Boolean,
    onPickAndUploadProof: () -> Unit,
    onRequestCancelOrder: () -> Unit
) {
    val proofUrl = remember(order.paymentProofUrl) {
        RetrofitClient.resolveImageUrl(order.paymentProofUrl)
    }
    val formattedDate = remember(order.createdAt) {
        formatCustomerOrderDateTime(order.createdAt)
    }
    val extraAttributes = remember(order.extraAttributes) {
        order.extractExtraAttributesMap()
    }
    val isWaitingConfirmation = order.status == OrderStatus.WAITING_CONFIRMATION
    val isBusy = isUploading || isCancelling
    var showFullProofDialog by remember { mutableStateOf(false) }

    // Modal zoom bukti transfer ketika gambar bukti diketuk pelanggan.
    if (showFullProofDialog && proofUrl != null) {
        PaymentProofZoomDialog(
            orderId = order.id,
            proofUrl = proofUrl,
            onDismiss = { showFullProofDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Dark Navy pesanan dengan tanggal & badge status.
        OrderDetailHeroHeader(
            orderId = order.id,
            formattedDate = formattedDate,
            status = order.status
        )

        // 2. Kartu Ringkasan item pesanan dan total pembayaran.
        OrderSummaryCard(order = order)

        // 3. Kartu Informasi alamat pengiriman dan catatan dinamis.
        OrderShippingCard(
            shippingAddress = order.shippingAddress,
            extraAttributes = extraAttributes
        )

        // 4. Kartu Transfer bank, pratinjau bukti, dan tombol unggah bukti (REQ-CUST-05).
        OrderPaymentCard(
            order = order,
            proofUrl = proofUrl,
            isWaitingConfirmation = isWaitingConfirmation,
            isUploading = isUploading,
            isBusy = isBusy,
            onZoomProof = { showFullProofDialog = true },
            onPickAndUploadProof = onPickAndUploadProof
        )

        // 5. Tombol pembatalan pesanan oleh pelanggan khusus saat masih Menunggu Konfirmasi (REQ-CUST-06).
        if (isWaitingConfirmation) {
            BikeSoftButton(
                text = if (isCancelling) {
                    "Membatalkan pesanan..."
                } else {
                    stringResource(R.string.customer_order_cancel_btn)
                },
                onClick = onRequestCancelOrder,
                isDestructive = true,
                enabled = !isBusy,
                leadingIcon = Icons.Outlined.Cancel
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * Kartu banner Dark Navy di bagian atas Detail Pesanan sesuai frame Figma `06 / Detail Pesanan`.
 * Menampilkan tanggal transaksi (uppercase), judul `Pesanan #ID`, dan badge status di sisi kanan.
 */
@Composable
private fun OrderDetailHeroHeader(
    orderId: Int,
    formattedDate: String,
    status: String
) {
    NavyConcentricHero(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        ringCenterXFraction = 0.88f,
        ringCenterYFraction = 0.45f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (formattedDate.isNotBlank()) {
                    Text(
                        text = formattedDate.uppercase().replace(", ", " / "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF93C5FD),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Pesanan #$orderId",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            StatusBadge(
                text = status,
                type = customerOrderBadgeType(status)
            )
        }
    }
}

/**
 * Kartu Ringkasan Pesanan berisi seluruh produk yang dibeli, kuantitas x harga satuan,
 * subtotal tiap baris, dan total belanja di bagian bawah.
 */
@Composable
private fun OrderSummaryCard(order: OrderDto) {
    BikeCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = "Ringkasan pesanan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BikeOnSurfaceLight
        )

        Spacer(modifier = Modifier.height(12.dp))

        order.items.forEachIndexed { index, item ->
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
                        text = item.productName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BikeOnSurfaceLight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.quantity} x ${formatCustomerOrderRupiah(item.price)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = formatCustomerOrderRupiah(item.subtotal),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
            }

            if (index < order.items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = BikeBorderLight.copy(alpha = 0.7f)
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
                text = "Total belanja",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )
            Text(
                text = formatCustomerOrderRupiah(order.totalAmount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BikeBluePrimary
            )
        }
    }
}

/**
 * Kartu Informasi Pengiriman yang menampilkan alamat tujuan utama beserta daftar pasangan
 * `extra_attributes` (mis. kurir atau patokan alamat) bila diisi saat checkout.
 */
@Composable
private fun OrderShippingCard(
    shippingAddress: String,
    extraAttributes: Map<String, String>
) {
    BikeCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = BikeBluePrimary,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = stringResource(R.string.customer_order_shipping_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BikeOnSurfaceLight
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = shippingAddress.ifBlank { "-" },
            style = MaterialTheme.typography.bodyMedium,
            color = BikeOnSurfaceLight
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = BikeBorderLight
        )

        if (extraAttributes.isEmpty()) {
            Text(
                text = "Catatan tambahan: —",
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        } else {
            Text(
                text = stringResource(R.string.customer_order_extra_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = BikeOnSurfaceLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            extraAttributes.forEach { (key, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = BikeOnSurfaceLight
                    )
                }
            }
        }
    }
}

/**
 * Kartu Transfer Bank & Bukti Pembayaran sesuai frame Figma `06 / Detail Pesanan`.
 *
 * Perilaku berdasarkan status pesanan:
 * - Status `Menunggu Konfirmasi`: menampilkan instruksi rekening BCA, pratinjau bukti (jika sudah ada),
 *   dan tombol `Unggah Bukti Transfer` / `Ganti Bukti Transfer`.
 * - Status selain itu (`Diproses`, `Selesai`, `Dibatalkan`): tombol unggah dikunci dan diganti
 *   banner informasi sesuai aturan SRS.
 */
@Composable
private fun OrderPaymentCard(
    order: OrderDto,
    proofUrl: String?,
    isWaitingConfirmation: Boolean,
    isUploading: Boolean,
    isBusy: Boolean,
    onZoomProof: () -> Unit,
    onPickAndUploadProof: () -> Unit
) {
    BikeCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalance,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "Transfer bank",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
            }

            StatusBadge(
                text = if (order.hasPaymentProof) "Bukti Terunggah" else "Belum Bayar",
                type = if (order.hasPaymentProof) BadgeType.INFO else BadgeType.WARNING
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

        Spacer(modifier = Modifier.height(12.dp))

        // Tampilkan pratinjau gambar jika bukti transfer sudah terunggah; ketuk untuk zoom penuh.
        if (proofUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BikeSurfaceVariantLight)
                    .border(1.dp, BikeBorderLight, RoundedCornerShape(14.dp))
                    .clickable(onClick = onZoomProof),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = proofUrl,
                    contentDescription = "Bukti transfer pesanan #${order.id}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Chip kecil penanda bahwa gambar bisa diketuk untuk diperbesar.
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
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            Text(
                text = "Setelah transfer, unggah foto bukti pembayaran (JPG atau PNG).",
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (isWaitingConfirmation) {
            BikePrimaryButton(
                text = if (order.hasPaymentProof) {
                    stringResource(R.string.customer_order_replace_proof)
                } else {
                    stringResource(R.string.customer_order_upload_proof)
                },
                onClick = onPickAndUploadProof,
                enabled = !isBusy,
                isLoading = isUploading,
                leadingIcon = Icons.Outlined.CloudUpload
            )
        } else {
            BikeInfoBanner(
                text = stringResource(R.string.customer_order_proof_locked),
                type = BadgeType.NEUTRAL
            )
        }
    }
}

/**
 * Dialog pratinjau penuh (zoom) untuk memeriksa foto bukti transfer pesanan.
 * Memakai `ContentScale.Fit` agar seluruh detail nominal dan tanggal pada struk transfer terlihat utuh.
 */
@Composable
private fun PaymentProofZoomDialog(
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
                            text = "BUKTI TRANSFER",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikeBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pesanan #$orderId",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BikeOnSurfaceLight
                        )
                    }
                    TopBarCircleIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Tutup pratinjau",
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