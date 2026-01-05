package com.company.barcodescanner.offline

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface OfflineScanDao {

    @Insert
    suspend fun insert(scan: OfflineScanEntity)

    @Query("SELECT * FROM offline_scans")
    suspend fun getAll(): List<OfflineScanEntity>

    @Query("DELETE FROM offline_scans WHERE id = :id")
    suspend fun deleteById(id: Long)
}
