package com.company.barcodescanner.offline

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_scans")
data class OfflineScanEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val barcode: String,
    val deviceId: String,
    val scanId: String,
    val timestamp: Long
)
