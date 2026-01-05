package com.company.barcodeserver.model

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(
    name = "scan_counters",
    uniqueConstraints = [UniqueConstraint(columnNames = ["emp_id", "scan_date"])]
)
class ScanCounter(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val counterId: Long = 0,

    @ManyToOne
    @JoinColumn(name = "emp_id")
    val person: Person,

    val scanDate: LocalDate,
    var scanCount: Int = 0
)