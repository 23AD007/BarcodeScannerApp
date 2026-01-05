package com.company.barcodeserver.repository

import com.company.barcodeserver.entity.Employee
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.YearMonth

interface EmployeeRepository : JpaRepository<Employee, Long> {

    fun findByName(name: String): Employee?

    fun findByBarcode(barcode: String): Employee?

    @Modifying
    @Query("""
        update Employee e
        set e.active = false
        where e.lastSeenMonth <> :month
    """)
    fun deactivateEmployeesNotInMonth(
        @Param("month") month: YearMonth
    ): Int
}