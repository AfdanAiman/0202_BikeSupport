package com.example.bikesupport.ui.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.UserRole
import com.example.bikesupport.data.remote.dto.UserStatus
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeSectionHeader
import com.example.bikesupport.ui.common.BikeSoftButton
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.common.TopBarCircleIconButton
import com.example.bikesupport.ui.theme.BikeBackgroundLight
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeNavyDark
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.util.UiState

/**
 * Layar Profil ringkas bersama untuk Admin dan Customer (memenuhi REQ-PROF-01).
 *
 * Cara kerja & kesesuaian SRS + Figma:
 * - Data profil diambil secara langsung dari server (`GET /api/users/me`) melalui `ProfileViewModel`,
 *   namun tetap memiliki nilai cadangan (`fallbackName`, `fallbackEmail`, `fallbackRole`) dari
 *   sesi DataStore agar layar tetap informatif saat offline.
 * - Tidak menyediakan fitur ubah profil atau kata sandi sesuai batasan SRS.
 * - Tata letak otomatis menyesuaikan peran: Customer memakai kartu hero Navy, sedangkan Admin
 *   memakai kartu identitas Admin putih bersegmen sesuai Figma.
 */
@Composable
fun ProfileScreen(
    fallbackName: String,
    fallbackEmail: String,
    fallbackRole: String,
    onNavigateToSavedFiles: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.provideFactory(context)
    )

    val profileState by viewModel.profileState.collectAsState()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    // Prioritaskan data terbaru dari API; gunakan data sesi lokal jika masih memuat/offline.
    val liveProfile = (profileState as? UiState.Success)?.data
    val displayName = liveProfile?.name.orEmpty().ifBlank { fallbackName }.ifBlank { "-" }
    val displayEmail = liveProfile?.email.orEmpty().ifBlank { fallbackEmail }.ifBlank { "-" }
    val displayRole = liveProfile?.role.orEmpty().ifBlank { fallbackRole }.ifBlank { UserRole.CUSTOMER }
    val displayStatus = liveProfile?.status.orEmpty().ifBlank { UserStatus.ACTIVE }
    val isAdmin = displayRole.equals(UserRole.ADMIN, ignoreCase = true)

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.profile_logout_confirm_title),
            message = stringResource(R.string.profile_logout_confirm_message),
            confirmText = stringResource(R.string.btn_logout),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.nav_profile),
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadProfile() }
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
            if (profileState is UiState.Loading || profileState is UiState.Idle) {
                LoadingView()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Banner peringatan jika refresh profil gagal (mis. server offline), disertai tombol coba lagi.
                    if (profileState is UiState.Error) {
                        ProfileErrorRetryCard(
                            message = (profileState as UiState.Error).message,
                            onRetry = { viewModel.loadProfile() }
                        )
                    }

                    if (isAdmin) {
                        AdminProfileContent(
                            name = displayName,
                            email = displayEmail,
                            role = displayRole,
                            onNavigateToSavedFiles = onNavigateToSavedFiles,
                            onLogoutClick = { showLogoutDialog = true }
                        )
                    } else {
                        CustomerProfileContent(
                            name = displayName,
                            email = displayEmail,
                            role = displayRole,
                            status = displayStatus,
                            onNavigateToSavedFiles = onNavigateToSavedFiles,
                            onLogoutClick = { showLogoutDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Konten layar Profil khusus Customer sesuai frame Figma `07 / Profil Customer`:
 * terdiri dari header `AKUN SAYA`, kartu hero Navy dengan lingkaran konsentris, kartu detail
 * informasi akun, pintasan Berkas Tersimpan, dan tombol Keluar merah muda lembut.
 */
@Composable
private fun CustomerProfileContent(
    name: String,
    email: String,
    role: String,
    status: String,
    onNavigateToSavedFiles: () -> Unit,
    onLogoutClick: () -> Unit
) {
    BikeSectionHeader(
        eyebrow = "AKUN SAYA",
        title = "Profil pelanggan",
        subtitle = "Informasi akun dan berkas di perangkat."
    )

    // Kartu hero gelap bergaya kartu keanggotaan sesuai desain Figma.
    NavyConcentricHero(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        ringCenterXFraction = 0.86f,
        ringCenterYFraction = 0.50f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "BIKESUPPORT / ${role.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF93C5FD),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC5D4E8)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    // Kartu ringkasan informasi akun dengan badge peran.
    BikeCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = stringResource(R.string.profile_info_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BikeOnSurfaceLight
        )
        Spacer(modifier = Modifier.height(12.dp))

        ProfileDetailRow(label = "Nama", value = name)
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            color = BikeBorderLight
        )
        ProfileDetailRow(label = "Email", value = email)
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            color = BikeBorderLight
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Peran",
                style = MaterialTheme.typography.bodyMedium,
                color = BikeOnSurfaceVariantLight
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(text = role, type = BadgeType.SUCCESS)
                if (!status.equals(UserStatus.ACTIVE, ignoreCase = true)) {
                    StatusBadge(text = status, type = BadgeType.ERROR)
                }
            }
        }
    }

    // Pintasan menuju layar manajemen gambar lokal di `context.filesDir` (REQ-FILE-01).
    SavedFilesMenuCard(
        subtitle = "Lihat gambar yang disimpan di perangkat.",
        onClick = onNavigateToSavedFiles
    )

    BikeSoftButton(
        text = stringResource(R.string.btn_logout),
        onClick = onLogoutClick,
        isDestructive = true,
        leadingIcon = Icons.AutoMirrored.Filled.Logout
    )
}

/**
 * Konten layar Profil khusus Admin sesuai frame Figma `08 / Profil Admin`:
 * terdiri dari header `ADMIN / Akun admin`, kartu identitas putih dengan ikon kotak Navy,
 * seksi `Penyimpanan`, dan seksi `Sesi` dengan tombol Keluar berbingkai halus.
 */
@Composable
private fun AdminProfileContent(
    name: String,
    email: String,
    role: String,
    onNavigateToSavedFiles: () -> Unit,
    onLogoutClick: () -> Unit
) {
    BikeSectionHeader(
        eyebrow = "ADMIN",
        title = "Akun admin",
        subtitle = "Informasi akun untuk operasional BikeSupport."
    )

    // Kartu identitas admin sesuai gaya operasional Figma.
    BikeCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BikeNavyDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AdminPanelSettings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                StatusBadge(text = role, type = BadgeType.INFO)
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 14.dp),
            color = BikeBorderLight
        )

        Text(
            text = "EMAIL",
            style = MaterialTheme.typography.labelSmall,
            color = BikeOnSurfaceVariantLight
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = email,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = BikeOnSurfaceLight
        )
    }

    // Seksi Penyimpanan lokal.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Penyimpanan",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )
        SavedFilesMenuCard(
            subtitle = "Foto produk dan bukti transfer lokal",
            onClick = onNavigateToSavedFiles
        )
    }

    // Seksi Sesi akun dengan tombol keluar putih berbingkai halus dan teks merah.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Sesi",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )
        OutlinedButton(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BikeBorderLight),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BikeSurfaceLight,
                contentColor = StatusError
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.btn_logout),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Kartu pintasan pakai ulang menuju layar Berkas Tersimpan (`REQ-FILE-01`).
 * Dipakai oleh `CustomerProfileContent` dan `AdminProfileContent` agar struktur aksi konsisten.
 */
@Composable
private fun SavedFilesMenuCard(
    subtitle: String,
    onClick: () -> Unit
) {
    BikeCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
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
                    imageVector = Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    tint = BikeBluePrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.title_saved_files),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = BikeOnSurfaceVariantLight
            )
        }
    }
}

/**
 * Kartu peringatan jaringan di bagian atas layar Profil saat pemuatan `GET /users/me` gagal.
 * Menyediakan aksi `Coba Lagi` agar pengguna dapat memuat ulang profil tanpa keluar layar.
 */
@Composable
private fun ProfileErrorRetryCard(
    message: String,
    onRetry: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BikeInfoBanner(
            text = message,
            type = BadgeType.ERROR
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onRetry) {
                Text(
                    text = stringResource(R.string.btn_retry),
                    color = BikeBluePrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Baris pasangan label-nilai di dalam kartu Informasi Akun pada Profil Customer.
 */
@Composable
private fun ProfileDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = BikeOnSurfaceVariantLight
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )
    }
}