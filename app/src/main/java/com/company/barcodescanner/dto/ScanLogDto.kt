package com.company.barcodescanner.dto

import java.time.LocalDateTime

data class ScanLogDto(
    val scanId: String,
    val barcodeValue: String,
    val deviceId: String,
    val scannedAt: LocalDateTime,
    val accepted: Boolean,
    val reason: String?
)
