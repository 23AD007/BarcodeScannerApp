package com.company.barcodescanner.offline

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "staffpay_attendance_queue")
data class QueuedAttendance(
    @PrimaryKey val requestId: String,
    val actorId: String,
    val barcode: String,
    val capturedAtMillis: Long,
    val payload: String,
    val status: String = "pending"
)
