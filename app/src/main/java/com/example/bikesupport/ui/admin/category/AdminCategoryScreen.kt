package com.example.bikesupport.ui.admin.category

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.R
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.ErrorView
import com.example.bikesupport.ui.common.LoadingView
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.util.UiState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.bikesupport.ui.common.DynamicKeyValueInput
import com.example.bikesupport.ui.common.KeyValuePair

@Composable
fun AdminCategoryScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModel.provideFactory(context)
    )

    val categoriesState by viewModel.categoriesState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showFormDialog by rememberSaveable { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDto?>(null) }

    // Tangani hasil aksi Tambah / Edit / Hapus
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                showFormDialog = false
                editingCategory = null
                deletingCategory = null
                viewModel.resetActionState()
            }
            is UiState.Error -> {
                // Jika dialog form sedang tidak terbuka (misal error saat Hapus), tampilkan Toast
                if (!showFormDialog) {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    deletingCategory = null
                    viewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    // Dialog Tambah / Edit Kategori (komponen pakai ulang)
    if (showFormDialog) {
        CategoryFormDialog(
            initialCategory = editingCategory,
            isLoading = actionState is UiState.Loading,
            serverError = (actionState as? UiState.Error)?.message,
            onClearServerError = {
                if (actionState is UiState.Error) viewModel.resetActionState()
            },
            onSave = { name, description, extraAttributes ->          // <-- ubah dari rawAttributes
                val target = editingCategory
                if (target == null) {
                    viewModel.createCategory(name, description, extraAttributes)
                } else {
                    viewModel.updateCategory(target.id, name, description, extraAttributes)
                }
            },
            onDismiss = {
                if (actionState !is UiState.Loading) {
                    showFormDialog = false
                    editingCategory = null
                    viewModel.resetActionState()
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Kategori
    deletingCategory?.let { category ->
        ConfirmActionDialog(
            title = "Hapus Kategori?",
            message = "Kategori \"${category.name}\" akan dihapus permanen. Kategori yang masih memiliki produk aktif tidak dapat dihapus.",
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteCategory(category.id)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    Scaffold(
        topBar = {
            BikeSupportTopBar(
                title = stringResource(R.string.title_admin_categories),
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadCategories() }) {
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
                    editingCategory = null
                    viewModel.resetActionState()
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_category)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Kolom Pencarian (Search)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_category_hint)) },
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
                    onSearch = { viewModel.loadCategories(searchQuery) }
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    )
            )

            // Daftar Kategori
            when (val state = categoriesState) {
                is UiState.Loading, is UiState.Idle -> {
                    LoadingView()
                }
                is UiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadCategories() }
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = stringResource(R.string.empty_category_title),
                            subtitle = if (searchQuery.isNotBlank()) {
                                "Tidak ditemukan kategori dengan kata kunci \"$searchQuery\"."
                            } else {
                                stringResource(R.string.empty_category_subtitle)
                            },
                            icon = Icons.Default.Category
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
                            items(items = state.data, key = { it.id }) { category ->
                                CategoryItemCard(
                                    category = category,
                                    onEditClick = {
                                        editingCategory = category
                                        viewModel.resetActionState()
                                        showFormDialog = true
                                    },
                                    onDeleteClick = {
                                        deletingCategory = category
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
private fun CategoryItemCard(
    category: CategoryDto,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val attributes = remember(category.extraAttributes) {
        category.extractExtraAttributes()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!category.description.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = category.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_category),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.btn_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (attributes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(attributes) { attr ->
                        StatusBadge(text = attr, type = BadgeType.INFO)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    initialCategory: CategoryDto?,
    isLoading: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onSave: (name: String, description: String, extraAttributes: Map<String, String>?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable(initialCategory?.id) {
        mutableStateOf(initialCategory?.name ?: "")
    }
    var description by rememberSaveable(initialCategory?.id) {
        mutableStateOf(initialCategory?.description ?: "")
    }
    var attributeRows by remember(initialCategory?.id) {
        val initialRows: List<KeyValuePair> = initialCategory
            ?.extractExtraAttributesMap()
            ?.entries
            ?.map { entry -> KeyValuePair(key = entry.key, value = entry.value) }
            ?: emptyList()
        mutableStateOf(initialRows)
    }
    var localError by rememberSaveable(initialCategory?.id) {
        mutableStateOf<String?>(null)
    }

    val errNameRequired = stringResource(R.string.category_name_required)
    val errAttrIncomplete = stringResource(R.string.attr_incomplete_error)
    val displayedError = localError ?: serverError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialCategory == null) {
                    stringResource(R.string.add_category)
                } else {
                    stringResource(R.string.edit_category)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.category_name_label)) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        onClearServerError()
                    },
                    label = { Text(stringResource(R.string.category_desc_label)) },
                    maxLines = 3,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                DynamicKeyValueInput(
                    items = attributeRows,
                    onItemsChange = { updated ->
                        attributeRows = updated
                        localError = null
                        onClearServerError()
                    },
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
        },
        confirmButton = {
            Button(
                onClick = {
                    val nonEmptyRows = attributeRows.filter {
                        it.key.isNotBlank() || it.value.isNotBlank()
                    }
                    val hasIncompleteRow = nonEmptyRows.any {
                        it.key.isBlank() || it.value.isBlank()
                    }

                    when {
                        name.trim().isBlank() -> {
                            localError = errNameRequired
                        }
                        hasIncompleteRow -> {
                            localError = errAttrIncomplete
                        }
                        else -> {
                            localError = null
                            val attrMap = nonEmptyRows
                                .associate { it.key.trim() to it.value.trim() }
                                .takeIf { it.isNotEmpty() }
                            onSave(name, description, attrMap)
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