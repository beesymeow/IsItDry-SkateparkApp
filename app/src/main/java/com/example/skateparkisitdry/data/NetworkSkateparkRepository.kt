package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.Skatepark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkSkateparkRepository(    // Communicates with firebase
    private val apiService: SkateparkApiService
) : SkateparkRepository {

    private val _parks = MutableStateFlow<List<Skatepark>>(emptyList()) // Only this class can set _parks
    override val parks: StateFlow<List<Skatepark>> = _parks.asStateFlow()  // can be seen by viewmodels

    private val _selectedParkId = MutableStateFlow<String?>(null)
    override val selectedParkId: StateFlow<String?> = _selectedParkId.asStateFlow()

    override suspend fun loadParks() {
        // Firebase sends an obj by id so sort them
        _parks.value = apiService.getParks()?.values?.sortedBy { it.name } ?: emptyList() // sends empty list if null instead of crash
    }

    override fun selectPark(parkId: String) {
        require(parks.value.any { it.id == parkId }) { "unknown park id: $parkId" }
        _selectedParkId.value = parkId
    }

    override fun park(parkId: String): Skatepark? =
        parks.value.firstOrNull { it.id == parkId }
}