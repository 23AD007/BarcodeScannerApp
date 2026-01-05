package com.company.barcodeserver.entity

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.time.YearMonth

@Embeddable
data class EmployeeMonthStatusId(
    @Column(name = "employee_id")
    var employeeId: Long = 0,

    @Column(name = "active_month")
    var activeMonth: YearMonth
) : Serializable {
    constructor() : this(0, YearMonth.now())
}
