package com.example.resortease

data class Applicant(
    val resortName: String,
    val barangay: String,
    val addressDetails: String,
    val ownerUid: String,
    val documentId: String // Add this property to hold the document ID
)
