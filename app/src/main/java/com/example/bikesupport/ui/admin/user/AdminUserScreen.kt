package com.example.bikesupport.ui.admin.user

import android.util.Patterns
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.UserAccountDto
import com.example.bikesupport.data.remote.dto.UserRole
import com.example.bikesupport.data.remote.dto.UserStatus
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeCard
import com.example.bikesupport.ui.common.BikeFilterChip
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.BikeSearchField
import com.example.bikesupport.ui.common.BikeSectionHeader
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
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.ui.theme.StatusSuccess
import com.example.bikesupport.ui.theme.StatusSuccessContainer
import com.example.bikesupport.util.UiState

/**
 * Layar Kelola Pengguna Admin (memenuhi REQ-USR-01 s.d. REQ-USR-05).
 *
 * Cara kerja & kepatuhan SRS:
 * - Mengamati daftar akun (`usersState`), `currentUserId` (dari `/users/me`), pencarian, serta
 *   kombinasi filter peran (`Admin`/`Customer`) dan status (`Aktif`/`Nonaktif`).
 * - Memproteksi akun sendiri (`isSelf`): kartu akun yang sedang login menampilkan badge `Akun Anda`
 *   tanpa tombol Nonaktifkan maupun Hapus.
 * - Tambah akun baru dari sisi Admin otomatis mengunci peran menjadi `Admin` (`REQ-USR-03`).
 */
