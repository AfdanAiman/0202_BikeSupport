package com.example.bikesupport.ui.admin.user

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.UserAccountDto
import com.example.bikesupport.data.remote.dto.UserStatus
import com.example.bikesupport.data.repository.UserRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminUserViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _usersState = MutableStateFlow<UiState<List<UserAccountDto>>>(UiState.Idle)
    val usersState: StateFlow<UiState<List<UserAccountDto>>> = _usersState.asStateFlow()

    // ID akun Admin yang sedang aktif untuk proteksi nonaktif/hapus diri sendiri
    private val _currentUserId = MutableStateFlow<Int?>(null)
    val currentUserId: StateFlow<Int?> = _currentUserId.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // null = Semua peran
    private val _roleFilter = MutableStateFlow<String?>(null)
    val roleFilter: StateFlow<String?> = _roleFilter.asStateFlow()

    // null = Semua status
    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCurrentUser()
        loadUsers()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            userRepository.getMyProfile()
                .onSuccess { profile ->
                    _currentUserId.value = profile.id
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400L)
            loadUsers(query = query, role = _roleFilter.value, status = _statusFilter.value)
        }
    }

    fun onRoleFilterChange(role: String?) {
        _roleFilter.value = role
        loadUsers(query = _searchQuery.value, role = role, status = _statusFilter.value)
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadUsers(query = _searchQuery.value, role = _roleFilter.value, status = status)
    }

    fun loadUsers(
        query: String = _searchQuery.value,
        role: String? = _roleFilter.value,
        status: String? = _statusFilter.value
    ) {
        viewModelScope.launch {
            _usersState.value = UiState.Loading
            userRepository.getUsers(search = query, role = role, status = status)
                .onSuccess { list ->
                    _usersState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _usersState.value = UiState.Error(
                        error.message ?: "Gagal memuat daftar pengguna."
                    )
                }
        }
    }

    fun createUser(
        name: String,
        email: String,
        password: String,
        role: String,
        status: String
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            userRepository.createUser(
                name = name,
                email = email,
                password = password,
                role = role,
                status = status
            ).onSuccess { created ->
                _actionState.value = UiState.Success("Akun ${created.role} (${created.name}) berhasil ditambahkan.")
                loadUsers()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal menambahkan akun pengguna."
                )
            }
        }
    }

    fun updateUser(
        id: Int,
        name: String,
        email: String,
        role: String,
        status: String,
        password: String
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            userRepository.updateUser(
                id = id,
                name = name,
                email = email,
                role = role,
                status = status,
                password = password
            ).onSuccess {
                _actionState.value = UiState.Success("Data akun berhasil diperbarui.")
                loadUsers()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal memperbarui data akun."
                )
            }
        }
    }

    fun toggleUserStatus(user: UserAccountDto) {
        val nextStatus = if (user.isActive) UserStatus.INACTIVE else UserStatus.ACTIVE
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            userRepository.updateUserStatus(id = user.id, status = nextStatus)
                .onSuccess {
                    _actionState.value = UiState.Success(
                        "Status akun ${user.name} diubah menjadi $nextStatus."
                    )
                    loadUsers()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal mengubah status akun."
                    )
                }
        }
    }

    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            userRepository.deleteUser(userId)
                .onSuccess { message ->
                    _actionState.value = UiState.Success(message)
                    loadUsers()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal menghapus akun pengguna."
                    )
                }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = UserRepository(
                        RetrofitClient.getUserApiService(context)
                    )
                    return AdminUserViewModel(repository) as T
                }
            }
        }
    }
}