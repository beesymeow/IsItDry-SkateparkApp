package com.example.skateparkisitdry

import com.example.skateparkisitdry.data.NetworkSkateparkRepository
import com.example.skateparkisitdry.data.SkateparkApiService
import com.example.skateparkisitdry.data.SkateparkRepository
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType

// Container so same repo used between screens
//Created once when the app starts, holds the Retrofit service and repository
interface AppContainer {
    val skateparkRepository: SkateparkRepository
}

class DefaultAppContainer : AppContainer {

    private val baseUrl = "https://skateparkapp-a7248-default-rtdb.europe-west1.firebasedatabase.app/"

    private val json = Json {
        ignoreUnknownKeys = true // New fields in database skipped if will crash the app
        coerceInputValues = true
    }
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)    // Change api call to a kotlin object
            .addConverterFactory(json.asConverterFactory(MediaType.get("application/json")))
            .build()
    }

    private val apiService: SkateparkApiService by lazy {
        retrofit.create(SkateparkApiService::class.java)
    }

    override val skateparkRepository: SkateparkRepository by lazy { // ViewModel abstracted from firebase
        NetworkSkateparkRepository(apiService = apiService)
    }
}