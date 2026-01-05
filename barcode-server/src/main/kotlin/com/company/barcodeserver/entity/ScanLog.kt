package com.company.barcodeserver.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "scan_logs")
class ScanLog(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "barcode", nullable = false)
    var barcode: String? = null,

    @Column(name = "employee_code", nullable = false)
    var employeeCode: String? = null,

    @Column(name = "device_id")
    var deviceId: String? = null,

    @Column(name = "scanned_at")
    var scannedAt: LocalDateTime? = null
) {
    // REQUIRED by JPA
    constructor() : this(
        id = null,
        barcode = null,
        employeeCode = null,
        deviceId = null,
        scannedAt = null
    )
}
