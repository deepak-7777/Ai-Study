package com.aistudyos.app.core.common.models

/**
 * UI state wrapper for ViewModels → Fragments communication.
 */
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val retryable: Boolean = true) : UiState<Nothing>()
}

fun <T> UiState<T>.onSuccess(block: (T) -> Unit): UiState<T> {
    if (this is UiState.Success) block(data)
    return this
}

fun <T> UiState<T>.onError(block: (String) -> Unit): UiState<T> {
    if (this is UiState.Error) block(message)
    return this
}
