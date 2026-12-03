package com.example.skateparkisitdry.model

import java.time.LocalDateTime

data class DryingResult ( // what the model calculates
    val status: ParkStatus,
    val nextDry: LocalDateTime? // null if not dry by max forecast day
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

    fun compute(park: Skatepark, hourly: HourlyWeather, now: LocalDateTime, wetNow: Boolean = false): DryingResult {
        // indoor parks dont depend on the weather
        if (park.parkType == ParkType.INDOOR) return DryingResult(ParkStatus.DRY, null)

        val times = hourly.time.map { LocalDateTime.parse(it) } // api sends datetime so parse to make sure format
        val nowIndex = times.indexOfLast { !it.isAfter(now) } // most recent hour is one to use
        if (nowIndex < 0) return DryingResult(ParkStatus.UNKNOWN, null) // if no weather history then unknown status

        val capacity = surfaceCapacity(park.drainage)
        val factor = dryingFactor(park)

        // Get the water amonut history
        var water = if(wetNow) capacity else 0.0
        if(!wetNow) {
            for (i in 0..nowIndex) {
                water = hourLater(
                    water,
                    hourly.precipitation.getOrNull(i), // null hour counts as no rain
                    hourly.dryingMm.getOrNull(i),      // null hour counts as no drying
                    capacity,
                    factor
                )
            }
        }

        // already dry so no prediction needed
        if (water < DRY_ENOUGH_SKATE) return DryingResult(ParkStatus.DRY, null)

        // if still wet, loop through the forecast until its below the threshold
        for (i in nowIndex + 1 until times.size) {
            water = hourLater(
                water,
                hourly.precipitation.getOrNull(i), // null hour counts as no rain
                hourly.dryingMm.getOrNull(i),      // null hour counts as no drying
                capacity,
                factor
            )
            if (water < DRY_ENOUGH_SKATE) return DryingResult(ParkStatus.WET, times[i]) // first hour it is dry
        }

        return DryingResult(ParkStatus.WET, null) // still wet when the forecast runs out
    }

}