package com.example.bikesupport.ui.admin.user

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.UserAccountDto
import com.example.bikesupport.data.remote.dto.UserRole
import com.example.bikesupport.data.remote.dto.UserStatus
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState

@Composable
fun AdminUserScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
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

    togglingStatusUser?.let { user ->
        val willDeactivate = user.isActive
        ConfirmActionDialog(
            title = if (willDeactivate) "Nonaktifkan Akun?" else "Aktifkan Akun?",
            message = if (willDeactivate) {
                "Akun \"${user.name}\" (${user.email}) akan diblokir dan tidak dapat masuk ke aplikasi sampai diaktifkan kembali."
            } else {
                "Akun \"${user.name}\" (${user.email}) akan diaktifkan kembali dan dapat masuk ke aplikasi."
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

    deletingUser?.let { user ->
        val deleteMessage = if (user.isAdmin) {
            "Akun Admin \"${user.name}\" (${user.email}) akan dihapus permanen dan tidak dapat dikembalikan."
        } else {
            "Akun Customer \"${user.name}\" (${user.email}) akan dihapus permanen. Penghapusan ditolak oleh server jika akun ini sudah memiliki riwayat pesanan."
        }
        ConfirmActionDialog(
            title = if (user.isAdmin) "Hapus Akun Admin?" else "Hapus Akun Customer?",
            message = deleteMessage,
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
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_users),
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadUsers() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.resetActionState()
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_user_title)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_user_hint)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { viewModel.loadUsers(searchQuery, roleFilter, statusFilter) }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = 2.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserFilterButton(
                    label = "Semua Peran",
                    selected = roleFilter == null,
                    onClick = { viewModel.onRoleFilterChange(null) },
                    modifier = Modifier.weight(1f)
                )
                UserFilterButton(
                    label = UserRole.ADMIN,
                    selected = roleFilter == UserRole.ADMIN,
                    onClick = { viewModel.onRoleFilterChange(UserRole.ADMIN) },
                    modifier = Modifier.weight(1f)
                )
                UserFilterButton(
                    label = UserRole.CUSTOMER,
                    selected = roleFilter == UserRole.CUSTOMER,
                    onClick = { viewModel.onRoleFilterChange(UserRole.CUSTOMER) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = 4.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserFilterButton(
                    label = "Semua Status",
                    selected = statusFilter == null,
                    onClick = { viewModel.onStatusFilterChange(null) },
                    modifier = Modifier.weight(1f)
                )
                UserFilterButton(
                    label = UserStatus.ACTIVE,
                    selected = statusFilter == UserStatus.ACTIVE,
                    onClick = { viewModel.onStatusFilterChange(UserStatus.ACTIVE) },
                    modifier = Modifier.weight(1f)
                )
                UserFilterButton(
                    label = UserStatus.INACTIVE,
                    selected = statusFilter == UserStatus.INACTIVE,
                    onClick = { viewModel.onStatusFilterChange(UserStatus.INACTIVE) },
                    modifier = Modifier.weight(1f)
                )
            }

            when (val state = usersState) {
                is UiState.Loading, is UiState.Idle -> LoadingView()
                is UiState.Error -> {
                    ErrorView(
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
                            icon = Icons.Default.People
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_medium),
                                end = dimensionResource(R.dimen.padding_medium),
                                top = dimensionResource(R.dimen.padding_small),
                                bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = state.data, key = { it.id }) { user ->
                                UserAccountCard(
                                    user = user,
                                    isSelf = currentUserId != null && user.id == currentUserId,
                                    onToggleStatusClick = {
                                        togglingStatusUser = user
                                    },
                                    onDeleteClick = {
                                        deletingUser = user
                                    }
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
private fun UserFilterButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = modifier
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = modifier
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun UserAccountCard(
    user: UserAccountDto,
    isSelf: Boolean,
    onToggleStatusClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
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
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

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

            if (!isSelf) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.btn_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedButton(
                        onClick = onToggleStatusClick,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (user.isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (user.isActive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (user.isActive) {
                                stringResource(R.string.btn_deactivate)
                            } else {
                                stringResource(R.string.btn_activate)
                            },
                            color = if (user.isActive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tambah Akun Admin",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                StatusBadge(
                    text = "Peran Otomatis: Admin",
                    type = BadgeType.INFO
                )

                Text(
                    text = "Akun baru yang ditambahkan melalui menu ini otomatis berperan sebagai Admin dengan status Aktif.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.user_name_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.user_email_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.user_password_label)) },
                    placeholder = { Text("Minimal 6 karakter") },
                    singleLine = true,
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
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = null
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!displayedError.isNullOrBlank()) {
                    Text(
                        text = displayedError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedEmail = email.trim().lowercase()

                    when {
                        trimmedName.isBlank() -> localError = errNameRequired
                        !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                            localError = errEmailInvalid
                        }
                        password.length < 6 -> localError = errPasswordShort
                        else -> {
                            localError = null
                            onSave(trimmedName, trimmedEmail, password)
                        }
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = stringResource(R.string.btn_save))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        }
    )
}