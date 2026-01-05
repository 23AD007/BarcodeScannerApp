package com.company.barcodeserver.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.time.LocalDateTime

@Entity
class Attendance(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    var employeeCode: String? = null,

    var deviceId: String? = null,

    var timestamp: LocalDateTime? = null
) {
    constructor() : this(0, null, null, null)
}
