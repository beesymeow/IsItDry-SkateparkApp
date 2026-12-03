package com.example.skateparkisitdry.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse ( // structure matching api's json
    val hourly: HourlyWeather
)

@Serializable
data class HourlyWeather(
    val time: List<String>,  // time local to park
    val precipitation: List<Double?>, // precipitaion in mm that hour
    @SerialName("et0_fao_evapotranspiration") // what api sends
    val dryingMm: List<Double?> // mm of drying that hour
)