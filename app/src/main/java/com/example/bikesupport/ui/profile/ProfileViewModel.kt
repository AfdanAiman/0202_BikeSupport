package com.example.bikesupport.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.UserAccountDto
import com.example.bikesupport.data.repository.UserRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow<UiState<UserAccountDto>>(UiState.Idle)
    val profileState: StateFlow<UiState<UserAccountDto>> = _profileState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            userRepository.getMyProfile()
                .onSuccess { profile ->
                    _profileState.value = UiState.Success(profile)
                }
                .onFailure { error ->
                    _profileState.value = UiState.Error(
                        error.message ?: "Gagal memuat profil dari server."
                    )
                }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = UserRepository(
                        RetrofitClient.getUserApiService(context)
                    )
                    return ProfileViewModel(repository) as T
                }
            }
        }
    }
}