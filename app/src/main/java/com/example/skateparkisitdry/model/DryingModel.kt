package com.example.skateparkisitdry.model

import java.time.LocalDateTime

data class DryingResult ( // what the model calculates
    val status: ParkStatus,
    val nextDry: LocalDateTime?, // null if not dry by max forecast day
    val recievedReport: Boolean = false // true when user submits report, false otherwise
)

object DryingModel {
    private const val DRY_ENOUGH_SKATE = 0.2 // amount of rain in mm that is skateable
    private const val ET0_SCALE = 20.0 // ET0 is value water evaporates from grass, concrete is faster so just an ESTIMATE number

    private fun surfaceCapacity(drainage: Drainage): Double = when (drainage){ // amount on surface
        Drainage.GOOD -> 1.0
        Drainage.MODERATE -> 2.0
        Drainage.POOR -> 4.0  // Much worse for poor as they dont really dry for ages
    }

    private fun dryingFactor(park: Skatepark): Double { // shade and surface slow drying time
        val shade = when (park.shade) {
            Shade.NONE -> 1.0                // lower sum means slower drying in Penman-Monteith eq
            Shade.PARTLY -> 0.7
            Shade.COVERED -> 0.4
        }
        val surface = when (park.surface) {
            Surface.SMOOTH -> 1.0
            Surface.SMOOTHISH -> 0.85
            Surface.ROUGH -> 0.6
            Surface.WOOD -> 0.5
        }
        return shade * surface
    }

    private fun hourLater(    // value of 1 hour of weather on park
        currentWater: Double,
        rain: Double?, // Nullable as can be no rain
        drying: Double?,
        capacity: Double,
        factor: Double
    ): Double {
        val afterRain = minOf(capacity, currentWater + (rain ?: 0.0)) // extra rain runs off instead of stacking up
        return maxOf(0.0, afterRain - (drying ?: 0.0) * ET0_SCALE * factor)
    }

    fun compute(
        park: Skatepark,
        hourly: HourlyWeather,
        now: LocalDateTime,
        wetSince: LocalDateTime? = null): DryingResult   // time report was recieved can be null when no report recieved recently

    {
        // indoor parks dont depend on the weather
        if (park.parkType == ParkType.INDOOR) return DryingResult(ParkStatus.DRY, null)

        val times = hourly.time.map { LocalDateTime.parse(it) } // api sends datetime so parse to make sure format
        val nowIndex = times.indexOfLast { !it.isAfter(now) } // most recent hour is one to use
        if (nowIndex < 0) return DryingResult(ParkStatus.UNKNOWN, null) // if no weather history then unknown status

        val capacity = surfaceCapacity(park.drainage)
        val factor = dryingFactor(park)

        //start from when report was recieved if already raining and if older than can see ignore it
        val reportIndex = wetSince?.let { since -> times.indexOfLast { !it.isAfter(since) }} ?: -1
        val haveReport = reportIndex in 0..nowIndex


        // Get the water amonut history
        var water = if(haveReport) capacity else 0.0
        val startIndex = if(haveReport) reportIndex + 1 else 0  // get filtered time of report
        for (i in startIndex..nowIndex) {
            water = hourLater(
                water,
                hourly.precipitation.getOrNull(i), // null hour counts as no rain
                hourly.dryingMm.getOrNull(i),      // null hour counts as no drying
                capacity,
                factor
            )
        }


        // already dry so no prediction needed
        if (water < DRY_ENOUGH_SKATE) return DryingResult(ParkStatus.DRY, null, recievedReport = haveReport)

        // if still wet, loop through the forecast until its below the threshold
        for (i in nowIndex + 1 until times.size) {
            water = hourLater(
                water,
                hourly.precipitation.getOrNull(i), // null hour counts as no rain
                hourly.dryingMm.getOrNull(i),      // null hour counts as no drying
                capacity,
                factor
            )
            if (water < DRY_ENOUGH_SKATE) return DryingResult(ParkStatus.WET, times[i], recievedReport = haveReport) // first hour it is dry
        }

        return DryingResult(ParkStatus.WET, null, recievedReport = haveReport) // still wet when the forecast runs out
    }

}