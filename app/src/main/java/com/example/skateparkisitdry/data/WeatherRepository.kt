package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.WeatherResponse

interface WeatherRepository {  // repository to give api data to viewmodels
    suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponse
}

class NetworkWeatherRepository(
    private val apiService: WeatherApiService
): WeatherRepository {

    override suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponse =
        apiService.getForecast(latitude = latitude, longitude = longitude)
}