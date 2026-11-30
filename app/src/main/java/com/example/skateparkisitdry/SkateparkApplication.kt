package com.example.skateparkisitdry

import android.app.Application

// lives duration of app open
class SkateparkApplication : Application(){

    lateinit var container: AppContainer

    override fun onCreate(){
        super.onCreate()
        container = DefaultAppContainer()
    }
}