@Composable
fun AdminUserScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel: AdminUserViewModel = viewModel(
        factory = AdminUserViewModel.provideFactory(context)
    )

    val usersState by viewModel.usersState.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val roleFilter by viewModel.roleFilter.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var togglingStatusUser by remember { mutableStateOf<UserAccountDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserAccountDto?>(null) }

    // Merespons hasil aksi tambah Admin, ubah status akun, dan hapus akun.
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showAddDialog = false
                togglingStatusUser = null
                deletingUser = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                if (!showAddDialog) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    togglingStatusUser = null
                    deletingUser = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Modal Tambah Akun Admin sesuai frame Figma `06 / Tambah Admin` (REQ-USR-03).
    if (showAddDialog) {
        AddAdminDialog(
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { name, email, password ->
                viewModel.createAdmin(
                    name = name,
                    email = email,
                    password = password
                )
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    showAddDialog = false
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog konfirmasi Nonaktifkan / Aktifkan akun pengguna (REQ-USR-04).
    togglingStatusUser?.let { user ->
        val willDeactivate = user.isActive
        ConfirmActionDialog(
            title = if (willDeactivate) "Nonaktifkan akun?" else "Aktifkan akun?",
            message = if (willDeactivate) {
                "Akun \"${user.name}\" (${user.email}) akan dinonaktifkan."
            } else {
                "Akun \"${user.name}\" (${user.email}) akan diaktifkan kembali."
            },
            warningText = if (willDeactivate) {
                "Pengguna dengan status Nonaktif tidak dapat masuk ke aplikasi sampai diaktifkan kembali."
            } else {
                null
            },
            confirmText = if (willDeactivate) {
                stringResource(R.string.btn_deactivate)
            } else {
                stringResource(R.string.btn_activate)
            },
            isDestructive = willDeactivate,
            onConfirm = {
                viewModel.toggleUserStatus(user)
                togglingStatusUser = null
            },
            onDismiss = { togglingStatusUser = null }
        )
    }

    // Dialog konfirmasi hapus akun Admin vs Customer sesuai aturan pesan SRS (REQ-USR-05).
    deletingUser?.let { user ->
        ConfirmActionDialog(
            title = if (user.isAdmin) "Hapus Akun Admin?" else "Hapus Akun Customer?",
            message = if (user.isAdmin) {
                "Akun Admin \"${user.name}\" (${user.email}) akan dihapus permanen dan tidak dapat dikembalikan."
            } else {
                "Akun Customer \"${user.name}\" (${user.email}) akan dihapus permanen."
            },
            warningText = if (user.isAdmin) {
                null
            } else {
                "Penghapusan ditolak oleh server jika akun Customer sudah memiliki riwayat pesanan."
            },
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteUser(user.id)
                deletingUser = null
            },
            onDismiss = { deletingUser = null }
        )
    }

    Scaffold(
        containerColor = BikeBackgroundLight,
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_users),
                onNavigateBack = onNavigateBack,
                actions = {
                    TopBarCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        onClick = { viewModel.loadUsers() }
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
            // Pencarian nama/email pengguna sesuai Figma `06 / Kelola Pengguna`.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
            ) {
                BikeSearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.search_user_hint),
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.loadUsers(searchQuery, roleFilter, statusFilter)
                    }
                )
            }

            // Filter Peran (`Semua Peran`, `Admin`, `Customer`).
            UserFilterChipRow(
                options = listOf(
                    null to "Semua Peran",
                    UserRole.ADMIN to UserRole.ADMIN,
                    UserRole.CUSTOMER to UserRole.CUSTOMER
                ),
                selectedValue = roleFilter,
                onSelect = viewModel::onRoleFilterChange
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Filter Status (`Semua Status`, `Aktif`, `Nonaktif`).
            UserFilterChipRow(
                options = listOf(
                    null to "Semua Status",
                    UserStatus.ACTIVE to UserStatus.ACTIVE,
                    UserStatus.INACTIVE to UserStatus.INACTIVE
                ),
                selectedValue = statusFilter,
                onSelect = viewModel::onStatusFilterChange
            )

            // Baris tajuk daftar pengguna + tombol inline "+ Tambah Admin" sesuai Figma `06 / Kelola Pengguna`.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar pengguna",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )

                Button(
                    onClick = {
                        viewModel.resetActionState()
                        showAddDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BikeBluePrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tambah Admin",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            when (val state = usersState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
                        title = "Pengguna belum dapat dimuat",
                        message = state.message,
                        onRetry = { viewModel.loadUsers() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_user_title),
                            subtitle = if (searchQuery.isNotBlank() || roleFilter != null || statusFilter != null) {
                                "Tidak ditemukan akun pengguna sesuai pencarian atau filter."
                            } else {
                                stringResource(R.string.empty_user_subtitle)
                            },
                            icon = Icons.Outlined.People
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 2.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = state.data, key = { it.id }) { user ->
                                UserAccountCard(
                                    user = user,
                                    isSelf = currentUserId != null && user.id == currentUserId,
                                    onToggleStatusClick = { togglingStatusUser = user },
                                    onDeleteClick = { deletingUser = user }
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
 * Baris chip filter horizontal pakai ulang untuk menyaring Peran maupun Status pengguna.
 */
@Composable
private fun UserFilterChipRow(
    options: List<Pair<String?, String>>,
    selectedValue: String?,
    onSelect: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { (value, label) ->
            BikeFilterChip(
                label = label,
                selected = selectedValue == value,
                onClick = { onSelect(value) }
            )
        }
    }
}

/**
 * Kartu 1 akun pengguna sesuai frame Figma `06 / Kelola Pengguna`.
 *
 * Susunan elemen:
 * - Baris atas: avatar ikon peran (Admin vs Customer), nama & email, serta tombol aksi ikon di
 *   kanan (Aktifkan/Nonaktifkan & Hapus — otomatis disembunyikan bila `isSelf == true`).
 * - Baris bawah: deretan badge `Admin`/`Customer`, `Aktif`/`Nonaktif`, dan `Akun Anda` (bila akun sendiri).
 */
@Composable
private fun UserAccountCard(
    user: UserAccountDto,
    isSelf: Boolean,
    onToggleStatusClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (user.isAdmin) BikeBlueSoft else BikeSurfaceVariantLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (user.isAdmin) {
                        Icons.Outlined.AdminPanelSettings
                    } else {
                        Icons.Outlined.Person
                    },
                    contentDescription = null,
                    tint = if (user.isAdmin) BikeBluePrimary else BikeOnSurfaceVariantLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = BikeOnSurfaceVariantLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Tombol ubah status dan hapus hanya muncul untuk akun selain akun yang sedang login.
            if (!isSelf) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val toggleBg = if (user.isActive) StatusErrorContainer else StatusSuccessContainer
                    val toggleFg = if (user.isActive) StatusError else StatusSuccess
                    Surface(
                        onClick = onToggleStatusClick,
                        shape = RoundedCornerShape(10.dp),
                        color = toggleBg,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (user.isActive) {
                                    Icons.Outlined.Block
                                } else {
                                    Icons.Outlined.CheckCircle
                                },
                                contentDescription = if (user.isActive) {
                                    stringResource(R.string.btn_deactivate)
                                } else {
                                    stringResource(R.string.btn_activate)
                                },
                                tint = toggleFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(10.dp),
                        color = StatusErrorContainer.copy(alpha = 0.55f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.btn_delete),
                                tint = StatusError,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                text = user.role,
                type = if (user.isAdmin) BadgeType.INFO else BadgeType.NEUTRAL
            )
            StatusBadge(
                text = user.status,
                type = if (user.isActive) BadgeType.SUCCESS else BadgeType.ERROR
            )
            if (isSelf) {
                StatusBadge(
                    text = "Akun Anda",
                    type = BadgeType.WARNING
                )
            }
        }
    }
}

/**
 * Dialog Tambah Akun Admin sesuai frame Figma `06 / Tambah Admin` (REQ-USR-03).
 *
 * Fitur & validasi:
 * - Menampilkan kartu peran otomatis `Administrator` (`Admin`) tanpa pilihan peran Customer.
 * - Membersihkan whitespace pada email sebelum validasi format dan memverifikasi panjang sandi >= 6.
 */
@Composable
private fun AddAdminDialog(
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (
        name: String,
        email: String,
        password: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    val errNameRequired = stringResource(R.string.user_name_required)
    val errEmailInvalid = stringResource(R.string.user_email_invalid)
    val errPasswordShort = stringResource(R.string.user_password_min_length)
    val displayedError = localError ?: serverError

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding(),
            shape = RoundedCornerShape(22.dp),
            color = BikeBackgroundLight,
            border = BorderStroke(1.dp, BikeBorderLight),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header modal Tambah Pengguna.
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
                                text = "Tambah pengguna",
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

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BikeSectionHeader(
                        eyebrow = "AKSES ADMIN",
                        title = "Tambah akun Admin",
                        subtitle = "Isi identitas untuk membuat akun operasional toko."
                    )

                    // Kartu penanda peran terkunci otomatis sebagai Administrator.
                    BikeCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BikeBlueSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = BikeBluePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Peran akun baru",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BikeOnSurfaceVariantLight
                                )
                                Text(
                                    text = "Administrator",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BikeOnSurfaceLight
                                )
                            }
                            StatusBadge(text = "Admin", type = BadgeType.INFO)
                        }
                    }

                    // Kartu input identitas Admin baru.
                    BikeCard(contentPadding = PaddingValues(14.dp)) {
                        BikeLabeledTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.user_name_label)} *",
                            placeholder = "Nama pengguna",
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = email,
                            onValueChange = { input ->
                                // Menghapus spasi agar input email yang ditempel dari clipboard tetap valid.
                                email = input.replace(Regex("[\\s\\u00A0]+"), "")
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.user_email_label)} *",
                            placeholder = "nama@contoh.id",
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        BikeLabeledTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                                onClearServerError()
                            },
                            label = "${stringResource(R.string.user_password_label)} *",
                            placeholder = "Masukkan kata sandi",
                            helperText = "Minimal 6 karakter.",
                            enabled = !isLoading,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = null,
                                        tint = BikePlaceholderLight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            )
                        )
                    }

                    Text(
                        text = "* Semua kolom wajib diisi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BikeOnSurfaceVariantLight
                    )

                    BikeInfoBanner(
                        text = "Akun baru otomatis mendapat peran Admin dengan status Aktif.",
                        type = BadgeType.INFO
                    )

                    if (!displayedError.isNullOrBlank()) {
                        BikeInfoBanner(
                            text = displayedError,
                            type = BadgeType.ERROR
                        )
                    }
                }

                // Footer tombol Buat akun Admin penuh lebar sesuai Figma.
                Surface(color = BikeSurfaceLight) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = BikeBorderLight)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            BikePrimaryButton(
                                text = "Buat akun Admin",
                                isLoading = isLoading,
                                onClick = {
                                    val trimmedName = name.trim()
                                    val trimmedEmail = email.trim().lowercase()
                                    val validationError = validateAddAdminForm(
                                        name = trimmedName,
                                        email = trimmedEmail,
                                        password = password,
                                        errNameRequired = errNameRequired,
                                        errEmailInvalid = errEmailInvalid,
                                        errPasswordShort = errPasswordShort
                                    )
                                    if (validationError != null) {
                                        localError = validationError
                                    } else {
                                        localError = null
                                        onSave(trimmedName, trimmedEmail, password)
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
 * Fungsi validasi murni untuk formulir Tambah Akun Admin sebelum dikirim ke `AdminUserViewModel`.
 */
private fun validateAddAdminForm(
    name: String,
    email: String,
    password: String,
    errNameRequired: String,
    errEmailInvalid: String,
    errPasswordShort: String
): String? {
    return when {
        name.isBlank() -> errNameRequired
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> errEmailInvalid
        password.length < 6 -> errPasswordShort
        else -> null
    }
}