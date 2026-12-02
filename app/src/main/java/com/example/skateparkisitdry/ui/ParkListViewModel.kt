package com.example.skateparkisitdry.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.skateparkisitdry.SkateparkApplication
import com.example.skateparkisitdry.data.SkateparkRepository
import com.example.skateparkisitdry.model.Skatepark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ParkListUiState(      // ui state for lst of parks
    val parks: List<Skatepark> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ParkListViewModel(
    private val repository: SkateparkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParkListUiState()) //Only viewmodel can write to
    val uiState: StateFlow<ParkListUiState> = _uiState.asStateFlow() // Route can only read uistate

    init {
        // The repository loads in the background, this catches the result when it arrives
        viewModelScope.launch {
            repository.parks.collect { parks ->
                _uiState.update { it.copy(parks = parks, isLoading = false) }
            }
        }
        loadParks()
    }

    fun loadParks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.loadParks()
            } catch (t: Throwable) {  // Log instead of crashing
                Log.e("ParkListVM", "Failed to load parks", t) // Shows in Logcat
                _uiState.update { it.copy(isLoading = false, errorMessage = "failed") }
            }
        }
    }

    fun selectPark(parkId: String) {
        repository.selectPark(parkId)
    }

    companion object {// application_key gives container from factory
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as SkateparkApplication)
                val repository = application.container.skateparkRepository
                ParkListViewModel(repository = repository)
            }
        }
    }
}