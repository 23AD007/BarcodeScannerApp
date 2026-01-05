package com.company.barcodeserver.dto

data class ScanResponse(
    val personCode: String,
    val name: String,
    val accepted: Boolean,
    val message: String
)