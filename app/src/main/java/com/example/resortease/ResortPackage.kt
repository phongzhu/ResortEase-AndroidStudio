package com.example.resortease

data class ResortPackage(
    val resortName: String,
    val ownerUid: String,
    val packageName: String,
    val description: String,
    val houseType: String,
    val maxOccupancy: Int,
    val pricePerNight: Double,
    val amenitiesIncluded: List<String>,
    val recreationalFacilities: List<String>,
    val bedTypes: List<String>,
    val startTime: String?,
    val endTime: String?
)
