package com.company.barcodeserver.controller

import com.company.barcodeserver.dto.AdminSummaryResponse
import com.company.barcodeserver.service.AdminService
import com.company.barcodeserver.service.MonthlyCsvProcessor
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val adminService: AdminService,
    private val csvProcessor: MonthlyCsvProcessor
) {

    @GetMapping("/summary")
    fun summary(): AdminSummaryResponse =
        adminService.summary()

    @PostMapping("/process-csv")
    fun processCsv(): ResponseEntity<String> {
        csvProcessor.processCsv()
        return ResponseEntity.ok("CSV processed, barcodes generated")
    }
}