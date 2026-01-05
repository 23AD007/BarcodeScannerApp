package com.company.barcodeserver.dto

// This DTO must exactly match the JSON sent by the Android client.
data class ScanRequest(
    val barcode: String,
    val deviceId: String?
)
