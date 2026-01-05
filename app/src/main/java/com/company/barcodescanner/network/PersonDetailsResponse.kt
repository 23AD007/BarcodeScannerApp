package com.company.barcodescanner.network

data class PersonDetailsResponse(
    val personId: Long,
    val name: String,
    val barcode: String,
    val totalScans: Long,
    val todayScans: Long,
    val monthScans: Long,
    val lastScannedAt: String?
)