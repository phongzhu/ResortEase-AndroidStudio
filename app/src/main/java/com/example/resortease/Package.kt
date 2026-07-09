package com.example.resortease

data class Package(
    val packageName: String,
    val pricePerNight: Double?,
    val description: String,
    val maxOccupancy: Int?,
    val documentId: String,
    var status: String,
    val startTime: String?,
    val endTime: String?
)
