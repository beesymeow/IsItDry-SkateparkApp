package com.example.skateparkisitdry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.skateparkisitdry.model.ParkStatus
import com.example.skateparkisitdry.SkateparkApplication
import com.example.skateparkisitdry.data.SkateparkRepository
import com.example.skateparkisitdry.model.Skatepark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ParkDetailUiState( // Holds skatepark data for screen
    val park: Skatepark? = null,
    val status: ParkStatus = ParkStatus.UNKNOWN
)

class SkateparkDetailsViewModel(
    private val repository: SkateparkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParkDetailUiState())
    val uiState: StateFlow<ParkDetailUiState> = _uiState.asStateFlow()

    init {// When repository's selected park changes find that one and put in screen state
        viewModelScope.launch {
            repository.selectedParkId.collect { parkId ->
                _uiState.update { it.copy(park = parkId?.let(repository::park))}
            }
        }
    }

    fun reportWet() { // Update the ui when user says park is wet
        _uiState.update { it.copy(status = ParkStatus.WET) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { // Get repo from application and pass to viewmodel
            initializer {
                val application = (this[APPLICATION_KEY] as SkateparkApplication) // Get running instance of SkateparkApplication
                val repository = application.container.skateparkRepository
                SkateparkDetailsViewModel(repository = repository)
            }
        }
    }
}