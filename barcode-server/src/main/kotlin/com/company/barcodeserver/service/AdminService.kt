package com.company.barcodeserver.service

import com.company.barcodeserver.dto.AdminSummaryResponse
import com.company.barcodeserver.repository.EmployeeRepository
import com.company.barcodeserver.repository.ScanLogRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class AdminService(
    private val scanRepo: ScanLogRepository,
    private val employeeRepo: EmployeeRepository
) {

    fun summary(): AdminSummaryResponse {

        val now = LocalDate.now()

        val todayStart = now.atStartOfDay()
        val todayEnd = now.plusDays(1).atStartOfDay()

        val monthStart = now.withDayOfMonth(1).atStartOfDay()
        val monthEnd = now.plusMonths(1).withDayOfMonth(1).atStartOfDay()

        return AdminSummaryResponse(
            totalScans = scanRepo.countAccepted(),
            todayScans = scanRepo.countBetween(todayStart, todayEnd),
            monthScans = scanRepo.countBetween(monthStart, monthEnd),
            totalPeople = employeeRepo.count()
        )
    }
}