package com.example.skateparkisitdry

import com.example.skateparkisitdry.data.InMemorySkateparkRepository
import com.example.skateparkisitdry.data.SkateparkRepository

// Container so same repo used between screens
interface AppContainer {
    val skateparkRepository: SkateparkRepository
}

class DefaultAppContainer : AppContainer{
    override val skateparkRepository: SkateparkRepository by lazy {
        InMemorySkateparkRepository()
    }
}