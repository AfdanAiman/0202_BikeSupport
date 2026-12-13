package com.example.bikesupport.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.local.UserSession
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.UserDto
import com.example.bikesupport.data.repository.AuthRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Memantau sesi lokal (DataStore) secara real-time untuk Profil & Navigasi
    val userSession: StateFlow<UserSession> = authRepository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSession()
        )

    // State khusus pengecekan sesi pada Splash Screen
    private val _sessionState = MutableStateFlow<UiState<UserDto?>>(UiState.Idle)
    val sessionState: StateFlow<UiState<UserDto?>> = _sessionState.asStateFlow()

    // State khusus proses Login
    private val _loginState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val loginState: StateFlow<UiState<UserDto>> = _loginState.asStateFlow()

    // State khusus proses Register
    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    /**
     * Dipanggil saat Splash Screen muncul untuk memeriksa apakah user sudah login
     * dan tokennya masih valid (auto-refresh berjalan otomatis jika access_token expired).
     */
    fun checkSession() {
        viewModelScope.launch {
            _sessionState.value = UiState.Loading
            authRepository.validateSession()
                .onSuccess { user ->
                    _sessionState.value = UiState.Success(user)
                }
                .onFailure { error ->
                    _sessionState.value = UiState.Error(
                        error.message ?: "Gagal memeriksa sesi."
                    )
                }
        }
    }

    /**
     * Dipanggil saat tombol Masuk ditekan pada LoginScreen.
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            authRepository.login(email, password)
                .onSuccess { user ->
                    _loginState.value = UiState.Success(user)
                }
                .onFailure { error ->
                    _loginState.value = UiState.Error(
                        error.message ?: "Login gagal."
                    )
                }
        }
    }

    /**
     * Dipanggil saat tombol Daftar ditekan pada RegisterScreen.
     */
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            authRepository.register(name, email, password)
                .onSuccess { message ->
                    _registerState.value = UiState.Success(message)
                }
                .onFailure { error ->
                    _registerState.value = UiState.Error(
                        error.message ?: "Registrasi gagal."
                    )
                }
        }
    }

    /**
     * Menghapus token di DataStore dan mereset seluruh state autentikasi.
     */
    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = UiState.Idle
            _registerState.value = UiState.Idle
            _sessionState.value = UiState.Success(null)
            onLoggedOut()
        }
    }

    /**
     * Mengembalikan state ke Idle setelah navigasi selesai atau user mulai mengetik ulang.
     */
    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }

    companion object {
        /**
         * Factory untuk membuat AuthViewModel karena konstruktornya membutuhkan AuthRepository.
         */
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val authApiService = RetrofitClient.getAuthApiService(context)
                    val tokenManager = RetrofitClient.getTokenManager(context)
                    val repository = AuthRepository(authApiService, tokenManager)
                    return AuthViewModel(repository) as T
                }
            }
        }
    }
}