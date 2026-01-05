package com.company.barcodeserver.service

import com.company.barcodeserver.dto.ScanRequest
import com.company.barcodeserver.dto.ScanResponse
import com.company.barcodeserver.entity.Employee
import com.company.barcodeserver.entity.ScanLog
import com.company.barcodeserver.repository.EmployeeRepository
import com.company.barcodeserver.repository.ScanLogRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ScanService(
    private val employeeRepo: EmployeeRepository,
    private val scanLogRepo: ScanLogRepository
) {

    @Transactional
    fun handleScan(request: ScanRequest): ScanResponse {
        val employee = employeeRepo.findByBarcode(request.barcode)

        if (employee == null || !employee.active) {
            return ScanResponse("", "", false, "Invalid or inactive barcode")
        }

        val scanLog = ScanLog()
        scanLog.barcode = request.barcode
        scanLog.employeeCode = request.barcode // Assuming barcode is the employee code
        scanLog.deviceId = request.deviceId
        scanLog.scannedAt = LocalDateTime.now()

        scanLogRepo.save(scanLog)

        return ScanResponse(
            personCode = employee.barcode,
            name = employee.name,
            accepted = true,
            message = "Scan accepted"
        )
    }
}
