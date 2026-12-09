package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.ParkWetReport
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface WetReportApiService {

    @GET("reports/{parkId}.json") // put park id in url
    suspend fun getWetReport(@Path("parkId") parkId: String): ParkWetReport? // Can be null if no reports

    @PUT("reports/{parkId}.json") // Replace the parks wetReport with newest from firebase
    suspend fun putWetReport(      // PUT just replaces oldest thing with newest
        @Path("parkId") parkId: String, // put park id in url
        @Body wetReport: ParkWetReport // makes object into json request
    ): ParkWetReport

}