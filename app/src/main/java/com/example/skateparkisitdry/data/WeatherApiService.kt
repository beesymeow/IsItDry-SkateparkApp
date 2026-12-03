package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast") // no key required for open meteo
    suspend fun getForecast(
        @Query("latitude") latitude: Double,  // From the skatepark obj
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = "precipitation,et0_fao_evapotranspiration",
        @Query("past_days") pastDays: Int = 2, // see when has been raining
        @Query("forecast_days") forecastDays: Int = 2, // to see when rain stops
        @Query("timezone") timezone: String = "Europe/London", // Scotland parks only so uk time
    ): WeatherResponse
}
