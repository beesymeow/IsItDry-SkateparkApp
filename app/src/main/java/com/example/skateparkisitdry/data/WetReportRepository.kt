package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.ParkWetReport
import kotlinx.serialization.SerializationException

interface WetReportRepository {   // repo for viewmodels

    suspend fun getWetReport(parkId: String): ParkWetReport?
    suspend fun saveWetReport(parkId: String, wetReport: ParkWetReport)

}


class NetworkWetReportRepository(
    private val apiService: WetReportApiService
) : WetReportRepository {

    override suspend fun getWetReport(parkId: String): ParkWetReport? =
        try{
            apiService.getWetReport(parkId) // Throw instead of crash for failed get report
        } catch (t: SerializationException) {
            null // no report saved
        }

    override suspend fun saveWetReport(parkId: String, wetReport: ParkWetReport){
        apiService.putWetReport(parkId, wetReport)
    }
}