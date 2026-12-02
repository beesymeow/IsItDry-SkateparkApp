package com.example.skateparkisitdry.model

import kotlinx.serialization.Serializable

@Serializable            // enums match exactly with database
enum class ParkType { OUTDOOR, INDOOR }
@Serializable
enum class Drainage { GOOD, MODERATE, POOR }
@Serializable
enum class Shade { NONE, PARTLY, COVERED }
@Serializable
enum class Surface { SMOOTH, SMOOTHISH, ROUGH, WOOD }

@Serializable
data class Skatepark(
    val id: String,
    val name: String,
    val address: String,
    val what3words: String? = null, // what3words can be null or missing  (? or =null) as not every park has one
    val parkType: ParkType,
    val latitude: Double,
    val longitude: Double,
    val drainage: Drainage,
    val shade: Shade,
    val surface: Surface,
    val sourceUrl: String

)
