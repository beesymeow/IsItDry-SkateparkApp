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
import com.example.skateparkisitdry.data.WetReportRepository
import com.example.skateparkisitdry.model.DryingModel
import com.example.skateparkisitdry.model.ParkWetReport
import com.example.skateparkisitdry.model.Skatepark
import com.example.skateparkisitdry.model.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit


data class ParkDetailUiState( // Holds skatepark data for screen
    val park: Skatepark? = null,
    val status: ParkStatus = ParkStatus.UNKNOWN,
    val weather: WeatherResponse? = null, //can be null or missing
    val rainNow: Boolean = false,
    val lastRainHoursAgo: Int? = null,
    val nextDry: LocalDateTime? = null, // when park next dry or null if already dry
    val reportedTimeHoursAgo: Long? = null, // how long ago reported wet, null if no report in use
    val weatherError: Boolean = false, // true when anything weather fails false when passes
    val reportError: Boolean = false
)

class SkateparkDetailsViewModel(
    private val parkRepository: SkateparkRepository,
    private val weatherRepository: WeatherRepository,
    private val wetReportRepository: WetReportRepository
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
        val park = _uiState.value.park ?: return
        val weather = _uiState.value.weather ?: return


        viewModelScope.launch {

            _uiState.update { it.copy(reportError = false) } // ensure false before trying

            try {                        // truncated changes to the nearest hour
                val now = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS)  // Hourly date like weather is
                wetReportRepository.saveWetReport(
                    parkId = park.id,              // Save that wet park was reported with time
                    wetReport = ParkWetReport(wet = true, timeReported = now.toString())
                )

                // user says wet now, so start from a soaked surface and calculate from forecast
                val drying = DryingModel.compute(park, weather.hourly, now, wetSince = now)

                _uiState.update {
                    it.copy(status = drying.status, nextDry = drying.nextDry, reportedTimeHoursAgo =
                        if(drying.status == ParkStatus.WET) 0L else null)
                }

            } catch (t: Throwable){

                Log.e("SkateparkDetailsVM", "FAILED to save report", t) // L
                _uiState.update { it.copy(reportError = true) } // error shown on screen

            }





        }
    }

    private fun loadWeather(park: Skatepark){
        viewModelScope.launch{ // canceled if user exits screen
            _uiState.update { it.copy(weatherError = false)} // ensure error is false before trying
            try{
                val weather = weatherRepository.getForecast(park.latitude, park.longitude)

                val now = LocalDateTime.now()
                val hours = weather.hourly.time.map { LocalDateTime.parse(it)}
                val nowIndex = hours.indexOfLast { !it.isAfter(now) }

                val report = try{  // If report fails to be retrieved just throw error instead of crashing
                    wetReportRepository.getWetReport(park.id)
                } catch (t: Throwable){
                    Log.e("SkateparkDetailsVM", "FAILED to load report", t)
                    null
                }

                // Report only if is wet,  parse the time so model can use
                val reportTime = report?.takeIf { it.wet }?.timeReported?.let { runCatching {LocalDateTime.parse(it)}.getOrNull() } // wrong value doesnt destroy screen


                val rainNow = nowIndex >= 0 &&
                        (weather.hourly.precipitation.getOrNull(nowIndex) ?: 0.0) > 0.0

                val lastRainIndex = (nowIndex downTo 0).firstOrNull {
                    (weather.hourly.precipitation.getOrNull(it) ?: 0.0) > 0.0
                }

                val drying = DryingModel.compute(park, weather.hourly, now, wetSince = reportTime) // Check drying formula for specific skatepark at this time

                _uiState.update {
                    it.copy(
                        weather = weather,
                        rainNow = rainNow,
                        lastRainHoursAgo = lastRainIndex?.let { index -> nowIndex - index },
                        status = drying.status,
                        nextDry = drying.nextDry,
                        reportedTimeHoursAgo = if(drying.status == ParkStatus.WET && drying.recievedReport && reportTime != null){
                            ChronoUnit.HOURS.between(reportTime, now)
                        } else null
                    )
                }

            } catch(t: Throwable){                              // log error instead of crash
                Log.e("SkateparkDetailsVM", "FAILED to load weather", t)
                _uiState.update { it.copy(weatherError = true, status = ParkStatus.UNKNOWN, nextDry = null) } // Show weather failed to load
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { // Get repo from application and pass to viewmodel
            initializer {
                val application = (this[APPLICATION_KEY] as SkateparkApplication) // Get running instance of SkateparkApplication
                val parkRepository = application.container.skateparkRepository
                val weatherRepository = application.container.weatherRepository
                val wetReportRepository = application.container.wetReportRepository

                SkateparkDetailsViewModel(
                    parkRepository = parkRepository,
                    weatherRepository = weatherRepository,
                    wetReportRepository = wetReportRepository
                )
            }
        }
    }
}