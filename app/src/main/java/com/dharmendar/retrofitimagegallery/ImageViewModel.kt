package com.dharmendar.retrofitimagegallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ImageViewModel : ViewModel() {

    private val repository = ImageRepository()
    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadImages()
    }

    fun refresh(){
        loadImages()
    }

    private fun loadImages(){
        _uiState.update {
            UiState.Loading
        }

        viewModelScope.launch {
            try {
                val images = repository.getImages()

                _uiState.update {
                    UiState.Success(images)
                }
            }catch (e: Exception){
                _uiState.update {
                    UiState.Error(e.message ?: "Unknown Error Occurred")
                }
            }
        }
    }
}