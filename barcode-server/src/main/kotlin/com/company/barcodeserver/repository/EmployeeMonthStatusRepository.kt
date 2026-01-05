package com.company.barcodeserver.repository

import com.company.barcodeserver.entity.EmployeeMonthStatus
import com.company.barcodeserver.entity.EmployeeMonthStatusId
import org.springframework.data.jpa.repository.JpaRepository
import java.time.YearMonth

interface EmployeeMonthStatusRepository : JpaRepository<EmployeeMonthStatus, EmployeeMonthStatusId> {
    fun findByIdEmployeeIdAndIdActiveMonth(employeeId: Long, activeMonth: YearMonth): EmployeeMonthStatus?
}
