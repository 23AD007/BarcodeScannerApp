package com.company.barcodescanner.offline

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AttendanceQueue {
    @Insert
    suspend fun enqueue(record: QueuedAttendance)

    @Query("SELECT * FROM staffpay_attendance_queue WHERE actorId=:actorId AND status='pending' ORDER BY capturedAtMillis")
    suspend fun pending(actorId: String): List<QueuedAttendance>

    @Query("SELECT COUNT(*) FROM staffpay_attendance_queue WHERE actorId=:actorId AND status='conflict'")
    suspend fun conflicts(actorId: String): Int

    @Query("UPDATE staffpay_attendance_queue SET status=:status WHERE requestId=:requestId")
    suspend fun setStatus(requestId: String, status: String)

    @Query("DELETE FROM staffpay_attendance_queue WHERE requestId=:requestId")
    suspend fun complete(requestId: String)
}
