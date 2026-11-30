package com.example.navigationlab.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.navigationlab.data.location.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(
        LocationUiState.Idle
    )
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun refreshLocation(accessType: String) {
        viewModelScope.launch {
            _uiState.value = LocationUiState.Loading

            val result = repository.getCurrentLocation()

            _uiState.value = result.fold(
                onSuccess = { location ->
                    LocationUiState.Success(
                        location = location,
                        accessType = accessType
                    )
                },
                onFailure = { error ->
                    LocationUiState.Error(
                        message = error.message
                            ?: "Gagal mendapatkan lokasi.",
                        permissionDenied = error is SecurityException
                    )
                }
            )
        }
    }

    companion object {
        fun factory(
            repository: LocationRepository
        ): androidx.lifecycle.ViewModelProvider.Factory =
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
                        return LocationViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}