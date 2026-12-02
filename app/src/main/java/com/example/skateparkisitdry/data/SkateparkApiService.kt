package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.Skatepark
import retrofit2.http.GET

interface SkateparkApiService {

    // get relative to baseUrl
    @GET("parks.json")
    suspend fun getParks(): Map<String, Skatepark>? // Map since data is key/park object pair
}                                         // Nullable so no crash if call returns null