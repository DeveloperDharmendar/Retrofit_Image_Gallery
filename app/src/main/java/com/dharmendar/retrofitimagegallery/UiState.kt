package com.dharmendar.retrofitimagegallery

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val images: List<ImageModel>) : UiState
    data class Error(val errorMessage: String) : UiState
}