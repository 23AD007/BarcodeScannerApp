package com.company.barcodeserver.entity

import jakarta.persistence.*
import java.time.YearMonth

@Entity
@Table(name = "employees")
class Employee(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false, unique = true)
    var name: String,

    @Column(nullable = false, unique = true)
    var barcode: String,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(name = "last_seen_month")
    var lastSeenMonth: YearMonth? = null
) {
    constructor() : this(0, "", "", false, null)
}
