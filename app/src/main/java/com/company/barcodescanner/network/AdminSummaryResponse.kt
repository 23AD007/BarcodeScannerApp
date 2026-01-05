package com.company.barcodescanner.network

data class AdminSummaryResponse(
    val totalScans: Long,
    val todayScans: Long,
    val monthScans: Long,
    val totalPeople: Long
)