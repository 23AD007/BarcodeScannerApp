package com.company.barcodeserver.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
data class EmployeeMonthStatus(
    @EmbeddedId
    val id: EmployeeMonthStatusId
) {
    constructor() : this(EmployeeMonthStatusId())
}
