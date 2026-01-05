package com.company.barcodeserver.repository

import com.company.barcodeserver.entity.ScanLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface ScanLogRepository : JpaRepository<ScanLog, Long> {

    // Corrected method name to match ScanLog entity properties
    fun findTopByBarcodeOrderByScannedAtDesc(barcode: String): ScanLog?

    // Restored the missing method required by AdminService
    @Query("SELECT COUNT(s) FROM ScanLog s")
    fun countAccepted(): Long

    // Corrected query to use the new property names
    @Query("SELECT COUNT(s) FROM ScanLog s WHERE s.scannedAt >= :start AND s.scannedAt < :end")
    fun countBetween(@Param("start") start: LocalDateTime, @Param("end") end: LocalDateTime): Long

    // Corrected query to use the new property names
    @Query("SELECT s FROM ScanLog s WHERE s.barcode = :barcode AND s.scannedAt BETWEEN :from AND :to")
    fun findScansInRange(@Param("barcode") barcode: String, @Param("from") from: LocalDateTime, @Param("to") to: LocalDateTime): List<ScanLog>

}
