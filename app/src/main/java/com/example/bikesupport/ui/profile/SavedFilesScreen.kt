package com.example.bikesupport.ui.profile

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Visibility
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
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSoftButton
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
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
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.util.UiState

/**
 * Layar Manajemen Berkas Tersimpan lokal pada `context.filesDir` (memenuhi REQ-FILE-01).
 *
 * Cara kerja & alur MVVM:
 * - Memicu pemindaian direktori internal aplikasi saat layar dibuka via `LaunchedEffect(Unit)`.
 * - Mengamati tiga state dari `SavedFilesViewModel`:
 *   1. `filesState` untuk daftar file yang telah disaring berdasarkan `selectedFilter`.
 *   2. `selectedFilter` untuk menyorot chip filter aktif (`Semua` / kategori file).
 *   3. `actionState` untuk menampilkan hasil hapus berkas lokal melalui Toast.
 * - Penghapusan di layar ini hanya menghapus salinan gambar di perangkat lokal, tidak menghapus
 *   foto yang sudah tersimpan di server backend.
 */
@Composable
fun SavedFilesScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: SavedFilesViewModel = viewModel()

    val filesState by viewModel.filesState.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    // State lokal UI untuk membuka dialog pratinjau penuh atau dialog konfirmasi hapus.
    var previewingItem by remember { mutableStateOf<SavedImageItem?>(null) }
    var deletingItem by remember { mutableStateOf<SavedImageItem?>(null) }

    // Memuat daftar gambar lokal satu kali saat layar pertama kali ditampilkan.
    LaunchedEffect(Unit) {
        viewModel.loadFiles(context)
    }

    // Merespons hasil aksi hapus berkas (sukses/gagal) dan mereset state agar Toast tidak berulang.
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                previewingItem = null
                deletingItem = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                deletingItem = null
                viewModel.resetActionState()
            }
            else -> Unit
        }
    }

    // Modal pratinjau gambar lokal sesuai frame Figma `05 / Pratinjau Berkas`.
    previewingItem?.let { item ->
        SavedFilePreviewDialog(
            item = item,
            onDismiss = { previewingItem = null },
            onDeleteRequest = {
                previewingItem = null
                deletingItem = item
            }
        )
    }

    // Dialog konfirmasi destruktif menggunakan komponen bersama dari CommonComponents.kt.
    deletingItem?.let { item ->
        ConfirmActionDialog(
            title = "Hapus berkas lokal?",
            message = "Berkas \"${item.name}\" akan dihapus dari penyimpanan perangkat ini.",
            warningText = "Menghapus berkas hanya menghapus salinan di perangkat. Foto di server tidak ikut terhapus.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteFile(context, item)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_saved_files),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadFiles(context) }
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
            // Header bagian dan info banner sesuai tata letak Figma `07 / Berkas Tersimpan`.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BikeSectionHeader(
                    eyebrow = "PENYIMPANAN LOKAL",
                    title = "Penyimpanan lokal",
                    subtitle = "Lihat foto produk dan bukti transfer yang tersimpan di perangkat ini."
                )

                BikeInfoBanner(
                    text = stringResource(R.string.saved_files_info),
                    type = BadgeType.INFO
                )
            }

            // Filter kategori berkas memakai chip pil agar lebar teks tidak terpotong di layar sempit.
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SavedFileFilter.entries) { filter ->
                    BikeFilterChip(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        onClick = { viewModel.onFilterChange(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Menangani 3 kondisi UI (Loading, Error, Success/Empty) secara eksplisit.
            when (val state = filesState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Berkas belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadFiles(context) }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_saved_files_title),
                            subtitle = if (selectedFilter != SavedFileFilter.ALL) {
                                "Tidak ada berkas untuk kategori \"${selectedFilter.label}\"."
                            } else {
                                stringResource(R.string.empty_saved_files_subtitle)
                            },
                            icon = Icons.Outlined.FolderOpen
                        )
                    } else {
                        // Baris judul daftar dan total gambar mengikuti pola Figma.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daftar berkas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikeOnSurfaceLight
                            )
                            Text(
                                text = "${state.data.size} gambar",
                                style = MaterialTheme.typography.bodySmall,
                                color = BikeOnSurfaceVariantLight
                            )
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // `key = absolutePath` membantu Compose melacak item saat salah satu file dihapus.
                            items(items = state.data, key = { it.file.absolutePath }) { item ->
                                SavedFileItemCard(
                                    item = item,
                                    onPreviewClick = { previewingItem = item },
                                    onDeleteClick = { deletingItem = item }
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
 * Kartu satu baris berkas gambar lokal sesuai referensi Figma `07 / Berkas Tersimpan`.
 *
 * Susunan elemen:
 * - Thumbnail gambar berbingkai halus di kiri (`AsyncImage` Coil langsung membaca `java.io.File`).
 * - Nama berkas, badge kategori, ekstensi/ukuran, serta tanggal simpan di tengah.
 * - Tombol pratinjau berkotak biru lembut (`BikeBlueSoft`) dan tombol hapus merah di kanan.
 */
@Composable
private fun SavedFileItemCard(
    item: SavedImageItem,
    onPreviewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    BikeCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onPreviewClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.file,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BikeSurfaceVariantLight)
                    .border(1.dp, BikeBorderLight, RoundedCornerShape(12.dp))
            )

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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.categoryLabel} · ${item.extensionLabel} · ${item.sizeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.lastModifiedLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = BikeOnSurfaceVariantLight.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Tombol pratinjau dalam kotak biru lembut sesuai Figma.
            Surface(
                onClick = onPreviewClick,
                shape = RoundedCornerShape(12.dp),
                color = BikeBlueSoft,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = stringResource(R.string.saved_files_preview_title),
                        tint = BikeBluePrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Tombol hapus langsung dengan warna merah semantik tanpa memenuhi lebar kartu.
            Surface(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.btn_delete),
                        tint = StatusError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dialog pratinjau gambar lokal penuh sesuai frame Figma `05 / Pratinjau Berkas`.
 *
 * Menggunakan `DialogProperties(usePlatformDefaultWidth = false)` supaya lebar modal dapat
 * diatur presisi dengan margin 20dp di kiri-kanan sehingga foto lebih lega dilihat.
 */
@Composable
private fun SavedFilePreviewDialog(
    item: SavedImageItem,
    onDismiss: () -> Unit,
    onDeleteRequest: () -> Unit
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header modal berisi judul pratinjau dan tombol tutup bulat.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BERKAS TERSIMPAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikeBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.saved_files_preview_title),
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

                // Bingkai gambar berasio tinggi fleksibel dengan ContentScale.Fit agar foto tidak terpotong.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BikeSurfaceVariantLight)
                        .border(1.dp, BikeBorderLight, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = item.file,
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }

                // Kartu metadata berkas di bawah pratinjau gambar sesuai Figma.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BikeBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = BikeBluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BikeOnSurfaceLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.extensionLabel} · ${item.categoryLabel} · ${item.sizeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BikeOnSurfaceVariantLight
                        )
                    }
                }

                HorizontalDivider(color = BikeBorderLight)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = item.categoryLabel,
                        type = if (item.isPaymentProof) BadgeType.INFO else BadgeType.SUCCESS
                    )
                    Text(
                        text = "Disimpan: ${item.lastModifiedLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )
                }

                // Tombol aksi destruktif lunak di bagian bawah modal sesuai desain Figma.
                BikeSoftButton(
                    text = "Hapus berkas lokal",
                    onClick = onDeleteRequest,
                    isDestructive = true,
                    leadingIcon = Icons.Outlined.Delete
                )
            }
        }
    }
}