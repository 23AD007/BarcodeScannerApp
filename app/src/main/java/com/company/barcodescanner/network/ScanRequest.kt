package com.company.barcodescanner.network

// This DTO must exactly match the JSON expected by the backend server.
data class ScanRequest(
    val barcode: String,
    val deviceId: String?
)
