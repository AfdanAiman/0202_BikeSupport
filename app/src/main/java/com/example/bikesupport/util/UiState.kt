package com.example.bikesupport.util

/**
 * Representasi state standar untuk seluruh ViewModel MVVM menggunakan StateFlow.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}