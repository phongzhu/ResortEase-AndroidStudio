package com.example.resortease

data class User(
    val username: String = "",  // Default values
    var isActive: String = "active",
    val userId: String = "",
    val role: String = "",
    var email: String = ""  // Add the email property here
)