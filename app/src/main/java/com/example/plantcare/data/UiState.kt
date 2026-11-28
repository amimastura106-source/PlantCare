package com.example.plantcare.data

import com.example.plantcare.model.Plant

sealed class UiState {
    object Loading : UiState()
    data class Success(val plants: List<Plant>, val fromCache: Boolean) : UiState()
    data class Error(val message: String) : UiState()
}
