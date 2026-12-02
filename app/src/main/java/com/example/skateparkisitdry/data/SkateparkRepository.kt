package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.Skatepark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


interface SkateparkRepository { // interface for ViewModels to access park data
    val parks: StateFlow<List<Skatepark>> // Available parks

    val selectedParkId: StateFlow<String?> // Current park or null for when no park chosen

    suspend fun loadParks() // fetch parks from where they are stored
    fun selectPark(parkId: String) // Record which park selected

    fun park(parkId: String): Skatepark? // Find park by id or null if id is not knoown
}


class InMemorySkateparkRepository( // Inherit the interface above
    private val source: List<Skatepark> = testParks
) : SkateparkRepository {

    private val _parks = MutableStateFlow(source)
    override val parks: StateFlow<List<Skatepark>> = _parks.asStateFlow()

    private val _selectedParkId = MutableStateFlow<String?>(null) // default null as no park selected when first open
    override val selectedParkId: StateFlow<String?> = _selectedParkId.asStateFlow() // Stateflow as can change while app runs

    override suspend fun loadParks() { }
    override fun selectPark(parkId: String) {
        require(parks.value.any { it.id == parkId}) { "unknown park id: $parkId"} // Accept only an existing id, if none then display it
        _selectedParkId.value = parkId // save selected park
    }

    override fun park(parkId: String): Skatepark? = // Linear search O(n) for park with that id
        parks.value.firstOrNull { it.id == parkId}       // return null if cant find (know above when there has been an unknown id)
}