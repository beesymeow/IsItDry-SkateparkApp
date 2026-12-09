package com.example.skateparkisitdry.model

import kotlinx.serialization.Serializable

@Serializable
data class ParkWetReport (
    val wet: Boolean, // true = park wet, false = dry
    val timeReported: String  //DateTime stored in the weather api format
    )