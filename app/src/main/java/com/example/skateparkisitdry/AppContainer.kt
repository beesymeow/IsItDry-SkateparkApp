package com.example.skateparkisitdry

import com.example.skateparkisitdry.data.NetworkSkateparkRepository
import com.example.skateparkisitdry.data.NetworkWeatherRepository
import com.example.skateparkisitdry.data.NetworkWetReportRepository
import com.example.skateparkisitdry.data.SkateparkApiService
import com.example.skateparkisitdry.data.SkateparkRepository
import com.example.skateparkisitdry.data.WeatherApiService
import com.example.skateparkisitdry.data.WeatherRepository
import com.example.skateparkisitdry.data.WetReportApiService
import com.example.skateparkisitdry.data.WetReportRepository
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType

// Container so same repo used between screens
//Created once when the app starts, holds the Retrofit service and repository
interface AppContainer {
    val skateparkRepository: SkateparkRepository
    val weatherRepository: WeatherRepository
    val wetReportRepository: WetReportRepository
}

class DefaultAppContainer : AppContainer {

    private val baseUrl = "https://skateparkapp-a7248-default-rtdb.europe-west1.firebasedatabase.app/"
    private val weatherBaseUrl = "https://api.open-meteo.com/"

    private val json = Json {
        ignoreUnknownKeys = true // New fields in database skipped if will crash app
        coerceInputValues = true
    }
    private val parkRetrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)    // Change api call to a kotlin object
            .addConverterFactory(json.asConverterFactory(MediaType.get("application/json")))
            .build()
    }

    private val apiService: SkateparkApiService by lazy {
        parkRetrofit.create(SkateparkApiService::class.java)
    }

    override val skateparkRepository: SkateparkRepository by lazy { // ViewModel abstracted from firebase
        NetworkSkateparkRepository(apiService = apiService)
    }

    private val weatherRetrofit by lazy {  // Same but for weather
        Retrofit.Builder()
            .baseUrl(weatherBaseUrl)
            .addConverterFactory(json.asConverterFactory(MediaType.get("application/json")))
            .build()
    }

    private val weatherApiService: WeatherApiService by lazy {
        weatherRetrofit.create(WeatherApiService::class.java)
    }

    override val weatherRepository: WeatherRepository by lazy { // ViewModel abstracted from open meteo
        NetworkWeatherRepository(apiService = weatherApiService)
    }


    private val wetReportApiService: WetReportApiService by lazy {
        parkRetrofit.create(WetReportApiService::class.java)
    }

    override val wetReportRepository: WetReportRepository by lazy {  // ViewModel abstracted from firebase
        NetworkWetReportRepository(apiService = wetReportApiService)
    }

}