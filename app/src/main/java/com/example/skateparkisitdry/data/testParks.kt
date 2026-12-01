package com.example.skateparkisitdry.data

import com.example.skateparkisitdry.model.Drainage
import com.example.skateparkisitdry.model.ParkType
import com.example.skateparkisitdry.model.Shade
import com.example.skateparkisitdry.model.Skatepark
import com.example.skateparkisitdry.model.Surface

val testParks = listOf(
    Skatepark(
        id = "bod",
        name = "Bridge Of Don Skatepark",
        address = "Cardens Knowe, Bridge Of Don, Aberdeen, Scotland, AB22 8PE",
        what3words = "added.cape.varieties",
        parkType = ParkType.OUTDOOR,
        latitude = 57.184879,
        longitude = -2.103882,
        drainage = Drainage.MODERATE,
        shade = Shade.NONE,
        surface = Surface.SMOOTHISH,
        sourceUrl = "https://skateparks.skateboardscotland.com/bridge-of-don-skatepark/"
    ),

    Skatepark(
        id = "parkTwo",
        name = "Westburn",
        address = "Westburn Park, Aberdeen, Scotland, AB22 8PE",
        what3words = null,
        parkType = ParkType.OUTDOOR,
        latitude = 57.19004,
        longitude = -2.13423,
        drainage = Drainage.GOOD,
        shade = Shade.NONE,
        surface = Surface.SMOOTH,
        sourceUrl = "https://skateparks.skateboardscotland.com/westburn-skatepark/"
    )

)