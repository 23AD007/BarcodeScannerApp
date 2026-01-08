package com.company.barcodeserver.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "attendance")
class Attendance(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @Column(name = "device_id", nullable = false, length = 100)
    var deviceId: String? = null,

    @Column(name = "timestamp", nullable = false)
    var timestamp: LocalDateTime? = null,

    @Column(name = "status", length = 20)
    var status: String? = null,

    @Column(name = "created_at", insertable = false, updatable = false)
    var createdAt: LocalDateTime? = null

) {
    /**
     * A no-argument constructor is required by JPA/Hibernate.
     */
    constructor() : this(0, null, null, null, null)
}
