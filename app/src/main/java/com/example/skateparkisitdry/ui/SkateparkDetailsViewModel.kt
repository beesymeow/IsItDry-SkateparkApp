package com.example.skateparkisitdry.ui

import android.util.Log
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
import com.example.skateparkisitdry.data.WeatherRepository
import com.example.skateparkisitdry.model.DryingModel
import com.example.skateparkisitdry.model.Skatepark
import com.example.skateparkisitdry.model.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime


data class ParkDetailUiState( // Holds skatepark data for screen
    val park: Skatepark? = null,
    val status: ParkStatus = ParkStatus.UNKNOWN,
    val weather: WeatherResponse? = null, //can be null or missing
    val rainNow: Boolean = false,
    val lastRainHoursAgo: Int? = null,
    val nextDry: LocalDateTime? = null // when park next dry or null if already dry
)

class SkateparkDetailsViewModel(
    private val parkRepository: SkateparkRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParkDetailUiState())
    val uiState: StateFlow<ParkDetailUiState> = _uiState.asStateFlow()

    init {// When repository's selected park changes find that one and put in screen state
        viewModelScope.launch {
            parkRepository.selectedParkId.collect { parkId ->
                val park = parkId?.let(parkRepository::park)
                _uiState.update { it.copy(park = park)}
                if(park != null) loadWeather(park) // if park isnt null load its weather data
            }
        }
    }

    fun reportWet() { // Update the ui when user says park is wet
        val park = _uiState.value.park
        val weather = _uiState.value.weather

        if (park == null || weather == null) { // weather not loaded so just show wet
            _uiState.update { it.copy(status = ParkStatus.WET) }
            return
        }

        // user says wet now, so start from a soaked surface and calculate from forecast
        val drying = DryingModel.compute(park, weather.hourly, LocalDateTime.now(), wetNow = true)

        _uiState.update {
            it.copy(status = ParkStatus.WET, nextDry = drying.nextDry)
        }
    }

    private fun loadWeather(park: Skatepark){
        viewModelScope.launch{ // canceled if user exits screen
            try{
                val weather = weatherRepository.getForecast(park.latitude, park.longitude)

                val now = LocalDateTime.now()
                val hours = weather.hourly.time.map { LocalDateTime.parse(it)}
                val nowIndex = hours.indexOfLast { !it.isAfter(now) }

                val rainNow = nowIndex >= 0 &&
                        (weather.hourly.precipitation.getOrNull(nowIndex) ?: 0.0) > 0.0

                val lastRainIndex = (nowIndex downTo 0).firstOrNull {
                    (weather.hourly.precipitation.getOrNull(it) ?: 0.0) > 0.0
                }

                val drying = DryingModel.compute(park, weather.hourly, now) // Check drying formula for specific skatepark at this time

                _uiState.update {
                    it.copy(
                        weather = weather,
                        rainNow = rainNow,
                        lastRainHoursAgo = lastRainIndex?.let { index -> nowIndex - index },
                        status = drying.status,
                        nextDry = drying.nextDry
                    )
                }

            } catch(t: Throwable){                              // Log instead of crashing
                Log.e("SkateparkDetailsVM", "FAILED to load weather", t)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { // Get repo from application and pass to viewmodel
            initializer {
                val application = (this[APPLICATION_KEY] as SkateparkApplication) // Get running instance of SkateparkApplication
                val parkRepository = application.container.skateparkRepository
                val weatherRepository = application.container.weatherRepository
                SkateparkDetailsViewModel(
                    parkRepository = parkRepository,
                    weatherRepository = weatherRepository
                )
            }
        }
    }
}